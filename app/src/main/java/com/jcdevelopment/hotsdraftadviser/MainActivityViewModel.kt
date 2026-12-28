package com.jcdevelopment.hotsdraftadviser

import android.app.Application
import android.util.Log
import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.jcdevelopment.hotsdraftadviser.ApiService.hotsApi
import com.jcdevelopment.hotsdraftadviser.Utilitys.getLocalizedChampNames
import com.jcdevelopment.hotsdraftadviser.Utilitys.getLocalizedMapNames
import com.jcdevelopment.hotsdraftadviser.dataStore.GameSettingLanguageEnum
import com.jcdevelopment.hotsdraftadviser.dataStore.SettingsRepository
import com.jcdevelopment.hotsdraftadviser.database.AppDatabase
import com.jcdevelopment.hotsdraftadviser.database.champPersist.ChampRepository
import com.jcdevelopment.hotsdraftadviser.database.champPersist.champString.ChampStringCodeEntity
import com.jcdevelopment.hotsdraftadviser.database.champPersist.champString.ChampStringCodeRepository
import com.jcdevelopment.hotsdraftadviser.database.favoritChamps.FavoriteChampionsRepository
import com.jcdevelopment.hotsdraftadviser.database.isFirstStart.FirstStartRepository
import com.jcdevelopment.hotsdraftadviser.database.isListShown.IsListModeRepository
import com.jcdevelopment.hotsdraftadviser.database.isStarRating.IsStarRatingRepository
import com.jcdevelopment.hotsdraftadviser.database.isStreamingEnabled.StreamingSettingsRepository
import com.jcdevelopment.hotsdraftadviser.database.resetCounter.ResetCounterRepository
import com.jcdevelopment.hotsdraftadviser.dataclasses.ChampData
import com.jcdevelopment.hotsdraftadviser.dataclasses.MinVerionCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.IOException
import kotlin.collections.List

class MainActivityViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)

    private val streamingSettingsRepository: StreamingSettingsRepository =
        StreamingSettingsRepository(db.streamingSettingDao())
    private val isListModeRepository: IsListModeRepository =
        IsListModeRepository(db.isListShownSettingDao())
    private val favoriteChampionsRepository: FavoriteChampionsRepository =
        FavoriteChampionsRepository(db.favoriteChampionDao())
    private val starRateRepository: IsStarRatingRepository =
        IsStarRatingRepository(db.isStarRatingSettingDao())
    private val isFirstStartRepository: FirstStartRepository =
        FirstStartRepository(db.firstStartSettingDao())
    private val champRepository: ChampRepository = ChampRepository(db.champDao())
    private val champStringRepository: ChampStringCodeRepository =
        ChampStringCodeRepository(db.champStringCodeDao())

    private val resetCounterRepository: ResetCounterRepository =
        ResetCounterRepository(db.resetCounterDao())

    private val settingsRepository: SettingsRepository = SettingsRepository(application)

    val currentLanguage: StateFlow<GameSettingLanguageEnum> = settingsRepository.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = GameSettingLanguageEnum.ENGLISH
        )

    val isKeepScreenOn: StateFlow<Boolean> = settingsRepository.isKeepScreenOnFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = true
        )

    fun toggleKeepScreenOn() {
        viewModelScope.launch {
            settingsRepository.saveKeepScreenOn(!isKeepScreenOn.value)
        }
    }

    init {
        viewModelScope.launch {
            currentLanguage.collect { language ->
                Log.d("CurrentLanguage", "isStreamingEnabled from DB (Flow): $language")
            }
        }
    }

    // Dein isStreamingEnabled als StateFlow, das von der Datenbank gespeist wird
    val isStreamingEnabled: StateFlow<Boolean> = streamingSettingsRepository.isStreamingEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    init {
        viewModelScope.launch {
            isStreamingEnabled.collect { enabled ->
                Log.d("VideoStreamViewModel", "isStreamingEnabled from DB (Flow): $enabled")
            }
        }
    }

    val champDBStringCode: StateFlow<ChampStringCodeEntity?> = champStringRepository.champStringCode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ChampStringCodeEntity(jsonString = "")
        )

    init {
        viewModelScope.launch {
            champDBStringCode.collect { string ->
                Log.d("StringCodeViewModel", "stringcode from DB (Flow): $string")
            }
        }
    }

    val resetCounter: StateFlow<Int> = resetCounterRepository.resetCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )

    private val _isDisclaymerShown = MutableStateFlow(false)
    private val _targetState = MutableStateFlow(true)
    private val _isTutorialShown = MutableStateFlow(false)
    private val _isListMode = MutableStateFlow(false)
    private val _isStreamingEnabled = MutableStateFlow(true)
    private val _isLoading = MutableStateFlow(true)
    private val _loadingProgress = MutableStateFlow(0f)
    private val _loadingStatusText = MutableStateFlow(application.getString(R.string.nexus_init_heroes_maps))

    private val _allChampsData = MutableStateFlow<List<ChampData>>(emptyList())

    private val _filterMapsString = MutableStateFlow<String>("")
    private val _filterChampString = MutableStateFlow<String>("")

    private val _userSlotIndex = MutableStateFlow<Int?>(null)
    val userSlotIndex: StateFlow<Int?> = _userSlotIndex.asStateFlow()

    fun toggleUserSlotIndex(index: Int?) {
        viewModelScope.launch {
            if (index == null) {
                _userSlotIndex.value = null
            } else {
                _userSlotIndex.value = if (_userSlotIndex.value == index) null else index
            }
        }
    }

    private val _mapList = MutableStateFlow<List<String>>(emptyList())
    private val _choosenMap = MutableStateFlow<String>("")
    private val _sortState = MutableStateFlow<SortState>(SortState.OWNPOINTS)
    private val _roleFilter = MutableStateFlow<List<RoleEnum>>(emptyList())
    private val _favFilter = MutableStateFlow<Boolean>(false)
    private val _minVersionCode = MutableStateFlow<MinVerionCode>(MinVerionCode(0))
    private val maxPicks = 5
    private val maxBans = 3
    private var pickcounter: MutableMap<TeamSide, Int> =
        mutableMapOf(
            TeamSide.OWN to 0,
            TeamSide.THEIR to 0,
            TeamSide.BANNEDOWN to 0,
            TeamSide.BANNEDTHEIR to 0
        )

    val isDisclaymerShown: StateFlow<Boolean> = _isDisclaymerShown.asStateFlow()
    val isTutorialShown: StateFlow<Boolean> = _isTutorialShown.asStateFlow()
    val isListMode: StateFlow<Boolean> = isListModeRepository.isListModeEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isFirstStart: StateFlow<Boolean> = isFirstStartRepository.isFirstStartFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isStarRatingMode: StateFlow<Boolean> = starRateRepository.isStarRatingEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )
    val favFilter: StateFlow<Boolean> = _favFilter.asStateFlow()

    val targetState: StateFlow<Boolean> = _targetState
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val loadingProgress: StateFlow<Float> = _loadingProgress.asStateFlow()
    val loadingStatusText: StateFlow<String> = _loadingStatusText.asStateFlow()

    val allChampsData = _allChampsData.asStateFlow()
    private val mapList: StateFlow<List<String>> = _mapList.asStateFlow()
    val filterMapsString: StateFlow<String> = _filterMapsString.asStateFlow()
    private val _translatedMapList = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    private val _translatedChampList = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val translatedMapList: StateFlow<List<Pair<String, String>>> = _translatedMapList.asStateFlow()
    val translatedChampList: StateFlow<List<Pair<String, String>>> =
        _translatedChampList.asStateFlow()

    val filteredMaps: StateFlow<List<String>> = filterMapsByString(mapList, filterMapsString)

    val filterOwnChampString: StateFlow<String> = _filterChampString.asStateFlow()
    val sortState: StateFlow<SortState> = _sortState.asStateFlow()

    val pickedTheirTeamChamps: StateFlow<List<ChampData>> = getPickedChamps(TeamSide.THEIR)
    val pickedOwnTeamChamps: StateFlow<List<ChampData>> = getPickedChamps(TeamSide.OWN)

    val minVersionCode: StateFlow<MinVerionCode> = _minVersionCode.asStateFlow()


    private fun getPickedChamps(team: TeamSide): StateFlow<List<ChampData>> =
        _allChampsData.map { champs -> champs.filter { it.pickedBy == team } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val unfilteredChosableChampList: StateFlow<List<ChampData>> =
        dataFlowForChampListWithScores(false, false, false)

    private val _choosableChampList = dataFlowForChampListWithScores(true, false, true)

    private val _distinctchoosableChampList = dataFlowForChampListWithScores(true, true, true)
    private val _bannedChamps = MutableStateFlow<List<ChampData>>(emptyList())

    val chosableChampList: StateFlow<List<ChampData>> = _choosableChampList
    val distinctChosableChampList: StateFlow<List<ChampData>> = _distinctchoosableChampList
    val bannedChamps: StateFlow<List<ChampData>> = _bannedChamps
    val theirsBannedChamps: StateFlow<List<ChampData>> =
        _bannedChamps.map { it.filter { it.pickedBy == TeamSide.BANNEDTHEIR } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList<ChampData>()
        )
    val ownBannedChamps: StateFlow<List<ChampData>> =
        _bannedChamps.map { it.filter { it.pickedBy == TeamSide.BANNEDOWN } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList<ChampData>()
        )
    val allChampsDistinct = dataFlowForChampListWithScores(false, true, false)

    val distinctfilteredChosableChampList: StateFlow<List<ChampData>> = combine(
        allChampsDistinct,
        distinctChosableChampList
    ) { unfilteredList, distinctList ->
        val distinctChampNames = distinctList.map { it.ChampName }.toSet()
        unfilteredList.filter { it.ChampName in distinctChampNames }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = emptyList()
    )

    val ownScoreMax = allChampsDistinct.map { list -> list.maxOfOrNull { it.scoreOwn } ?: 1 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = 1
        )

    val theirScoreMax = allChampsDistinct.map { list -> list.maxOfOrNull { it.scoreTheir } ?: 1 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = 1
        )

    val fitTeamMax: StateFlow<Int> = allChampsDistinct.map { list ->
        list.maxOfOrNull { it.fitTeam } ?: 1
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = 1
    )

    val goodAgainstTeamMax: StateFlow<Int> = combine(
        allChampsDistinct, // Assuming this contains champs with their StrongAgainst properties
        pickedTheirTeamChamps
    ) { champs, pickedTheirChamps ->
        champs.maxOfOrNull { champ ->
            champ.StrongAgainst.sumOf { strongAgainstEntry ->
                if (pickedTheirChamps.any { pickedChamp -> pickedChamp.ChampName == strongAgainstEntry.ChampName }) {
                    strongAgainstEntry.ScoreValue
                } else 0
            }
        } ?: 1
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = 1
    )

    val choosenMap: StateFlow<String> = _choosenMap

    val ownPickScore: StateFlow<Int> = getTeamAgregatedPoints(TeamSide.OWN)
    val theirPickScore: StateFlow<Int> = getTeamAgregatedPoints(TeamSide.THEIR)

    val roleFilter: StateFlow<List<RoleEnum>> = _roleFilter

    fun setSortState(sortState: SortState) {
        viewModelScope.launch {
            _sortState.value = sortState
        }
    }

    fun toggleDisclaymer() {
        viewModelScope.launch {
            _isDisclaymerShown.value = !_isDisclaymerShown.value
        }
    }

    fun toggleTutorial() {
        viewModelScope.launch {
            _isTutorialShown.value = !_isTutorialShown.value
            isFirstStartRepository.setIsFirstStart(false)
        }
    }

    fun toggleListMode() {
        viewModelScope.launch {
            isListModeRepository.updateListModeStatus(!isListMode.value)
            checkIfChampIsFavorite()
        }
    }

    fun toggleStarRateMode() {
        viewModelScope.launch {
            starRateRepository.updateStarRatingStatus(!isStarRatingMode.value)
        }
    }

    fun setChosenMapByName(name: String) {
        viewModelScope.launch {
            delay(550)
            _choosenMap.value = name
        }

        _targetState.value = false
    }

    fun setChosenMapByTextRecognition(name: String) {
        if (/*_choosenMap.value.isEmpty() && */name.isNotEmpty()) {
            val mapCandidates = getLocalizedMapNames(
                context = application,
                language = currentLanguage.value,
            )

            val langMatch = findClosestMatch(
                listOf(name.lowercase()),
                mapCandidates
            )
            viewModelScope.launch {
                delay(550)
                if (translatedMapList.value.isEmpty()) return@launch
                val generalMatch = translatedMapList.value
                val filteredPair =
                    generalMatch.firstOrNull() { it.second == langMatch.first }?.first
                if (filteredPair != null) {
                    _choosenMap.value = filteredPair
                }
            }

            _targetState.value = false
        }
    }


    fun pickChampForTeam(index: Int, teamSide: TeamSide) {
        viewModelScope.launch {
            val currentChampList = _distinctchoosableChampList.first()
            val alreadyPicked = currentChampList.filter { it.isPicked && it.pickedBy == teamSide }
            val isChogall = currentChampList[index].ChampName == "Chogall"
            var teamCounter = pickcounter[teamSide] ?: 0

            if (isChogall) {
                if (teamCounter < maxPicks - 1) {
                    pickcounter[teamSide] = teamCounter + 2
                    val pickedChamp =
                        currentChampList.find { it.ChampName == currentChampList[index].ChampName }
                            ?.copy(isPicked = true, pickedBy = teamSide)
                            ?: return@launch // Frühzeitiger Ausstieg, falls der Champ nicht gefunden wird
                    _allChampsData.value =
                        _allChampsData.value.map { if (it.ChampName == pickedChamp.ChampName) pickedChamp else it }
                }
            } else if (teamCounter < maxPicks) {
                pickcounter[teamSide] = teamCounter + 1
                val pickedChamp =
                    currentChampList.find { it.ChampName == currentChampList[index].ChampName }
                        ?.copy(isPicked = true, pickedBy = teamSide)
                        ?: return@launch // Frühzeitiger Ausstieg, falls der Champ nicht gefunden wird
                _allChampsData.value =
                    _allChampsData.value.map { if (it.ChampName == pickedChamp.ChampName) pickedChamp else it }
            }
        }
    }

    fun setBansPerTeam(i: Int, teamSide: TeamSide) {
        viewModelScope.launch {
            val currentChampList = _distinctchoosableChampList.first()
            var teamCounter = pickcounter[teamSide] ?: 0
            if (teamCounter < maxBans) {
                val bannedChamp = currentChampList[i].copy(isPicked = true, pickedBy = teamSide)
                _bannedChamps.value = _bannedChamps.value + bannedChamp
                updateChampDataWithPickStatus(bannedChamp)
                pickcounter[teamSide] = teamCounter + 1
            }
        }
    }

    fun removeBan(index: Int, teamSide: TeamSide) {
        viewModelScope.launch {
            val currentBannedList = if (teamSide == TeamSide.BANNEDOWN) {
                ownBannedChamps.value
            } else {
                theirsBannedChamps.value
            }

            if (index < currentBannedList.size) {
                val champToUnban =
                    currentBannedList[index].copy(isPicked = false, pickedBy = TeamSide.NONE)
                _bannedChamps.value = _bannedChamps.value - currentBannedList[index]
                _allChampsData.value =
                    _allChampsData.value.map { if (it.ChampName == champToUnban.ChampName) champToUnban else it }
                pickcounter[teamSide] = pickcounter[teamSide]!! - 1
            }
        }
    }

    fun removePick(index: Int, teamSide: TeamSide) {
        viewModelScope.launch {
            val currentChampList = _allChampsData.value
            val teamPicks = currentChampList.filter { it.isPicked && it.pickedBy == teamSide }

            if (index >= 0 && index < teamPicks.size) {
                val champToRemove = teamPicks[index]
                val updatedChamp = champToRemove.copy(isPicked = false, pickedBy = TeamSide.NONE)

                _allChampsData.value =
                    _allChampsData.value.map { if (it.ChampName == updatedChamp.ChampName) updatedChamp else it }

                if (teamPicks[index].ChampName == "Chogall") {
                    pickcounter[teamSide] = pickcounter[teamSide]!! - 2
                } else {
                    pickcounter[teamSide] = pickcounter[teamSide]!! - 1
                }

            } else {
                Log.w(
                    "ViewModel",
                    "Ungültiger Index zum Entfernen des Picks: $index für Team: $teamSide"
                )
            }
        }
    }

    private fun updateChampDataWithPickStatus(
        champ: ChampData
    ) {
        val currentChampData = _allChampsData.value.toMutableList()
        val indexInAllChamps = currentChampData.indexOfFirst { it.ChampName == champ.ChampName }
        val indexIfChogal = currentChampData.indexOfLast { it.ChampName == champ.ChampName }
        if (indexInAllChamps != -1) {
            currentChampData[indexInAllChamps] =
                currentChampData[indexInAllChamps].copy(isPicked = true)
            currentChampData[indexIfChogal] =
                currentChampData[indexInAllChamps].copy(isPicked = true)
            _allChampsData.value = currentChampData.toList()
        }
    }

    private fun dataFlowForChampListWithScores(
        isFiltered: Boolean,
        isDistincted: Boolean,
        isFilterPicks: Boolean
    ): StateFlow<List<ChampData>> {
        var copy = calculateChampsPerPicks()
        var list = combine(
            copy,
            favoriteChampionsRepository.getAllFavoriteChampionNamesFlow(),
            _choosenMap,
            _sortState,
            _filterChampString
        ) { champs, allFavChamps, mapSearchString, doSortByOwn, filter ->

            val lowerCaseSearchString = mapSearchString.lowercase()
            val isStreaming = isStreamingEnabled.value
            val userSlotIdx = _userSlotIndex.value
            val ownPicks = pickedOwnTeamChamps.value

            val userPickedChampName = if (isStreaming && userSlotIdx != null) {
                val targetPickPos = userSlotIdx + 1
                val hasPositionedPicks = ownPicks.any { it.pickPos in 1..5 }
                if (hasPositionedPicks) {
                    ownPicks.firstOrNull { it.pickPos == targetPickPos }?.ChampName
                } else {
                    ownPicks.getOrNull(userSlotIdx)?.ChampName
                }
            } else null

            fun shouldExclude(champ: ChampData): Boolean {
                val isUserSlotChamp = isStreaming && userPickedChampName != null && champ.ChampName.equals(userPickedChampName, ignoreCase = true)
                return champ.isPicked && !isUserSlotChamp
            }

            val baseCalculatedChamps = champs.map { champ ->
                val updatedChamp = champ.copy()

                if (!mapSearchString.isEmpty()) {
                    champ.MapScore.forEach { mapScore ->
                        if (mapScore.MapName.lowercase().contains(lowerCaseSearchString)) {
                            updatedChamp.scoreOwn += mapScore.ScoreValue
                            updatedChamp.scoreTheir += mapScore.ScoreValue
                        }
                    }
                }
                updatedChamp
            }

            val maxScoreOwn = baseCalculatedChamps.maxOfOrNull { it.scoreOwn } ?: 1
            val maxScoreTheir = baseCalculatedChamps.maxOfOrNull { it.scoreTheir } ?: 1

            val filteredByNameChamps = if (filter.isBlank()) {
                baseCalculatedChamps
            } else {
                if (isFiltered) {
                    baseCalculatedChamps.filter { champ ->
                        (champ.ChampName.contains(
                            filter,
                            ignoreCase = true
                        ) || champ.localName.contains(
                            filter,
                            ignoreCase = true
                        )) && !shouldExclude(champ)
                    }
                } else {
                    baseCalculatedChamps
                }
            }

            val calculatedChamps = if (isFilterPicks) {
                filteredByNameChamps.filter { champ ->
                    !shouldExclude(champ)
                }
            } else {
                filteredByNameChamps
            }

            val normalizedChamps = calculatedChamps.map { champ ->
                val rawOwn = champ.scoreOwn
                val rawTheir = champ.scoreTheir
                val normOwn = if (maxScoreOwn > 0) ((rawOwn.toFloat() / maxScoreOwn.toFloat()) * 100).toInt() else rawOwn
                val normTheir = if (maxScoreTheir > 0) ((rawTheir.toFloat() / maxScoreTheir.toFloat()) * 100).toInt() else rawTheir
                champ.copy(
                    scoreOwn = normOwn,
                    scoreTheir = normTheir
                )
            }

            val sortedChamps = if (doSortByOwn == SortState.OWNPOINTS) {
                normalizedChamps.sortedByDescending { it.scoreOwn } // Höchster ScoreOwn zuerst
            } else if (doSortByOwn == SortState.THEIRPOINTS) {
                normalizedChamps.sortedByDescending { it.scoreTheir } // Höchster ScoreTheir zuerst
            } else {
                normalizedChamps.sortedBy { it.ChampName }
            }

            sortedChamps
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

        // Filter 2x
        list = if (isFiltered) {
            filterChampsByRole(list)
        } else {
            list
        }

        list = if (isDistincted) {
            list.map { champs ->
                champs.distinctBy { it.ChampName }
            }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        } else {
            list
        }

        // Normalize scores based on the maximum mapScore in the list
        list = list.map { champs ->

            val maxMapScoreOverall = champs.maxOfOrNull { champ ->
                val scoreOfCurrentMap = champ.MapScore.find { it.MapName == _choosenMap.value }
                scoreOfCurrentMap?.ScoreValue ?: 0
            } ?: 1

            val champsWithMapFloat = champs.map { champ ->
                val mapScoreForChosenMap =
                    champ.MapScore.find { it.MapName == _choosenMap.value }?.ScoreValue ?: 0
                val mapFloatValue =
                    if (maxMapScoreOverall != 0) (mapScoreForChosenMap.toFloat() / maxMapScoreOverall.toFloat()) else 0f
                champ.copy(
                    mapFloat = mapFloatValue
                )
            }

            champsWithMapFloat
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        if (isFiltered) {
            list = filterChampsByFav(list)
        }

        list = addMapScoreToDistinctMaps(list)

        return list
    }

    private fun filterChampsByFav(list: StateFlow<List<ChampData>>): StateFlow<List<ChampData>> {
        return combine(list, _favFilter) { champs, favFilter ->
            if (favFilter) {
                champs.filter { it.isAFavoriteChamp }
            } else {
                champs
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    }

    private fun addMapScoreToDistinctMaps(list: StateFlow<List<ChampData>>): StateFlow<List<ChampData>> {
        return list.map { champs ->
            champs.map { champ ->
                val distinctMapScores = champ.MapScore
                    .groupBy { it.MapName }
                    .map { (mapName, scores) ->
                        scores.first().copy(ScoreValue = scores.sumOf { it.ScoreValue })
                    }
                champ.copy(MapScore = distinctMapScores)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    }

    private fun filterChampsByRole(flow: StateFlow<List<ChampData>>): StateFlow<List<ChampData>> {
        return combine(flow, _roleFilter) { champs, selectedRoles ->
            if (selectedRoles.isEmpty()) {
                champs
            } else {
                champs.filter { champ ->
                    selectedRoles.any { it ->
                        val ccrole = champ.ChampRoleAlt
                        ccrole.contains(it)
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    }

    private fun calculateChampsPerPicks(): StateFlow<List<ChampData>> {
        val calculatedChampsPerPick = combine(
            _allChampsData,
            _userSlotIndex,
            streamingSettingsRepository.isStreamingEnabled
        ) { allChamps, userSlotIdx, isStreaming ->
            val ownPicks = pickedOwnTeamChamps.first()
            val ownPickNames = ownPicks.map { it.ChampName }

            val userPickedChamp = if (isStreaming && userSlotIdx != null) {
                val targetPickPos = userSlotIdx + 1
                val hasPositionedPicks = ownPicks.any { it.pickPos in 1..5 }
                if (hasPositionedPicks) {
                    ownPicks.firstOrNull { it.pickPos == targetPickPos }
                } else {
                    ownPicks.getOrNull(userSlotIdx)
                }
            } else null

            val ownPickNamesForPickSynergy = if (userPickedChamp != null) {
                ownPickNames.filterNot { it.equals(userPickedChamp.ChampName, ignoreCase = true) }
            } else {
                ownPickNames
            }

            val theirPickNames = pickedTheirTeamChamps.first().map { it.ChampName }

            allChamps.map { champ ->

                var currentScoreOwn = 0
                var currentScoreTheir = 0
                //--------------------------//
                var strongAgainstScoreOwn = 0
                var strongAgainstScoreTheir = 0

                var weakAgainstScoreOwn = 0
                var weakAgainstScoreTheir = 0

                var goodTeamWithScoreOwn = 0
                var goodTeamWithScoreTheir = 0

                champ.StrongAgainst.forEach { strongAgainstEntry ->
                    if (theirPickNames.contains(strongAgainstEntry.ChampName)) {
                        currentScoreOwn += strongAgainstEntry.ScoreValue
                        strongAgainstScoreOwn += strongAgainstEntry.ScoreValue
                    }

                    if (ownPickNames.contains(strongAgainstEntry.ChampName)) {
                        currentScoreTheir += strongAgainstEntry.ScoreValue
                        strongAgainstScoreTheir += strongAgainstEntry.ScoreValue
                    }
                }

                //TODO überprüfen ob das passt - eventuell doppelung mit dadrüber
                champ.WeakAgainst.forEach { weakAgainstEntry ->
                    if (theirPickNames.contains(weakAgainstEntry.ChampName)) {
                        currentScoreOwn -= weakAgainstEntry.ScoreValue
                        weakAgainstScoreOwn += weakAgainstEntry.ScoreValue
                    }
                    if (ownPickNames.contains(weakAgainstEntry.ChampName)) {
                        currentScoreTheir -= weakAgainstEntry.ScoreValue
                        weakAgainstScoreTheir += weakAgainstEntry.ScoreValue
                    }
                }

                champ.GoodTeamWith.forEach { goodTeamEntry ->
                    if (ownPickNamesForPickSynergy.contains(goodTeamEntry.ChampName)) {
                        currentScoreOwn += goodTeamEntry.ScoreValue
                        goodTeamWithScoreOwn += goodTeamEntry.ScoreValue
                    }
                    if (theirPickNames.contains(goodTeamEntry.ChampName)) {
                        currentScoreTheir += goodTeamEntry.ScoreValue
                        goodTeamWithScoreTheir += goodTeamEntry.ScoreValue
                    }
                }

                champ.copy(
                    scoreOwn = currentScoreOwn,
                    scoreTheir = currentScoreTheir,
                    fitTeam = goodTeamWithScoreOwn,
                    goodAgainstTeam = strongAgainstScoreOwn - weakAgainstScoreOwn
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
        return calculatedChampsPerPick
    }

    init {
        loadJson()
        observeTranslatedMaps()
    }

    private suspend fun checkIfChampIsFavorite() {
        _allChampsData.value = _allChampsData.value.map { champ ->
            champ.copy(
                isAFavoriteChamp = favoriteChampionsRepository.isChampionFavorite(champ.ChampName)
            )
        }
    }

    private fun setUniqueMapsInMapScore() {
        _allChampsData.value = _allChampsData.value.map { champ ->
            val uniqueMapScores = champ.MapScore
                .groupBy { it.MapName }
                .map { (mapName, scores) ->
                    scores.first().copy(ScoreValue = scores.sumOf { it.ScoreValue })
                }
            champ.copy(MapScore = uniqueMapScores)
        }
    }

    private fun setUniqueCahmpsInChampScores(): MutableStateFlow<List<String>> {
        _allChampsData.value = _allChampsData.value.map { champ ->
            val uniqueChampScore = champ.StrongAgainst
                .groupBy { it.ChampName }
                .map { (mapName, scores) ->
                    scores.first().copy(ScoreValue = scores.sumOf { it.ScoreValue })
                }
            champ.copy(StrongAgainst = uniqueChampScore)
        }

        _allChampsData.value = _allChampsData.value.map { champ ->
            val uniqueChampScore = champ.WeakAgainst
                .groupBy { it.ChampName }
                .map { (mapName, scores) ->
                    scores.first().copy(ScoreValue = scores.sumOf { it.ScoreValue })
                }
            champ.copy(WeakAgainst = uniqueChampScore)
        }

        _allChampsData.value = _allChampsData.value.map { champ ->
            val uniqueChampScore = champ.GoodTeamWith
                .groupBy { it.ChampName }
                .map { (mapName, scores) ->
                    scores.first().copy(ScoreValue = scores.sumOf { it.ScoreValue })
                }
            champ.copy(GoodTeamWith = uniqueChampScore)
        }
        return _mapList
    }

    fun updateMapsSearchQuery(query: String) {
        _filterMapsString.value = query
    }

    fun updateChampSearchQuery(query: String) {
        _filterChampString.value = query
    }


    @OptIn(ExperimentalCoroutinesApi::class)
    fun getSortedUniqueMaps(): MutableStateFlow<List<String>> {
        viewModelScope.launch {
            _allChampsData.map { champs ->
                champs.map { champ ->
                    champ.MapScore.map { map ->
                        map.MapName
                    }.distinct()
                        .sorted()
                }
            }
                .map { nestedList ->
                    nestedList.flatten()
                        .distinct()
                }
                .distinctUntilChanged()
                .collect {
                    _mapList.value = it
                }
        }
        return _mapList
    }

    private fun setTranslatedMaps() {
        _mapList.value.map { map ->
            val localizedMapNames = getLocalizedMapNames(
                context = application,
                language = currentLanguage.value,
                mapKeys = listOf(map)
            )
            Pair(map, localizedMapNames.first())
        }
    }

    fun observeTranslatedMaps() {
        viewModelScope.launch {
            combine(_mapList, currentLanguage) { maps, language ->
                maps.map { map ->
                    val localizedMapNames = getLocalizedMapNames(
                        context = application,
                        language = language,
                        mapKeys = listOf(map)
                    )
                    Pair(map, localizedMapNames.first())
                }
            }.collect { translatedList ->
                _translatedMapList.value = translatedList
            }
        }
    }


    private fun filterMapsByString(
        maps: StateFlow<List<String>>,
        searchString: StateFlow<String>
    ): StateFlow<List<String>> {
        return combine(maps, searchString) { currentMaps, currentSearchString ->
            val lowerCaseSearchString = currentSearchString.lowercase()
            val application = getApplication<Application>()

            currentMaps.filter { item ->
                item.lowercase().contains(lowerCaseSearchString) ||
                        application.getString(Utilitys.mapMapNameToStringResource(item))
                            .lowercase().contains(lowerCaseSearchString)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    }

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun loadJson() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _loadingProgress.value = 0.15f
            _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_check_data_version)

            try {
                val currentAppVersion = try {
                    val pInfo = application.packageManager.getPackageInfo(application.packageName, 0)
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                        pInfo.longVersionCode.toInt()
                    } else {
                        @Suppress("DEPRECATION")
                        pInfo.versionCode
                    }
                } catch (e: Exception) {
                    1
                }

                val storedEntity = champStringRepository.champStringCode.first()
                val storedVersion = storedEntity?.version ?: -1
                val dbChampJson = storedEntity?.jsonString

                var champData: List<ChampData> = listOf()

                // SCHNELLER PFAD: Wenn App-Version unverändert ist, lade direkt aus der Datenbank
                if (storedVersion == currentAppVersion && !dbChampJson.isNullOrEmpty()) {
                    _loadingProgress.value = 0.40f
                    _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_load_db_cache, currentAppVersion)
                    try {
                        champData = jsonParser.decodeFromString<List<ChampData>>(dbChampJson)
                        Log.d("loadJson", "Erfolgreich aus DB-Cache geladen: ${champData.size} Helden")
                    } catch (e: Exception) {
                        Log.e("loadJson", "Fehler beim Dekodieren des DB-Caches, lade Assets neu: ${e.message}")
                    }
                }

                // AKTUALISIERUNGS-PFAD: Bei erstem Start, App-Update oder fehlerhaftem Cache
                if (champData.isEmpty()) {
                    _loadingProgress.value = 0.35f
                    _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_read_update_game_data, currentAppVersion)
                    val jsonStream = try {
                        application.assets.open("output.json")
                    } catch (ioException: IOException) {
                        Log.e(
                            "loadJson",
                            "Fehler beim Lesen der Asset-Datei 'output.json': ${ioException.message}"
                        )
                        null
                    }

                    if (jsonStream != null) {
                        champData = jsonStream.use { stream ->
                            jsonParser.decodeFromStream<List<ChampData>>(stream)
                        }
                        Log.d("loadJson", "Erfolgreich aus Assets geladen: ${champData.size} Helden")

                        _loadingProgress.value = 0.65f
                        _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_serialize_save_cache)
                        val champDataInJson = jsonParser.encodeToString(champData)

                        champStringRepository.resetSettings()
                        champStringRepository.saveOrUpdate(
                            ChampStringCodeEntity(
                                version = currentAppVersion,
                                jsonString = champDataInJson
                            )
                        )
                    } else if (!dbChampJson.isNullOrEmpty()) {
                        champData = jsonParser.decodeFromString<List<ChampData>>(dbChampJson)
                    }
                }

                if (champData.isNotEmpty()) {
                    _allChampsData.value = champData

                    _loadingProgress.value = 0.85f
                    _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_process_heroes_maps)
                    checkIfChampIsFavorite()
                    setUniqueMapsInMapScore()
                    setUniqueCahmpsInChampScores()
                    getSortedUniqueMaps()
                    setTranslatedMaps()

                    _loadingProgress.value = 0.95f
                    _loadingStatusText.value = getApplication<Application>().getString(R.string.nexus_finalize_data)
                    _allChampsData.value = _allChampsData.value.map { champ ->
                        champ.copy(
                            difficulty = Utilitys.mapDifficultyForChamp(champ.ChampName)!!,
                            origin = Utilitys.mapChampToOrigin(champ.ChampName)!!,
                            localName = application.getString(
                                Utilitys.mapChampNameToStringRessource(
                                    champ.ChampName
                                )
                            ),
                            gameSettingName = getLocalizedChampNames(
                                context = application,
                                language = currentLanguage.value,
                                champKeys = listOf(champ.ChampName)
                            ).first()
                        )
                    }
                } else {
                    Log.e("loadJson", "ChampData konnte weder aus DB noch aus Assets geladen werden.")
                }
            } catch (e: Exception) {
                Log.e("loadJson", "Fehler in loadJson: ${e.message}")
                e.printStackTrace()
            } finally {
                _loadingProgress.value = 1.0f
                _isLoading.value = false
            }
        }
    }

    fun setLanguage(language: String) {
        val gameStettingLangEnum = GameSettingLanguageEnum.fromIsoCode(language)
        viewModelScope.launch {
            settingsRepository.saveLanguage(language)
            _allChampsData.value = _allChampsData.value.map { champData ->
                champData.copy(
                    gameSettingName = getLocalizedChampNames(
                        context = application,
                        language = gameStettingLangEnum,
                        champKeys = listOf(champData.ChampName)
                    ).first()
                )
            }
        }
    }

    fun clearChoosenMap() {
        _choosenMap.value = ""
        _targetState.value = true
    }

    fun setRoleFilter(role: RoleEnum?) {
        if (role == null) {
            _roleFilter.value = emptyList()
        } else {
            if (_roleFilter.value.contains(role)) {
                _roleFilter.value = _roleFilter.value.filter { it -> it != role }
            } else {
                _roleFilter.value = _roleFilter.value + role
            }
        }
    }

    fun toggleFavFilter() {
        _favFilter.value = !_favFilter.value
    }

    fun resetAll() {
        viewModelScope.launch {
            pickcounter[TeamSide.OWN] = 0
            pickcounter[TeamSide.THEIR] = 0
            pickcounter[TeamSide.BANNEDOWN] = 0
            pickcounter[TeamSide.BANNEDTHEIR] = 0
            _targetState.value = true
            _filterMapsString.value = ""
            _filterChampString.value = ""
            _choosenMap.value = ""
            _sortState.value = SortState.OWNPOINTS
            _roleFilter.value = emptyList()
            _bannedChamps.value = emptyList()
            _allChampsData.value = _allChampsData.value.map {
                it.copy(
                    isPicked = false,
                    pickedBy = TeamSide.NONE,
                    scoreOwn = 0,
                    scoreTheir = 0,
                    pickPos = -1
                )
            }
        }

    }

    private fun getTeamAgregatedPoints(teamSide: TeamSide): StateFlow<Int> {
        return combine(unfilteredChosableChampList) { champsWithScores ->
            var totalScore = 0
            val pickedChamp = champsWithScores.first().filter { it -> it.pickedBy == teamSide }
            pickedChamp.forEach { pickedChamp ->
                champsWithScores.first().find { it.ChampName == pickedChamp.ChampName }
                    ?.let { matchedChamp ->
                        totalScore += matchedChamp.scoreOwn
                    }
            }
            Log.d("ViewModel", "Aggregated Own Team Score: $totalScore")
            totalScore
        }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
    }

    fun toggleStreaming() {
        val currentValue = isStreamingEnabled.value
        val newValue = !currentValue
        if (!newValue) {
            _userSlotIndex.value = null
        }
        viewModelScope.launch {
            streamingSettingsRepository.updateStreamingEnabled(newValue)
            Log.d("VideoStreamViewModel", "Toggled isStreamingEnabled to: $newValue (saved to DB)")
        }
    }

    fun toggleFavoriteStatus(championName: String) {
        viewModelScope.launch {
            favoriteChampionsRepository.toggleFavoriteStatus(championName)
            checkIfChampIsFavorite()
        }
    }

    fun scrollList(listState: LazyListState, coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            listState.animateScrollToItem(0)
        }
    }

    fun incrementResetCounter() {
        viewModelScope.launch {
            resetCounterRepository.incrementClickCount()
        }
    }

    fun fetchMinVersionCode() {
        viewModelScope.launch {
            try {
                _minVersionCode.value = hotsApi.getMinVersionCode()
                Log.d("ApiServiceDebug", "Erfolgreich gemappt: $_minVersionCode")
            } catch (e: Exception) {
                Log.e("ApiServiceDebug", "Fehler beim Mappen des JSON", e)
            }
        }
    }

    //TODO
    var theirpicks: MutableList<ChampData?> =
        listOf<ChampData?>(null, null, null, null, null).toMutableList()
    var ownpicks: MutableList<ChampData?> =
        listOf<ChampData?>(null, null, null, null, null).toMutableList()

    val theirLastMatches = MutableList<String?>(5) { null }
    val ownLastMatches = MutableList<String?>(5) { null }

    fun pickByTextRecognition(possibleChamps: List<List<String>>, teamSide: TeamSide) {
        //List1 = Positionen der Picks
        //List2 = mögliche gefundene Texte

        val handledPossibleChamps = empericErrorHandling(possibleChamps)
        val baseChampNames = _allChampsData.value.map { it.gameSettingName }
        val falsePick = listOf("WÄHLT", "PICKING", "ELIGIENDO")
        val champNames = (baseChampNames + falsePick).toMutableList()

        handledPossibleChamps.withIndex().forEach { (recognizedPickPos, champTexts) ->
            val cleanedTexts = champTexts.map { it.trim() }.filter { it.isNotEmpty() }

            if (cleanedTexts.isEmpty()) {
                if (teamSide == TeamSide.OWN) {
                    ownLastMatches[recognizedPickPos] = null
                    ownpicks[recognizedPickPos] = null
                } else {
                    theirLastMatches[recognizedPickPos] = null
                    theirpicks[recognizedPickPos] = null
                }
                return@forEach
            }

            val match = findClosestMatch(cleanedTexts.map { it.lowercase() }, champNames)
            val matchedName = match.first

            val lastMatch = if (teamSide == TeamSide.OWN) ownLastMatches[recognizedPickPos] else theirLastMatches[recognizedPickPos]
            if (lastMatch == matchedName) {
                return@forEach
            }

            if (teamSide == TeamSide.OWN) {
                ownLastMatches[recognizedPickPos] = matchedName
            } else {
                theirLastMatches[recognizedPickPos] = matchedName
            }

            val isFalsePick = falsePick.any { it.equals(matchedName, ignoreCase = true) }
            val index = if (isFalsePick) -1 else {
                _allChampsData.value.indexOfFirst {
                    it.localName.equals(matchedName, ignoreCase = true) ||
                    it.gameSettingName.equals(matchedName, ignoreCase = true)
                }
            }

            if (isFalsePick || index == -1) {
                if (teamSide == TeamSide.OWN) {
                    ownpicks[recognizedPickPos] = null
                } else {
                    theirpicks[recognizedPickPos] = null
                }
            } else {
                val data = _allChampsData.value[index]
                if (teamSide == TeamSide.OWN) {
                    ownpicks[recognizedPickPos] = data.copy(pickPos = recognizedPickPos)
                } else {
                    theirpicks[recognizedPickPos] = data.copy(pickPos = recognizedPickPos)
                }
            }
        }

        if (ownpicks.isNotEmpty()) {
            val namesownPicks = ownpicks.map { it?.ChampName }
            _allChampsData.value = _allChampsData.value.map { champ ->
                if (namesownPicks.contains(champ.ChampName)) {
                    val pickPos = namesownPicks.indexOf(champ.ChampName) + 1
                    champ.copy(
                        isPicked = true,
                        pickedBy = TeamSide.OWN,
                        pickPos = pickPos
                    )
                } else {
                    champ.copy(
                        isPicked = if (champ.pickedBy == TeamSide.OWN) false else champ.isPicked,
                        pickedBy = if (champ.pickedBy == TeamSide.OWN) TeamSide.NONE else champ.pickedBy,
                        pickPos = if (champ.pickedBy == TeamSide.OWN) -1 else champ.pickPos
                    )
                }
            }
        }

        if (theirpicks.isNotEmpty()) {
            val namesTherePicks = theirpicks.map { it?.ChampName }
            _allChampsData.value = _allChampsData.value.map { champ ->
                if (namesTherePicks.contains(champ.ChampName)) {
                    val pickPos = namesTherePicks.indexOf(champ.ChampName) + 1
                    champ.copy(
                        isPicked = true,
                        pickedBy = TeamSide.THEIR,
                        pickPos = pickPos
                    )
                } else {
                    champ.copy(
                        isPicked = if (champ.pickedBy == TeamSide.THEIR) false else champ.isPicked,
                        pickedBy = if (champ.pickedBy == TeamSide.THEIR) TeamSide.NONE else champ.pickedBy,
                        pickPos = if (champ.pickedBy == TeamSide.THEIR) -1 else champ.pickPos
                    )
                }
            }
        }
    }
}

private fun empericErrorHandling(possibleChamps: List<List<String>>): List<List<String>> {
    return possibleChamps.map { champTexts ->
        champTexts.map { texts ->
            if (texts.lowercase() == "thas") "kael'thas" else texts
        }
    }
}

class MainActivityViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainActivityViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainActivityViewModel(application) as T
        }
        throw IllegalArgumentException("Unbekannte ViewModel-Klasse")
    }
}

enum class TeamSide {
    OWN, THEIR, NONE, BANNEDOWN, BANNEDTHEIR
}

enum class SortState {
    OWNPOINTS, THEIRPOINTS, CHAMPNAME
}

enum class Difficulty {
    EASY, MEDIUM, HARD, EXTREME
}

fun findClosestMatch(
    target: List<String>,
    candidate: List<String>
): Pair<String, Double> {

    fun levenshteinDistance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }

        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }

    fun similarity(a: String, b: String): Double {
        if (a.isEmpty() && b.isEmpty()) return 1.0
        val maxLen = maxOf(a.length, b.length)
        if (maxLen == 0) return 1.0
        return 1.0 - (levenshteinDistance(a, b).toDouble() / maxLen)
    }

    if (target.isEmpty()) return "" to 0.0

    val joinedTarget = target.joinToString(" ").lowercase()
    val joinedTargetNoSpaces = target.joinToString("").lowercase()

    var bestMatch = ""
    var bestScore = Double.NEGATIVE_INFINITY

    for (b in candidate) {
        val bLower = b.lowercase()
        val bNoSpaces = bLower.replace(" ", "")

        val fullStringScore = similarity(joinedTarget, bLower)
        val noSpacesScore = similarity(joinedTargetNoSpaces, bNoSpaces)
        val wordScore = target.sumOf { a ->
            similarity(a.lowercase(), bLower)
        } / target.size.toDouble()

        val totalScore = maxOf(fullStringScore, noSpacesScore, wordScore)

        if (totalScore > bestScore) {
            bestScore = totalScore
            bestMatch = b
        }
    }

    return bestMatch to bestScore
}