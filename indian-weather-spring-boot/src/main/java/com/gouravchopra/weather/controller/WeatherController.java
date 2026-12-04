package com.gouravchopra.weather.controller;

import com.gouravchopra.weather.dto.LocationDto;
import com.gouravchopra.weather.dto.WeatherDto;
import com.gouravchopra.weather.service.WeatherService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class WeatherController {
    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/locations")
    public List<LocationDto> searchLocations(
            @RequestParam @NotBlank(message = "Search query cannot be blank") String query) {
        if (query.trim().length() < 2) {
            throw new IllegalArgumentException("Enter at least 2 characters to search.");
        }
        return weatherService.searchLocations(query.trim());
    }

    @GetMapping("/weather")
    public WeatherDto getWeather(
            @RequestParam
            @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
            double latitude,
            @RequestParam
            @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
            double longitude,
            @RequestParam(defaultValue = "Selected location") String name,
            @RequestParam(defaultValue = "Not available") String state,
            @RequestParam(defaultValue = "Not available") String district) {
        return weatherService.getWeatherForLocation(
                name, latitude, longitude, state, district);
    }
}
