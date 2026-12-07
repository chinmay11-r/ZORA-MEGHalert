package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class CurrentWeatherResponse(
    @param:Json(name = "weather") val weather: List<WeatherConditionDto> = emptyList(),
    @param:Json(name = "main") val main: MainMetricsDto? = null,
    @param:Json(name = "wind") val wind: WindDto? = null,
    @param:Json(name = "dt") val timestampSec: Long = 0L,
    @param:Json(name = "name") val cityName: String = "",
)

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    @param:Json(name = "list") val entries: List<ForecastEntryDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ForecastEntryDto(
    @param:Json(name = "dt") val timestampSec: Long = 0L,
    @param:Json(name = "main") val main: MainMetricsDto? = null,
    @param:Json(name = "weather") val weather: List<WeatherConditionDto> = emptyList(),
    @param:Json(name = "wind") val wind: WindDto? = null,
    @param:Json(name = "pop") val precipitationProbability: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class WeatherConditionDto(
    @param:Json(name = "id") val id: Int = 800,
    @param:Json(name = "main") val main: String = "Clear",
    @param:Json(name = "description") val description: String = "clear sky",
)

@JsonClass(generateAdapter = true)
data class MainMetricsDto(
    @param:Json(name = "temp") val temp: Double = 32.0,
    @param:Json(name = "humidity") val humidity: Int = 55,
    @param:Json(name = "pressure") val pressure: Double = 1009.0,
)

@JsonClass(generateAdapter = true)
data class WindDto(
    @param:Json(name = "speed") val speedMetersPerSec: Double = 0.0,
    @param:Json(name = "deg") val degrees: Int = 0,
)

interface OpenWeatherApi {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
    ): CurrentWeatherResponse

    @GET("data/2.5/forecast")
    suspend fun getForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 6,
    ): ForecastResponse
}

object OpenWeatherNetworkClient {
    private const val BASE_URL = "https://api.openweathermap.org/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val api: OpenWeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenWeatherApi::class.java)
    }
}
