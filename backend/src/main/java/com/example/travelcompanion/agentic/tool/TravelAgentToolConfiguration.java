package com.example.travelcompanion.agentic.tool;

import com.example.travelcompanion.service.integration.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Configuration
public class TravelAgentToolConfiguration {
    @Bean
    AgentTool searchTravelEmailsTool(ObjectProvider<EmailSearchCapability> provider) {
        return new ConfiguredAgentTool("search_travel_emails",
                "Search the authenticated user's connected email accounts for travel-related messages.",
                schema(Map.of("destination", stringField("Destination to search for in travel emails")), List.of("destination")),
                (args, context) -> provider.getIfAvailable() == null
                        ? unavailable("Email search")
                        : provider.getObject().search(context.authenticatedUserId(), string(args, "destination")));
    }

    @Bean
    AgentTool flightStatusTool(ObjectProvider<FlightStatusCapability> provider) {
        return new ConfiguredAgentTool("get_flight_status",
                "Retrieve current status for a flight number and departure date.",
                schema(Map.of("flightNumber", stringField("Airline flight number"),
                        "departureDate", stringField("Departure date, ISO-8601")), List.of("flightNumber", "departureDate")),
                (args, context) -> provider.getIfAvailable() == null ? unavailable("Flight status")
                        : provider.getObject().lookup(string(args, "flightNumber"), LocalDate.parse(string(args, "departureDate"))));
    }

    @Bean
    AgentTool weatherTool(ObjectProvider<WeatherCapability> provider) {
        return new ConfiguredAgentTool("get_weather_forecast",
                "Retrieve a weather forecast for a location and date.",
                schema(Map.of("location", stringField("City, address or coordinates"),
                        "date", stringField("Forecast date, ISO-8601")), List.of("location", "date")),
                (args, context) -> provider.getIfAvailable() == null ? unavailable("Weather")
                        : provider.getObject().forecast(string(args, "location"), LocalDate.parse(string(args, "date"))));
    }

    @Bean
    AgentTool nearbyPlacesTool(ObjectProvider<PlacesCapability> provider) {
        return new ConfiguredAgentTool("search_nearby_places",
                "Find places and activities near a destination.",
                schema(Map.of("location", stringField("City, address or coordinates"),
                        "category", stringField("Type of place or activity")), List.of("location", "category")),
                (args, context) -> provider.getIfAvailable() == null ? unavailable("Maps and places")
                        : provider.getObject().searchNearby(string(args, "location"), string(args, "category")));
    }

    @Bean
    AgentTool directionsTool(ObjectProvider<DirectionsCapability> provider) {
        return new ConfiguredAgentTool("get_directions",
                "Get a route between two locations.",
                schema(Map.of("origin", stringField("Starting location"),
                        "destination", stringField("Destination"),
                        "mode", stringField("driving, walking, bicycling or transit")),
                        List.of("origin", "destination", "mode")),
                (args, context) -> provider.getIfAvailable() == null ? unavailable("Maps and directions")
                        : provider.getObject().directions(string(args, "origin"), string(args, "destination"), string(args, "mode")));
    }

    private static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        return Map.of("type", "object", "properties", properties, "required", required);
    }

    private static Map<String, Object> stringField(String description) {
        return Map.of("type", "string", "description", description);
    }

    private static String string(Map<String, Object> args, String name) {
        Object value = args.get(name);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalArgumentException("Tool argument '" + name + "' must be a non-blank string.");
        }
        return text.trim();
    }

    private static String unavailable(String capability) {
        return capability + " provider is not configured yet. Do not invent a result; tell the user this capability is not available.";
    }
}
