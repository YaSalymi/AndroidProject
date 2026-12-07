package com.example.androidproject

import android.app.Application
import com.example.androidproject.data.ShuttleRepository
import com.example.androidproject.network.SpaceWeatherApi
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ShuttleApplication : Application() {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            },
        )
        .build()

    private val weatherApi: SpaceWeatherApi = Retrofit.Builder()
        .baseUrl(OPEN_METEO_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(SpaceWeatherApi::class.java)

    val repository = ShuttleRepository(weatherApi = weatherApi)

    private companion object {
        const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/v1/"
    }
}
