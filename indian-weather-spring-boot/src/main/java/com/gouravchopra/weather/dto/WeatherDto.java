package com.gouravchopra.weather.dto;

public record WeatherDto(
        LocationDto location,
        double temperatureCelsius,
        Double feelsLikeCelsius,
        Integer humidityPercent,
        String condition,
        String observedAt,
        String timezone,
        String provider
) {}
