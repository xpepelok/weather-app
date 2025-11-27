package dev.xpepelok.weather.android.data

import dev.xpepelok.weather.android.model.WeatherEntity
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class WeatherClient {
    private val baseUrl: String? = System.getenv("WEATHER_API_URL")

    private val client = HttpClient(Android) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging) {
            level = LogLevel.INFO
            logger = object : io.ktor.client.plugins.logging.Logger {
                override fun log(message: String) = Napier.d(message)
            }
        }
    }

    suspend fun getWeather(city: String, lang: String, units: String): WeatherEntity {
        return client.get("$baseUrl/current") {
            parameter("city", city)
            if (lang.isNotBlank()) parameter("lang", lang)
            if (units.isNotBlank()) parameter("units", units)
        }.body()
    }
}
