package com.rifki.presensigeo.data.remote

import okhttp3.Dns
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.InetAddress
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://webhook.site/59ebba68-bd92-45ad-978c-940ed59c2ad3/"

    private val customDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val addresses = Dns.SYSTEM.lookup(hostname)
            // Jika DNS sistem memblokir domain (mengembalikan 127.0.0.1 atau 0.0.0.0), gunakan DNS Google
            val isBlocked = addresses.any { it.isLoopbackAddress || it.isAnyLocalAddress }
            return if (isBlocked) {
                listOf(InetAddress.getByName("46.4.105.116")) // IP server webhook.site
            } else {
                addresses
            }
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .dns(customDns)
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: AttendanceApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AttendanceApi::class.java)
    }
}