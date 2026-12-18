package com.example.travelcompanion.infrastructure.integration.weather;

import com.example.travelcompanion.service.integration.WeatherCapability;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class OpenMeteoWeatherAdapter implements WeatherCapability {
    private final RestClient client;

    public OpenMeteoWeatherAdapter(RestClient.Builder builder) {
        this.client = builder.build();
    }

    @Override
    public String forecast(String location, LocalDate date) {
        JsonNode coordinates = client.get()
                .uri(uri -> uri.scheme("https").host("geocoding-api.open-meteo.com")
                        .path("/v1/search").queryParam("name", location)
                        .queryParam("count", 1).queryParam("language", "en")
                        .queryParam("format", "json").build())
                .retrieve().body(JsonNode.class);
        JsonNode results = coordinates == null ? null : coordinates.path("results");
        if (results == null || !results.isArray() || results.isEmpty()) {
            return "No weather location could be found for " + location + ".";
        }

        JsonNode place = results.get(0);
        double latitude = place.path("latitude").asDouble();
        double longitude = place.path("longitude").asDouble();
        JsonNode forecast = client.get()
                .uri(uri -> uri.scheme("https").host("api.open-meteo.com")
                        .path("/v1/forecast").queryParam("latitude", latitude)
                        .queryParam("longitude", longitude)
                        .queryParam("daily", "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max")
                        .queryParam("timezone", "auto").queryParam("start_date", date)
                        .queryParam("end_date", date).build())
                .retrieve().body(JsonNode.class);

        JsonNode daily = forecast == null ? null : forecast.path("daily");
        if (daily == null || !daily.path("time").isArray() || daily.path("time").isEmpty()) {
            return "A forecast is not available for " + location + " on " + date + ".";
        }
        String placeName = place.path("name").asText(location);
        String country = place.path("country").asText("");
        String day = daily.path("time").get(0).asText(date.toString());
        String high = value(daily.path("temperature_2m_max"), 0);
        String low = value(daily.path("temperature_2m_min"), 0);
        String rain = value(daily.path("precipitation_probability_max"), 0);
        int code = daily.path("weather_code").isArray()
                ? daily.path("weather_code").get(0).asInt(-1) : -1;
        return "Weather for " + placeName + (country.isBlank() ? "" : ", " + country)
                + " on " + day + ": " + weatherDescription(code)
                + ", high " + high + "°C, low " + low + "°C, maximum precipitation probability "
                + rain + "%. Weather data by Open-Meteo.com (https://open-meteo.com), CC BY 4.0.";
    }

    private String value(JsonNode values, int index) {
        return values != null && values.isArray() && values.size() > index
                ? values.get(index).asText("unknown") : "unknown";
    }

    private String weatherDescription(int code) {
        if (code == 0) return "clear";
        if (code <= 3 && code >= 1) return "partly cloudy";
        if (code <= 48 && code >= 45) return "fog";
        if (code <= 67 && code >= 51) return "rain or drizzle";
        if (code <= 77 && code >= 71) return "snow";
        if (code <= 82 && code >= 80) return "rain showers";
        if (code <= 86 && code >= 85) return "snow showers";
        if (code <= 99 && code >= 95) return "thunderstorms";
        return "weather conditions unavailable";
    }
}