package com.example.travelcompanion.infrastructure.mcp;

import com.example.travelcompanion.service.integration.*;
import com.example.travelcompanion.user.CurrentUserService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Protocol adapter for the application's external travel capabilities.
 * Provider-specific REST adapters implement the service-layer ports.
 */
@Component
public class TravelIntegrationMcpTools {
    private final ObjectProvider<EmailSearchCapability> emailSearch;
    private final CurrentUserService currentUser;
    private final ObjectProvider<FlightStatusCapability> flightStatus;
    private final ObjectProvider<WeatherCapability> weather;
    private final ObjectProvider<PlacesCapability> places;
    private final ObjectProvider<DirectionsCapability> directions;

    public TravelIntegrationMcpTools(ObjectProvider<EmailSearchCapability> emailSearch,
                                     CurrentUserService currentUser,
                                     ObjectProvider<FlightStatusCapability> flightStatus,
                                     ObjectProvider<WeatherCapability> weather,
                                     ObjectProvider<PlacesCapability> places,
                                     ObjectProvider<DirectionsCapability> directions) {
        this.emailSearch = emailSearch;
        this.currentUser = currentUser;
        this.flightStatus = flightStatus;
        this.weather = weather;
        this.places = places;
        this.directions = directions;
    }

    @McpTool(name = "search_travel_emails", description = "Search the authenticated user's connected email accounts for travel-related messages.")
    public String searchTravelEmails(@McpToolParam(description = "Destination to search for in travel-related emails") String destination) {
        var capability = emailSearch.getIfAvailable();
        return capability == null ? unavailable("Email search")
                : capability.search(currentUser.requireCurrentUser().getId(), destination);
    }

    @McpTool(name = "get_flight_status", description = "Retrieve current status for a flight number and departure date.")
    public String getFlightStatus(
            @McpToolParam(description = "Airline flight number, for example UA123") String flightNumber,
            @McpToolParam(description = "Departure date in ISO-8601 format") String departureDate) {
        var capability = flightStatus.getIfAvailable();
        return capability == null ? unavailable("Flight status")
                : capability.lookup(flightNumber, LocalDate.parse(departureDate));
    }

    @McpTool(name = "get_weather_forecast", description = "Retrieve a forecast for a location and date.")
    public String getWeatherForecast(
            @McpToolParam(description = "City, address, or coordinates") String location,
            @McpToolParam(description = "Forecast date in ISO-8601 format") String date) {
        var capability = weather.getIfAvailable();
        return capability == null ? unavailable("Weather")
                : capability.forecast(location, LocalDate.parse(date));
    }

    @McpTool(name = "search_nearby_places", description = "Find places and activities near a destination.")
    public String searchNearbyPlaces(
            @McpToolParam(description = "City, address, or coordinates") String location,
            @McpToolParam(description = "Type of activity or place, such as museums, parks, or restaurants") String category) {
        var capability = places.getIfAvailable();
        return capability == null ? unavailable("Maps and places")
                : capability.searchNearby(location, category);
    }

    @McpTool(name = "get_directions", description = "Get a route between two locations.")
    public String getDirections(
            @McpToolParam(description = "Starting location") String origin,
            @McpToolParam(description = "Destination") String destination,
            @McpToolParam(description = "Travel mode, for example driving, walking, bicycling, or transit") String mode) {
        var capability = directions.getIfAvailable();
        return capability == null ? unavailable("Maps and directions")
                : capability.directions(origin, destination, mode);
    }

    private String unavailable(String capability) {
        return capability + " provider is not configured yet. Do not invent a result; tell the user this capability is not available.";
    }
}
