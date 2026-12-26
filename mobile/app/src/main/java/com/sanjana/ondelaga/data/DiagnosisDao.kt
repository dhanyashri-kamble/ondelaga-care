package com.sanjana.ondelaga.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DiagnosisDao {

    @Insert
    suspend fun insertDiagnosis(
        record: DiagnosisRecord
    )

    @Query(
        """
        SELECT * FROM diagnosis_history
        ORDER BY timestamp DESC
        """
    )
    suspend fun getAllHistory(): List<DiagnosisRecord>

    @Query(
        """
        SELECT * FROM diagnosis_history
        WHERE trackingId = :trackingId
        ORDER BY timestamp DESC
        """
    )
    suspend fun getHistoryForPlant(
        trackingId: String
    ): List<DiagnosisRecord>

    @Query(
        """
        UPDATE diagnosis_history
        SET trackingId = :trackingId
        WHERE id = :recordId
        """
    )
    suspend fun updateTrackingId(
        recordId: Int,
        trackingId: String
    )

    @Delete
    suspend fun deleteDiagnosis(
        record: DiagnosisRecord
    )

    @Query("DELETE FROM diagnosis_history")
    suspend fun clearHistory()
}
