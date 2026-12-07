package com.example.androidproject.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class WeatherResponseDto(
    val current: CurrentWeatherDto,
)

@Serializable
data class CurrentWeatherDto(
    @SerialName("temperature_2m") val temperatureCelsius: Double,
    @SerialName("wind_speed_10m") val windSpeedKmh: Double,
    @SerialName("cloud_cover") val cloudCoverPercent: Int = 0,
)

interface SpaceWeatherApi {
    @GET("forecast")
    suspend fun getSpaceportWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,wind_speed_10m,cloud_cover",
    ): WeatherResponseDto
}