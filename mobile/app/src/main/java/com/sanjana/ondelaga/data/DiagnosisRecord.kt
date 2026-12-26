package com.sanjana.ondelaga.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diagnosis_history")
data class DiagnosisRecord(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val condition: String,

    val severity: String,

    val affectedPercentage: Double,

    val diagnosisConfidence: Double,

    val timestamp: Long = System.currentTimeMillis(),

    // Added in Room database version 2.
    // Older records will keep an empty tracking ID.
    val trackingId: String = ""
)
