package dev.xpepelok.weather.android

import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.xpepelok.weather.android.R
import dev.xpepelok.weather.android.data.WeatherClient
import dev.xpepelok.weather.android.model.WeatherEntity
import dev.xpepelok.weather.android.ui.theme.WeatherTheme
import io.github.aakira.napier.Napier
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen() {
    val scope = rememberCoroutineScope()
    val defaultCity = stringResource(R.string.default_city)
    var city by remember { mutableStateOf(defaultCity) }
    var lang by remember { mutableStateOf("en") }
    var units by remember { mutableStateOf("standard") }
    var weather by remember { mutableStateOf<WeatherEntity?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }
    var unitsExpanded by remember { mutableStateOf(false) }

    val localizedResources = rememberResourcesForLanguage(lang)
    val selectedLanguageOption = languageOptions.firstOrNull { it.value == lang } ?: languageOptions.first()
    val selectedUnitsOption = unitsOptions.firstOrNull { it.value == units } ?: unitsOptions.first()

    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0f172a), Color(0xFF1e293b), Color(0xFF2563eb), Color(0xFF38bdf8))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            localizedResources.getString(R.string.weather_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        TextField(
            value = city,
            onValueChange = { city = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(localizedResources.getString(R.string.label_city)) }
        )
        ExposedDropdownMenuBox(
            expanded = languageExpanded,
            onExpandedChange = { languageExpanded = !languageExpanded }
        ) {
            TextField(
                value = localizedResources.getString(selectedLanguageOption.labelRes),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                label = { Text(localizedResources.getString(R.string.label_language)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )
            DropdownMenu(
                expanded = languageExpanded,
                onDismissRequest = { languageExpanded = false }
            ) {
                languageOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(localizedResources.getString(option.labelRes)) },
                        onClick = {
                            lang = option.value
                            languageExpanded = false
                        }
                    )
                }
            }
        }
        ExposedDropdownMenuBox(
            expanded = unitsExpanded,
            onExpandedChange = { unitsExpanded = !unitsExpanded }
        ) {
            TextField(
                value = localizedResources.getString(selectedUnitsOption.labelRes),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                label = { Text(localizedResources.getString(R.string.label_units)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitsExpanded)
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )
            DropdownMenu(
                expanded = unitsExpanded,
                onDismissRequest = { unitsExpanded = false }
            ) {
                unitsOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(localizedResources.getString(option.labelRes)) },
                        onClick = {
                            units = option.value
                            unitsExpanded = false
                        }
                    )
                }
            }
        }
        Button(
            onClick = {
                loading = true
                error = null
                scope.launch {
                    try {
                        weather = WeatherClient().getWeather(city.trim(), lang.trim(), units.trim())
                    } catch (e: Exception) {
                        Napier.e("Failed", e)
                        error = e.message
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            val buttonLabel = if (loading) R.string.action_loading else R.string.action_get_weather
            Text(localizedResources.getString(buttonLabel))
        }

        error?.let {
            Text(it, color = Color(0xFFFCA5A5))
        }

        weather?.let { w ->
            WeatherCard(w = w, units = units, lang = lang)
        }
    }
}

@Composable
fun WeatherCard(w: WeatherEntity, units: String, lang: String) {
    val unit = when (units) {
        "imperial" -> "°F"
        "standard" -> "K"
        else -> "°C"
    }
    val localizedResources = rememberResourcesForLanguage(lang)
    val feelsLikeValue = w.feelsLike?.toInt()?.let { "$it$unit" } ?: "-"
    val windText = w.windSpeed?.toString() ?: "-"
    val humidityText = w.humidity?.let { "$it%" } ?: "-"
    val pressureText = w.pressure?.toString() ?: "-"
    val details = localizedResources.getString(R.string.weather_details, windText, humidityText, pressureText)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(w.location ?: "", color = Color.White.copy(alpha = 0.8f))
        Spacer(Modifier.height(8.dp))
        Text("${w.temp?.toInt()}$unit", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.displaySmall)
        Text(localizedResources.getString(R.string.weather_feels_like, feelsLikeValue), color = Color.White.copy(alpha = 0.8f))
        Spacer(Modifier.height(6.dp))
        Text(w.description ?: "", color = Color.White)
        Spacer(Modifier.height(6.dp))
        Text(details, color = Color.White.copy(alpha = 0.8f))
    }
}

private data class LabeledOption(val value: String, @StringRes val labelRes: Int)

private val languageOptions = listOf(
    LabeledOption("en", R.string.language_english),
    LabeledOption("ru", R.string.language_russian),
    LabeledOption("ua", R.string.language_ukrainian)
)

private val unitsOptions = listOf(
    LabeledOption("standard", R.string.units_standard),
    LabeledOption("metric", R.string.units_metric),
    LabeledOption("imperial", R.string.units_imperial)
)

@Composable
private fun rememberResourcesForLanguage(lang: String): Resources {
    val context = LocalContext.current
    return remember(lang, context) {
        val locale = mapLanguageCodeToLocale(lang)
        val configuration = Configuration(context.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocales(LocaleList(locale))
        } else {
            @Suppress("DEPRECATION")
            configuration.setLocale(locale)
        }
        context.createConfigurationContext(configuration).resources
    }
}

private fun mapLanguageCodeToLocale(languageCode: String): Locale = when (languageCode.lowercase(Locale.ROOT)) {
    "ru" -> Locale("ru")
    "ua" -> Locale("uk")
    else -> Locale("en")
}
