package com.rifki.presensigeo.data.remote

import com.google.gson.annotations.SerializedName

data class AttendanceRequest(
    @SerializedName("client_uuid")
    val clientUuid: String,

    @SerializedName("employee_name")
    val employeeName: String,

    @SerializedName("attendance_type")
    val attendanceType: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("distance_meters")
    val distanceMeters: Float,

    @SerializedName("photo_base64")
    val photoBase64: String,

    @SerializedName("recorded_at")
    val recordedAt: String
)

data class AttendanceResponse(
    @SerializedName("message")
    val message: String? = null,

    @SerializedName("status")
    val status: String? = null
)