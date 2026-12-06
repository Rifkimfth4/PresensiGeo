package com.rifki.presensigeo.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AttendanceApi {

    @POST("api/attendance")
    suspend fun postAttendance(
        @Body request: AttendanceRequest
    ): Response<ResponseBody>
}