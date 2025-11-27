package dev.xpepelok.weather.android.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherEntity(
    val location: String? = "",
    val temp: Double? = null,
    @SerialName("feelsLike") val feelsLike: Double? = null,
    val pressure: Int? = null,
    val humidity: Int? = null,
    @SerialName("windSpeed") val windSpeed: Double? = null,
    val description: String? = "",
    val timestampEpoch: Long? = null
)
