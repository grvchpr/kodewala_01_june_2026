# Indian Weather — Spring Boot REST API + Web UI

A Java 21 / Spring Boot application that searches Indian locations and retrieves current weather from Open-Meteo.

## Features

- REST endpoint for searching locations.
- REST endpoint for current weather by coordinates.
- DTOs, service layer, controller, and global exception handling.
- Browser-based responsive web UI served by Spring Boot.
- Supports locations available in Open-Meteo's geocoding database. It cannot guarantee every village is indexed.
- No API key required for the Open-Meteo endpoints used here.

## Requirements

- JDK 21
- Maven 3.6+
- Internet connection

## Run

From the project root:

```bash
mvn clean spring-boot:run
```

Open:

http://localhost:8080

## API examples

Search for locations:

```bash
curl "http://localhost:8080/api/locations?query=Indore"
```

Get weather (replace coordinates with a result from the search endpoint):

```bash
curl "http://localhost:8080/api/weather?latitude=22.7196&longitude=75.8577&name=Indore&state=Madhya%20Pradesh&district=Indore"
```

## Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/locations?query=Indore` | Search Indian locations |
| GET | `/api/weather?latitude=22.72&longitude=75.85&name=Indore` | Fetch current weather |

The web UI calls these endpoints using `fetch`.

## Project structure

```text
src/main/java/com/gouravchopra/weather/
├── IndianWeatherApplication.java
├── config/RestClientConfig.java
├── controller/WeatherController.java
├── dto/ApiError.java
├── dto/LocationDto.java
├── dto/WeatherDto.java
├── exception/GlobalExceptionHandler.java
├── exception/LocationNotFoundException.java
├── exception/WeatherProviderException.java
└── service/WeatherService.java

src/main/resources/
├── application.properties
└── static/index.html
```

## Notes

- Weather values are estimates returned by Open-Meteo for the selected coordinates.
- Location availability depends on the upstream geocoding database.
- Public API access, rate limits, and terms can change; check the provider documentation before deploying a public production service.
