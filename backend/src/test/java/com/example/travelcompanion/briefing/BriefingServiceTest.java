package com.example.travelcompanion.briefing;

import com.example.travelcompanion.domain.briefing.Briefing;
import com.example.travelcompanion.domain.briefing.BriefingRepositoryPort;
import com.example.travelcompanion.domain.trip.Destination;
import com.example.travelcompanion.domain.trip.Trip;
import com.example.travelcompanion.reservation.ReservationResponse;
import com.example.travelcompanion.reservation.ReservationService;
import com.example.travelcompanion.service.integration.DirectionsCapability;
import com.example.travelcompanion.service.integration.FlightStatusCapability;
import com.example.travelcompanion.service.integration.PlacesCapability;
import com.example.travelcompanion.service.integration.WeatherCapability;
import com.example.travelcompanion.trip.TripService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BriefingServiceTest {
    @Test
    void generatesBriefingUsingLiveTravelCapabilitiesAndReservationContext() {
        UUID tripId = UUID.randomUUID();
        LocalDate departure = LocalDate.now().plusDays(1);
        Trip trip = Trip.reconstitute(tripId, "San Francisco", new Destination("San Francisco"),
                departure, departure.plusDays(3), Instant.now());
        TripService trips = mock(TripService.class);
        ReservationService reservations = mock(ReservationService.class);
        BriefingRepositoryPort repository = mock(BriefingRepositoryPort.class);
        WeatherCapability weather = mock(WeatherCapability.class);
        FlightStatusCapability flightStatus = mock(FlightStatusCapability.class);
        PlacesCapability places = mock(PlacesCapability.class);
        DirectionsCapability directions = mock(DirectionsCapability.class);

        when(trips.requireOwnedTrip(tripId)).thenReturn(trip);
        when(reservations.findForTrip(tripId)).thenReturn(List.of(
                new ReservationResponse(UUID.randomUUID(), "FLIGHT", "United UA123", "United",
                        "ABC123", "Traveler", OffsetDateTime.now().plusDays(1), null, "SFO"),
                new ReservationResponse(UUID.randomUUID(), "HOTEL", "Hilton Union Square", "Hilton",
                        "HOTEL123", "Traveler", OffsetDateTime.now().plusDays(1), null,
                        "Hilton Union Square, San Francisco")));
        when(weather.forecast("San Francisco", departure)).thenReturn("Sunny, high 19 C.");
        when(flightStatus.lookup("UA123", departure)).thenReturn("On time.");
        when(places.searchNearby("San Francisco", "restaurants")).thenReturn("Nearby restaurants.");
        when(places.searchNearby("San Francisco", "attractions")).thenReturn("Nearby attractions.");
        when(directions.directions("SFO", "Hilton Union Square, San Francisco", "driving"))
                .thenReturn("About 20 minutes by car.");
        when(repository.save(any(Briefing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BriefingService service = new BriefingService(repository, trips, reservations,
                weather, flightStatus, places, directions);
        BriefingResponse response = service.generatePlaceholder(tripId, departure);

        assertEquals("READY", response.status());
        assertTrue(response.content().contains("Sunny, high 19 C."));
        assertTrue(response.content().contains("On time."));
        assertTrue(response.content().contains("Nearby restaurants."));
        assertTrue(response.content().contains("Nearby attractions."));
        assertTrue(response.content().contains("About 20 minutes by car."));
        verify(flightStatus).lookup("UA123", departure);
    }
}
