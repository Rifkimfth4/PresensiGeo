package com.rifki.presensigeo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Query("SELECT * FROM attendances ORDER BY recordedAt DESC")
    fun getAllAttendances(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendances WHERE isSynced = 0 ORDER BY recordedAt ASC")
    suspend fun getPendingAttendances(): List<AttendanceEntity>

    @Query("UPDATE attendances SET isSynced = 1 WHERE clientUuid = :uuid")
    suspend fun markAsSynced(uuid: String)
}