package com.jcdevelopment.hotsdraftadviser.database.isFirstVideoStreamStart

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FirstVideoStreamStartSettingDao {

    /**
     * Fügt eine neue Einstellung ein oder aktualisiert eine bestehende Einstellung,
     * wenn die ID bereits existiert.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(setting: FirstVideoStreamStartSetting)

    /**
     * Ruft die Einstellung für den ersten Start als Flow ab.
     * Gibt null zurück, wenn keine Einstellung mit der ID gefunden wird.
     * Verwendet die DEFAULT_SETTING_ID.
     */
    @Query("SELECT * FROM first_video_stream_start_settings WHERE id = :id")
    fun getFirstVideoStreamStartSettingStream(id: Int = FirstVideoStreamStartSetting.DEFAULT_SETTING_ID): Flow<FirstVideoStreamStartSetting?>

    /**
     * Ruft den booleschen Wert von isFirstVideoStreamStart als Flow ab.
     * Gibt null zurück, wenn keine Einstellung gefunden wird (was bedeutet, dass es der erste Start ist
     * und noch kein Eintrag existiert) oder die Spalte null ist (sollte nicht passieren).
     * Verwendet die DEFAULT_SETTING_ID.
     */
    @Query("SELECT isFirstVideoStreamStart FROM first_video_stream_start_settings WHERE id = :id")
    fun isFirstVideoStreamStartStream(id: Int = FirstVideoStreamStartSetting.DEFAULT_SETTING_ID): Flow<Boolean?>

    /**
     * Ruft die Einstellung für den ersten Start einmalig ab (nicht als Flow).
     * Gibt null zurück, wenn keine Einstellung mit der ID gefunden wird.
     * Verwendet die DEFAULT_SETTING_ID.
     */
    @Query("SELECT * FROM first_video_stream_start_settings WHERE id = :id")
    suspend fun getFirstVideoStreamStartSetting(id: Int = FirstVideoStreamStartSetting.DEFAULT_SETTING_ID): FirstVideoStreamStartSetting?

    /**
     * Ruft den booleschen Wert von isFirstVideoStreamStart einmalig ab.
     * Gibt null zurück, wenn keine Einstellung gefunden wird.
     * Verwendet die DEFAULT_SETTING_ID.
     */
    @Query("SELECT isFirstVideoStreamStart FROM first_video_stream_start_settings WHERE id = :id")
    suspend fun isFirstVideoStreamStartValue(id: Int = FirstVideoStreamStartSetting.DEFAULT_SETTING_ID): Boolean?

    /**
     * Aktualisiert den isFirstVideoStreamStart-Wert direkt.
     * Nützlich, nachdem der erste Start abgeschlossen ist.
     */
    @Query("UPDATE first_video_stream_start_settings SET isFirstVideoStreamStart = :isFirstVideoStreamStart WHERE id = :id")
    suspend fun updateIsFirstVideoStreamStart(isFirstVideoStreamStart: Boolean, id: Int = FirstVideoStreamStartSetting.DEFAULT_SETTING_ID)
}
