package com.gouravchopra.weather.service;


import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.gouravchopra.weather.dto.LocationDto;
import com.gouravchopra.weather.dto.WeatherDto;
import com.gouravchopra.weather.exception.WeatherProviderException;

@Service
public class WeatherService {
    private static final String GEOCODING_API =
            "https://geocoding-api.open-meteo.com/v1/search";
    private static final String NOMINATIM_API =
            "https://nominatim.openstreetmap.org/search";
    private static final String WEATHER_API =
            "https://api.open-meteo.com/v1/forecast";

    private final RestClient restClient;
    private static final Logger LOG = LoggerFactory.getLogger(WeatherService.class);
    private static volatile long lastNominatimRequestMillis = 0L;

    public WeatherService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<LocationDto> searchLocations(String query) {
        if (query == null || query.trim().length() < 2) {
            throw new IllegalArgumentException("Enter at least 2 characters to search.");
        }
        String name = query.trim();
        List<LocationDto> primary = new ArrayList<>();
        boolean primaryFailed = false;
        try {
            primary = searchOpenMeteo(name);
            LOG.info("Open-Meteo search '{}' returned {} locations", name, primary.size());
        } catch (RestClientException ex) {
            primaryFailed = true;
            LOG.warn("Open-Meteo location search failed: {}", ex.toString());
        }
        if (!primary.isEmpty()) return primary;

        // Same Nominatim query structure as the working console app.
        try {
            List<LocationDto> fallback = searchNominatim(name);
            LOG.info("Nominatim search '{}' returned {} locations", name, fallback.size());
            return fallback;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new WeatherProviderException("Location search interrupted.", ex);
        } catch (RestClientException ex) {
            LOG.error("Nominatim search failed", ex);
            throw new WeatherProviderException(primaryFailed
                    ? "Both geocoding providers failed. Check Spring Boot logs."
                    : "Open-Meteo found no matches and Nominatim failed. Check Spring Boot logs.", ex);
        }
    }

    private List<LocationDto> searchOpenMeteo(String name) {
        String url = GEOCODING_API + "?name=" + encode(name)
                + "&count=100&countryCode=IN&language=en&format=json";
        JsonNode root = restClient.get().uri(URI.create(url))
                .retrieve().body(JsonNode.class);
        List<LocationDto> locations = new ArrayList<>();
        if (root == null || !root.path("results").isArray()) return locations;
        for (JsonNode item : root.path("results")) {
            if (!"IN".equalsIgnoreCase(item.path("country_code").asText())) continue;
            if (!item.hasNonNull("latitude") || !item.hasNonNull("longitude")) continue;
            locations.add(new LocationDto(
                    item.path("id").asText(),
                    item.path("name").asText("Unknown"),
                    item.path("admin1").asText("Not available"),
                    item.path("admin2").asText("Not available"),
                    "India", item.path("latitude").asDouble(),
                    item.path("longitude").asDouble(), "Open-Meteo"));
        }
        return locations;
    }

    private List<LocationDto> searchNominatim(String name)
            throws InterruptedException {
        waitForNominatimRateLimit();
        String url = NOMINATIM_API + "?q=" + encode(name + ", India")
                + "&format=jsonv2&addressdetails=1&countrycodes=in&limit=10";
        JsonNode results = restClient.get().uri(URI.create(url))
                .header("Accept", "application/json")
                .header("User-Agent", "IndianCityWeather/1.0 (Java console weather app)")
                .retrieve().body(JsonNode.class);
        List<LocationDto> locations = new ArrayList<>();
        if (results == null || !results.isArray()) return locations;
        for (JsonNode item : results) {
            JsonNode address = item.path("address");
            if (!"in".equalsIgnoreCase(address.path("country_code").asText())) continue;
            String lat = item.path("lat").asText("");
            String lon = item.path("lon").asText("");
            if (lat.isBlank() || lon.isBlank()) continue;
            String nameValue = item.path("name").asText("");
            if (nameValue.isBlank()) {
                String display = item.path("display_name").asText("Unknown");
                nameValue = display.split(",", 2)[0].trim();
            }
            String district = address.path("state_district").asText("");
            if (district.isBlank()) district = address.path("district").asText("");
            if (district.isBlank()) district = address.path("county").asText("Not available");
            locations.add(new LocationDto(
                    item.path("place_id").asText(lat + "," + lon),
                    nameValue,
                    address.path("state").asText("Not available"),
                    district, "India",
                    Double.parseDouble(lat), Double.parseDouble(lon),
                    "OpenStreetMap Nominatim"));
        }
        return locations;
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static synchronized void waitForNominatimRateLimit()
            throws InterruptedException {
        long wait = 1100L - (System.currentTimeMillis() - lastNominatimRequestMillis);
        if (wait > 0) Thread.sleep(wait);
        lastNominatimRequestMillis = System.currentTimeMillis();
    }

    public WeatherDto getWeather(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException(
                    "Invalid latitude or longitude.");
        }

        String url = UriComponentsBuilder.fromUriString(WEATHER_API)
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("current",
                        "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code")
                .queryParam("timezone", "auto")
                .build()
                .encode()
                .toUriString();

        try {
            JsonNode root = restClient.get().uri(url)
                    .retrieve().body(JsonNode.class);
            JsonNode current = root == null ? null : root.path("current");

            if (current == null || current.isMissingNode()
                    || !current.hasNonNull("temperature_2m")) {
                throw new WeatherProviderException(
                        "Current weather data is unavailable for this location.");
            }

            Integer humidity = current.hasNonNull("relative_humidity_2m")
                    ? current.path("relative_humidity_2m").asInt() : null;
            Double feelsLike = current.hasNonNull("apparent_temperature")
                    ? current.path("apparent_temperature").asDouble() : null;

            LocationDto location = new LocationDto(
                    "coordinates", "Selected location", "Not available",
                    "Not available", "India", latitude, longitude, "Coordinates");

            return new WeatherDto(
                    location,
                    current.path("temperature_2m").asDouble(),
                    feelsLike,
                    humidity,
                    weatherCondition(current.path("weather_code").asInt(-1)),
                    current.path("time").asText("Not available"),
                    root.path("timezone").asText("Not available"),
                    "Open-Meteo");
        } catch (RestClientException ex) {
            throw new WeatherProviderException(
                    "Could not retrieve weather right now. Please try again.", ex);
        }
    }

    public WeatherDto getWeatherForLocation(
            String query, double latitude, double longitude,
            String state, String district) {
        WeatherDto weather = getWeather(latitude, longitude);
        LocationDto selected = new LocationDto(
                null, query, state, district, "India",
                latitude, longitude, "Location search");
        return new WeatherDto(
                selected, weather.temperatureCelsius(),
                weather.feelsLikeCelsius(), weather.humidityPercent(),
                weather.condition(), weather.observedAt(),
                weather.timezone(), weather.provider());
    }

    private String weatherCondition(int code) {
        switch (code) {
            case 0: return "Clear sky";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45:
            case 48: return "Fog";
            case 51:
            case 53:
            case 55: return "Drizzle";
            case 56:
            case 57: return "Freezing drizzle";
            case 61:
            case 63:
            case 65: return "Rain";
            case 66:
            case 67: return "Freezing rain";
            case 71:
            case 73:
            case 75:
            case 77: return "Snow";
            case 80:
            case 81:
            case 82: return "Rain showers";
            case 85:
            case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96:
            case 99: return "Thunderstorm with hail";
            default: return "Unknown weather condition";
        }
    }
}
