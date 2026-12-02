package com.example.appenveda

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val BASE_URL = "https://frontend.salmonsand-b03866ab.eastus2.azurecontainerapps.io/api"

    // El servidor se apaga sin uso y puede tardar en encender
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()
}
