package dev.xpepelok.weather.configuration.properties;


import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@AllArgsConstructor
@ConfigurationProperties("openweathermap.api")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OpenWeatherMapProperties {
    String baseUrl;
    String token;
    String units;
    String lang;
}
