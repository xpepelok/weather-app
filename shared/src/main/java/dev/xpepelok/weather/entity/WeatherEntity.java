package dev.xpepelok.weather.entity;

public record WeatherEntity(
        String location,
        double temp,
        double feelsLike,
        int pressure,
        int humidity,
        double windSpeed,
        String description,
        long timestampEpoch
) {
}
