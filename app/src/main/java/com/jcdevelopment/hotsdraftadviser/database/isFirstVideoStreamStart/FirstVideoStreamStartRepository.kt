package com.jcdevelopment.hotsdraftadviser.database.isFirstVideoStreamStart

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirstVideoStreamStartRepository @Inject constructor(
    private val firstVideoStreamStartSettingDao: FirstVideoStreamStartSettingDao
) {

    /**
     * Gibt einen Flow zurück, der true emittiert, wenn es der erste Start ist,
     * andernfalls false. Wenn kein Eintrag vorhanden ist (was beim allerersten Start der Fall ist),
     * wird ebenfalls true zurückgegeben.
     */
    val isFirstVideoStreamStartFlow: Flow<Boolean> = firstVideoStreamStartSettingDao.isFirstVideoStreamStartStream().map { isFirstValue ->
        isFirstValue ?: true // Wenn null (kein Eintrag), dann ist es der erste Start
    }

    /**
     * Ruft den aktuellen Wert von isFirstVideoStreamStart ab.
     * Gibt true zurück, wenn kein Eintrag vorhanden ist (erster Start).
     */
    suspend fun isFirstVideoStreamStart(): Boolean {
        return firstVideoStreamStartSettingDao.isFirstVideoStreamStartValue() ?: true
    }

    /**
     * Setzt isFirstVideoStreamStart auf den angegebenen Wert.
     * Erstellt einen neuen Eintrag, falls noch keiner existiert.
     */
    suspend fun setIsFirstVideoStreamStart(isFirst: Boolean) {
        val currentSetting = firstVideoStreamStartSettingDao.getFirstVideoStreamStartSetting()
        if (currentSetting != null) {
            firstVideoStreamStartSettingDao.updateIsFirstVideoStreamStart(isFirst)
        } else {
            // Erster Eintrag, wenn noch keiner existiert
            firstVideoStreamStartSettingDao.insertOrUpdate(FirstVideoStreamStartSetting(isFirstVideoStreamStart = isFirst))
        }
    }

    /**
     * Markiert, dass der erste Start abgeschlossen ist (setzt isFirstVideoStreamStart auf false).
     */
    suspend fun completeFirstStart() {
        setIsFirstVideoStreamStart(false)
    }
}
