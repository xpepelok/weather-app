package dev.xpepelok.weather.service.weather;

import dev.xpepelok.weather.entity.WeatherEntity;

public interface OpenWeatherService {
    WeatherEntity getWeather(String city, String lang, String units);

    WeatherEntity getWeather(double latitude, double longitude, String lang, String units);
}
