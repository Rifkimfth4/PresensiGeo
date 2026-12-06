package com.rifki.presensigeo.data.repository

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.rifki.presensigeo.data.local.AppDatabase
import com.rifki.presensigeo.data.local.AttendanceEntity
import com.rifki.presensigeo.data.worker.SyncAttendanceWorker
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class AttendanceRepository(context: Context) {

    private val dao = AppDatabase.getDatabase(context).attendanceDao()
    private val workManager = WorkManager.getInstance(context)

    val allAttendances: Flow<List<AttendanceEntity>> = dao.getAllAttendances()

    suspend fun submitAttendance(attendance: AttendanceEntity) {
        // 1. Simpan instan ke database lokal (Room)
        dao.insertAttendance(attendance)

        // 2. Jadwalkan sinkronisasi latar belakang saat internet tersedia
        triggerBackgroundSync()
    }

    fun triggerBackgroundSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncAttendanceWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                15,
                TimeUnit.SECONDS
            )
            .build()

        workManager.enqueueUniqueWork(
            "sync_attendance_work",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }
}