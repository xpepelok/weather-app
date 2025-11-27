package dev.xpepelok.weather.api;

import dev.xpepelok.weather.entity.WeatherEntity;
import dev.xpepelok.weather.service.weather.OpenWeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/weather")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Weather", description = "Weather endpoints backed by OpenWeatherMap")
@CrossOrigin(origins = "*")
public class WeatherController {
    OpenWeatherService service;

    @GetMapping("/current")
    @Operation(summary = "Current weather by city")
    public WeatherEntity current(
            @Parameter(description = "City name, e.g. Berlin") @RequestParam String city,
            @Parameter(description = "Localization, e.g. ua, ru, en; en by default") @RequestParam(required = false) String lang,
            @Parameter(description = "Units: standard, metric, imperial; metric by default") @RequestParam(required = false) String units
    ) {
        return service.getWeather(city, lang, units);
    }

    @GetMapping("/current/by-coords")
    @Operation(summary = "Current weather by coordinates")
    public WeatherEntity currentByCoords(
            @Parameter(description = "Latitude") @RequestParam double lat,
            @Parameter(description = "Longitude") @RequestParam double lon,
            @Parameter(description = "Localization, e.g. ua, ru, en; en by default") @RequestParam(required = false) String lang,
            @Parameter(description = "Units: standard, metric, imperial; metric by default") @RequestParam(required = false) String units
    ) {
        return service.getWeather(lat, lon, lang, units);
    }
}
