package com.gouravchopra.weather.dto;

public record LocationDto(
        String id,
        String name,
        String state,
        String district,
        String country,
        double latitude,
        double longitude,
        String source
) {}
