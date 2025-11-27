package dev.xpepelok.weather.service.weather;

import com.fasterxml.jackson.databind.JsonNode;
import dev.xpepelok.weather.configuration.properties.OpenWeatherMapProperties;
import dev.xpepelok.weather.entity.WeatherEntity;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenWeatherServiceImpl implements OpenWeatherService {
    OpenWeatherMapProperties properties;
    RestTemplate restTemplate;

    @Override
    public WeatherEntity getWeather(String city, String lang, String units) {
        return fetch(Map.of("q", city), lang, units, this::mapCurrent);
    }

    @Override
    public WeatherEntity getWeather(double latitude, double longitude, String lang, String units) {
        return fetch(
                Map.of("lat", String.valueOf(latitude), "lon", String.valueOf(longitude)),
                lang,
                units,
                this::mapCurrent
        );
    }

    private <T> T fetch(Map<String, String> params, String lang, String units, Function<JsonNode, T> mapper) {
        String resolvedUnits = (units == null || units.isBlank()) ? properties.getUnits() : units;
        String resolvedLang = (lang == null || lang.isBlank()) ? properties.getLang() : lang;

        var url = UriComponentsBuilder
                .fromHttpUrl(properties.getBaseUrl())
                .path("/weather")
                .queryParam("appid", properties.getToken())
                .queryParam("units", resolvedUnits)
                .queryParam("lang", resolvedLang);
        params.forEach(url::queryParam);

        JsonNode body = restTemplate.getForObject(url.toUriString(), JsonNode.class);
        return mapper.apply(body);
    }

    private WeatherEntity mapCurrent(JsonNode root) {
        var main = root.path("main");
        return new WeatherEntity(
                root.path("name").asText(""),
                main.path("temp").asDouble(),
                main.path("feels_like").asDouble(),
                main.path("pressure").asInt(),
                main.path("humidity").asInt(),
                root.path("wind").path("speed").asDouble(),
                root.path("weather").elements().hasNext()
                        ? root.path("weather").elements().next().path("description").asText("")
                        : "",
                root.path("dt").asLong()
        );
    }
}
