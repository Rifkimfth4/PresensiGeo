package com.rifki.presensigeo.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

data class GeoStatus(
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Float,
    val isWithinRadius: Boolean,
    val isMockLocation: Boolean
)

class LocationHelper(context: Context) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    companion object {
        const val DEFAULT_TARGET_LAT = -6.86642
        const val DEFAULT_TARGET_LNG = 110.73146
        const val MAX_RADIUS_METERS = 100f
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentGeoStatus(
        targetLat: Double = DEFAULT_TARGET_LAT,
        targetLng: Double = DEFAULT_TARGET_LNG,
        maxRadiusMeters: Float = MAX_RADIUS_METERS
    ): GeoStatus? {
        val cancellationTokenSource = CancellationTokenSource()
        val location: Location = fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).await() ?: return null

        // Deteksi Fake GPS / Mock Location
        val isMock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            @Suppress("DEPRECATION")
            location.isFromMockProvider
        }

        // Hitung jarak dalam meter menggunakan rumus geodetik bawaan Android
        val results = FloatArray(1)
        Location.distanceBetween(
            location.latitude,
            location.longitude,
            targetLat,
            targetLng,
            results
        )
        val distance = results[0]

        return GeoStatus(
            latitude = location.latitude,
            longitude = location.longitude,
            distanceMeters = distance,
            isWithinRadius = distance <= maxRadiusMeters && !isMock,
            isMockLocation = isMock
        )
    }
}