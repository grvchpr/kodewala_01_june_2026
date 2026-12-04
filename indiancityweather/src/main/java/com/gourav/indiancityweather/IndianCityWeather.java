package com.gourav.indiancityweather;




import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class IndianCityWeather {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final String GEOCODING_API =
            "https://geocoding-api.open-meteo.com/v1/search";

    private static final String NOMINATIM_API =
            "https://nominatim.openstreetmap.org/search";

    private static final String WEATHER_API =
            "https://api.open-meteo.com/v1/forecast";

    private static final int MAX_RETRIES = 3;

    // Nominatim public service requires a maximum of
    // one request per second.
    private static long lastNominatimRequestMillis = 0;

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            boolean running = true;

            while (running) {
                printMainMenu();

                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        searchWeatherMenu(scanner);
                        break;

                    case "2":
                        printAbout();
                        break;

                    case "0":
                        running = false;
                        printExitMessage();
                        break;

                    default:
                        printError("Invalid option. Choose 1, 2, or 0.");
                }
            }

        } catch (Exception e) {
            printError("Application error: " + e.getMessage());
        }
    }

    // ================= MAIN MENU =================

    private static void printMainMenu() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("              INDIAN WEATHER APP");
        System.out.println("==================================================");
        System.out.println("  1. Search weather by location");
        System.out.println("  2. About this application");
        System.out.println("  0. Exit");
        System.out.println("--------------------------------------------------");
    }

    private static void printAbout() {
        System.out.println();
        System.out.println("--------------- ABOUT THE APP -------------------");
        System.out.println("Search Indian cities, towns and villages.");
        System.out.println("Primary geocoder : Open-Meteo");
        System.out.println("Fallback geocoder: OpenStreetMap Nominatim");
        System.out.println("Weather provider : Open-Meteo");
        System.out.println("Temperature unit: Celsius");
        System.out.println("--------------------------------------------------");
    }

    private static void printExitMessage() {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  Thank you for using Indian Weather App!");
        System.out.println("==================================================");
    }

    // ================= SEARCH MENU =================

    private static void searchWeatherMenu(Scanner scanner) {

        boolean searching = true;

        while (searching) {

            System.out.println();
            System.out.println("--------------- WEATHER SEARCH ------------------");
            System.out.println("Enter a city, town or village name.");
            System.out.println("Tip: Add the state to narrow down results.");
            System.out.println("Type BACK to return to the main menu.");
            System.out.println("--------------------------------------------------");

            System.out.print("Location name: ");
            String searchName = scanner.nextLine().trim();

            if (searchName.equalsIgnoreCase("BACK")) {
                searching = false;
                continue;
            }

            if (searchName.isEmpty()) {
                printError("Location name cannot be empty.");
                continue;
            }

            try {
                List<JsonNode> locations =
                        searchLocations(scanner, searchName);

                if (locations == null) {
                    continue;
                }

                if (locations.isEmpty()) {
                    printWarning("No matching Indian location was found.");
                    System.out.println(
                            "Try another spelling or include the state.");
                    continue;
                }

                JsonNode selectedLocation =
                        selectLocation(scanner, locations);

                if (selectedLocation == null) {
                    continue;
                }

                showWeather(scanner, selectedLocation);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                printError("Request interrupted.");
                searching = false;

            } catch (Exception e) {
                printError("Search failed: " + e.getMessage());
            }
        }
    }

    // ================= PRIMARY + FALLBACK SEARCH =================

    private static List<JsonNode> searchLocations(
            Scanner scanner,
            String searchName) throws Exception {

        System.out.println();
        System.out.println("[1/2] Searching Open-Meteo...");

        String encodedName = URLEncoder.encode(
                searchName, StandardCharsets.UTF_8);

        String url = GEOCODING_API
                + "?name=" + encodedName
                + "&count=100"
                + "&countryCode=IN"
                + "&language=en"
                + "&format=json";

        JsonNode response = getJsonWithRetry(
                scanner, url, "Open-Meteo location search");

        if (response == null) {
            printWarning("Primary search unavailable.");
            System.out.println("Trying fallback geocoder...");
        } else {
            List<JsonNode> primaryResults =
                    extractOpenMeteoLocations(response);

            if (!primaryResults.isEmpty()) {
                System.out.println(
                        "Location found using Open-Meteo.");
                return primaryResults;
            }

            System.out.println(
                    "No primary matches. Trying fallback search...");
        }

        // Fallback runs only if the primary search failed
        // or returned no matching Indian locations.
        System.out.println("[2/2] Searching OpenStreetMap...");

        try {
            List<JsonNode> fallbackResults =
                    searchNominatim(searchName);

            if (!fallbackResults.isEmpty()) {
                System.out.println(
                        "Location found using OpenStreetMap.");
            }

            return fallbackResults;

        } catch (InterruptedException e) {
            throw e;

        } catch (Exception e) {
            printError("Fallback search failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static List<JsonNode> extractOpenMeteoLocations(
            JsonNode response) {

        List<JsonNode> locations = new ArrayList<>();
        JsonNode results = response.path("results");

        if (results.isArray()) {
            for (JsonNode location : results) {
                if ("IN".equalsIgnoreCase(
                        location.path("country_code").asText())) {
                    locations.add(location);
                }
            }
        }

        return locations;
    }

    // ================= NOMINATIM FALLBACK =================

    private static List<JsonNode> searchNominatim(
            String searchName) throws Exception {

        waitForNominatimRateLimit();

        String query = URLEncoder.encode(
                searchName + ", India",
                StandardCharsets.UTF_8);

        String url = NOMINATIM_API
                + "?q=" + query
                + "&format=jsonv2"
                + "&addressdetails=1"
                + "&countrycodes=in"
                + "&limit=10";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("User-Agent",
                        "IndianCityWeather/1.0 (Java console weather app)")
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Nominatim returned HTTP "
                            + response.statusCode());
        }

        JsonNode results = MAPPER.readTree(response.body());
        List<JsonNode> locations = new ArrayList<>();

        if (!results.isArray()) {
            return locations;
        }

        for (JsonNode result : results) {

            JsonNode address = result.path("address");

            // Keep India-only results.
            if (!"in".equalsIgnoreCase(
                    address.path("country_code").asText())) {
                continue;
            }

            String latitudeText = result.path("lat").asText();
            String longitudeText = result.path("lon").asText();

            if (latitudeText.isEmpty() || longitudeText.isEmpty()) {
                continue;
            }

            // Normalize Nominatim data into the same structure
            // used by the rest of this application.
            ObjectNode location = MAPPER.createObjectNode();

            String name = result.path("name").asText("");

            if (name.isEmpty()) {
                name = firstPart(
                        result.path("display_name").asText("Unknown"));
            }

            location.put("name", name);
            location.put("latitude",
                    Double.parseDouble(latitudeText));
            location.put("longitude",
                    Double.parseDouble(longitudeText));
            location.put("country_code", "IN");
            location.put("country", "India");
            location.put("admin1",
                    address.path("state").asText("Not available"));

            String district = address.path("state_district").asText("");

            if (district.isEmpty()) {
                district = address.path("district").asText("");
            }

            if (district.isEmpty()) {
                district = address.path("county").asText(
                        "Not available");
            }

            location.put("admin2", district);
            location.put("source", "OpenStreetMap Nominatim");
            location.put("display_name",
                    result.path("display_name").asText(name));

            locations.add(location);
        }

        return locations;
    }

    private static String firstPart(String value) {
        int comma = value.indexOf(',');
        return comma >= 0 ? value.substring(0, comma).trim() : value;
    }

    private static void waitForNominatimRateLimit()
            throws InterruptedException {

        synchronized (IndianCityWeather.class) {
            long now = System.currentTimeMillis();
            long elapsed = now - lastNominatimRequestMillis;
            long waitMillis = 1100 - elapsed;

            if (waitMillis > 0) {
                Thread.sleep(waitMillis);
            }

            lastNominatimRequestMillis =
                    System.currentTimeMillis();
        }
    }

    // ================= LOCATION SELECTION =================

    private static JsonNode selectLocation(
            Scanner scanner,
            List<JsonNode> locations) {

        System.out.println();
        System.out.println("--------------- MATCHING LOCATIONS --------------");

        for (int i = 0; i < locations.size(); i++) {
            JsonNode location = locations.get(i);

            String name = location.path("name").asText("Unknown");
            String state = location.path("admin1")
                    .asText("State unavailable");
            String district = location.path("admin2")
                    .asText("District unavailable");
            String source = location.path("source")
                    .asText("Open-Meteo");

            System.out.printf(
                    "%2d. %s | State: %s | District: %s | Source: %s%n",
                    i + 1, name, state, district, source);
        }

        System.out.println("--------------------------------------------------");
        System.out.println("Enter a result number, or 0 to cancel.");

        while (true) {
            System.out.print("Your selection: ");
            String input = scanner.nextLine().trim();

            try {
                int choice = Integer.parseInt(input);

                if (choice == 0) {
                    return null;
                }

                if (choice >= 1 && choice <= locations.size()) {
                    return locations.get(choice - 1);
                }

            } catch (NumberFormatException ignored) {
                // Handle invalid input below.
            }

            printError("Enter a number between 0 and "
                    + locations.size() + ".");
        }
    }

    // ================= WEATHER =================

    private static void showWeather(
            Scanner scanner,
            JsonNode location) throws Exception {

        double latitude = location.path("latitude").asDouble();
        double longitude = location.path("longitude").asDouble();

        String url = WEATHER_API
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,"
                + "relative_humidity_2m,"
                + "apparent_temperature,"
                + "weather_code"
                + "&timezone=auto";

        JsonNode response = getJsonWithRetry(
                scanner, url, "weather request");

        if (response == null) {
            return;
        }

        JsonNode current = response.path("current");

        if (!current.has("temperature_2m")
                || current.path("temperature_2m").isNull()) {
            printWarning("Current temperature is unavailable.");
            return;
        }

        displayWeather(location, current);
    }

    private static void displayWeather(
            JsonNode location,
            JsonNode current) {

        String name = location.path("name").asText("Unknown");
        String state = location.path("admin1").asText("Not available");
        String district = location.path("admin2").asText("Not available");

        double temperature =
                current.path("temperature_2m").asDouble();

        double feelsLike =
                current.path("apparent_temperature").asDouble(temperature);

        int humidity =
                current.path("relative_humidity_2m").asInt(-1);

        int weatherCode =
                current.path("weather_code").asInt(-1);

        String time = current.path("time").asText("Not available");

        System.out.println();
        System.out.println("+------------------------------------------------+");
        System.out.println("|                 WEATHER REPORT                 |");
        System.out.println("+------------------------------------------------+");
        System.out.printf("| Location    : %-34s |%n", fit(name, 34));
        System.out.printf("| State       : %-34s |%n", fit(state, 34));
        System.out.printf("| District    : %-34s |%n", fit(district, 34));
        System.out.println("+------------------------------------------------+");
        System.out.printf("| Temperature : %6.1f C                         |%n",
                temperature);
        System.out.printf("| Feels like  : %6.1f C                         |%n",
                feelsLike);

        if (humidity >= 0) {
            System.out.printf("| Humidity    : %5d%%                           |%n",
                    humidity);
        } else {
            System.out.println("| Humidity    : Not available                   |");
        }

        System.out.printf("| Condition   : %-34s |%n",
                fit(getWeatherCondition(weatherCode), 34));
        System.out.printf("| Local time  : %-34s |%n", fit(time, 34));
        System.out.println("+------------------------------------------------+");
        System.out.println("| Weather data: Open-Meteo                       |");
        System.out.println("+------------------------------------------------+");
    }

    private static String fit(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }

    // ================= RETRY SUPPORT =================

    private static JsonNode getJsonWithRetry(
            Scanner scanner,
            String url,
            String operation) throws InterruptedException {

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                System.out.printf(
                        "%nFetching %s (attempt %d/%d)...%n",
                        operation, attempt, MAX_RETRIES);

                return getJson(url);

            } catch (InterruptedException e) {
                throw e;

            } catch (Exception e) {
                System.out.println(
                        "Request failed: " + e.getMessage());

                if (attempt == MAX_RETRIES) {
                    printError("Maximum retry attempts reached.");
                    return null;
                }

                System.out.print("Retry this request? (Y/N): ");
                String answer = scanner.nextLine().trim();

                if (!answer.equalsIgnoreCase("Y")
                        && !answer.equalsIgnoreCase("YES")) {
                    System.out.println("Request cancelled.");
                    return null;
                }
            }
        }

        return null;
    }

    private static JsonNode getJson(String url) throws Exception {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "HTTP status " + response.statusCode());
        }

        JsonNode json = MAPPER.readTree(response.body());

        if (json.path("error").asBoolean(false)) {
            throw new RuntimeException(
                    json.path("reason").asText("API error"));
        }

        return json;
    }

    // ================= WEATHER CONDITIONS =================

    private static String getWeatherCondition(int code) {

        switch (code) {
            case 0:
                return "Clear sky";
            case 1:
                return "Mainly clear";
            case 2:
                return "Partly cloudy";
            case 3:
                return "Overcast";
            case 45:
            case 48:
                return "Fog";
            case 51:
            case 53:
            case 55:
                return "Drizzle";
            case 56:
            case 57:
                return "Freezing drizzle";
            case 61:
            case 63:
            case 65:
                return "Rain";
            case 66:
            case 67:
                return "Freezing rain";
            case 71:
            case 73:
            case 75:
            case 77:
                return "Snow";
            case 80:
            case 81:
            case 82:
                return "Rain showers";
            case 85:
            case 86:
                return "Snow showers";
            case 95:
                return "Thunderstorm";
            case 96:
            case 99:
                return "Thunderstorm with hail";
            default:
                return "Unknown weather condition";
        }
    }

    // ================= CONSOLE MESSAGES =================

    private static void printError(String message) {
        System.out.println();
        System.out.println("[ERROR] " + message);
    }

    private static void printWarning(String message) {
        System.out.println();
        System.out.println("[WARNING] " + message);
    }
}
