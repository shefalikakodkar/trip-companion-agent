package com.example.travelcompanion.infrastructure.integration.flight;

import com.example.travelcompanion.service.integration.FlightStatusCapability;
import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class AviationstackFlightStatusAdapter implements FlightStatusCapability {
    private final RestClient client;
    private final String accessKey;

    public AviationstackFlightStatusAdapter(
            @Value("${app.integrations.aviationstack.access-key:}") String accessKey) {
        this.client = RestClient.create();
        this.accessKey = accessKey;
    }

    @Override
    public String lookup(String flightNumber, LocalDate departureDate) {
        if (accessKey == null || accessKey.isBlank()) {
            return "Flight status is not configured. Add AVIATIONSTACK_ACCESS_KEY to the backend environment.";
        }
        if (departureDate.isAfter(LocalDate.now())) {
            return "Upcoming flight schedules are not available on the Aviationstack free plan. "
                    + "Live status can be checked on the departure date; future schedules require a paid plan.";
        }
        if (departureDate.isBefore(LocalDate.now())) {
            return "Historical flight status is not available on the Aviationstack free plan.";
        }
        JsonNode response = client.get()
                .uri(uri -> uri.scheme("https").host("api.aviationstack.com").path("/v1/flights")
                        .queryParam("access_key", accessKey).queryParam("flight_iata", flightNumber).build())
                .retrieve().body(JsonNode.class);
        JsonNode flights = response == null ? null : response.path("data");
        if (flights == null || !flights.isArray() || flights.isEmpty()) {
            return "No flight status was returned for " + flightNumber + " on " + departureDate + ".";
        }
        JsonNode flight = flights.get(0);
        JsonNode departure = flight.path("departure");
        JsonNode arrival = flight.path("arrival");
        return "Flight " + flight.path("flight").path("iata").asText(flightNumber)
                + " on " + departureDate + ": " + flight.path("flight_status").asText("status unavailable")
                + ". Departure: " + airport(departure) + ", scheduled "
                + departure.path("scheduled").asText("unknown") + ", estimated "
                + departure.path("estimated").asText("not provided") + ", gate "
                + departure.path("gate").asText("not provided")
                + ". Arrival: " + airport(arrival) + ", scheduled "
                + arrival.path("scheduled").asText("unknown") + ", estimated "
                + arrival.path("estimated").asText("not provided") + ", gate "
                + arrival.path("gate").asText("not provided")
                + ". Source: Aviationstack; verify with the airline for operational changes.";
    }

    private String airport(JsonNode airport) {
        return airport.path("airport").asText("airport unavailable")
                + " (" + airport.path("iata").asText("code unavailable") + ")";
    }
}