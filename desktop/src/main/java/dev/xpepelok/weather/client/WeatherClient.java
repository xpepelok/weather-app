package dev.xpepelok.weather.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.xpepelok.weather.data.lang.LangType;
import dev.xpepelok.weather.data.unit.UnitType;
import dev.xpepelok.weather.entity.WeatherEntity;
import dev.xpepelok.weather.util.WeatherUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WeatherClient {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    HttpClient client = HttpClient.newHttpClient();
    String apiUrl;

    public WeatherClient() {
        var apiUrl = System.getenv().get("WEATHER_API_URL");
        if (apiUrl == null) throw new NullPointerException("Environment WEATHER_API_URL is required!");

        this.apiUrl = apiUrl;
    }

    public WeatherEntity getByCity(String city, LangType langType, UnitType unitType) throws IOException, InterruptedException {
        String requestUrl = WeatherUtil.buildRequestUrl(apiUrl, Map.of(
                "city", city,
                "lang", langType.getKey(),
                "unit", unitType.getName()
        ));

        HttpRequest request = HttpRequest.newBuilder(URI.create(requestUrl))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            String body = response.body();
            String trimmed = body == null ? "" : body.replaceAll("\\s+", " ");
            if (trimmed.length() > 180) {
                trimmed = trimmed.substring(0, 180) + "...";
            }
            throw new IOException("Unable to get current weather data! Response code: " + response.statusCode() + (trimmed.isEmpty() ? "" : " • " + trimmed));
        }

        return OBJECT_MAPPER.readValue(response.body(), WeatherEntity.class);
    }
}
