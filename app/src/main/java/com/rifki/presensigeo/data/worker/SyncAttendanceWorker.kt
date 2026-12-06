package com.rifki.presensigeo.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rifki.presensigeo.data.local.AppDatabase
import com.rifki.presensigeo.data.remote.AttendanceRequest
import com.rifki.presensigeo.data.remote.RetrofitClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SyncAttendanceWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getDatabase(applicationContext).attendanceDao()
        val pendingList = dao.getPendingAttendances()

        if (pendingList.isEmpty()) {
            return Result.success()
        }

        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        var hasFailure = false

        for (item in pendingList) {
            try {
                val request = AttendanceRequest(
                    clientUuid = item.clientUuid,
                    employeeName = item.employeeName,
                    attendanceType = item.attendanceType,
                    latitude = item.latitude,
                    longitude = item.longitude,
                    distanceMeters = item.distanceMeters,
                    photoBase64 = item.photoBase64,
                    recordedAt = isoFormatter.format(Date(item.recordedAt))
                )

                val response = RetrofitClient.api.postAttendance(request)
                if (response.isSuccessful) {
                    dao.markAsSynced(item.clientUuid)
                } else {
                    hasFailure = true
                }
            } catch (e: Exception) {
                hasFailure = true
            }
        }

        return if (hasFailure) Result.retry() else Result.success()
    }
}