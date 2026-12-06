package com.rifki.presensigeo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "attendances")
data class AttendanceEntity(
    @PrimaryKey
    val clientUuid: String = UUID.randomUUID().toString(),
    val employeeName: String,
    val attendanceType: String, // "CHECK_IN" atau "CHECK_OUT"
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Float,
    val photoBase64: String,
    val recordedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)