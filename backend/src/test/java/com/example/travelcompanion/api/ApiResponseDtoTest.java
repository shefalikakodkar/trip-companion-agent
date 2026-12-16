package com.example.travelcompanion.api;

import com.example.travelcompanion.briefing.Briefing;
import com.example.travelcompanion.briefing.BriefingResponse;
import com.example.travelcompanion.reservation.Reservation;
import com.example.travelcompanion.reservation.ReservationResponse;
import com.example.travelcompanion.trip.Trip;
import com.example.travelcompanion.trip.TripResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiResponseDtoTest {

    @Test
    void tripResponseContainsOnlyPublicTripFields() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-16T18:00:00Z");
        Trip trip = mock(Trip.class);
        when(trip.getId()).thenReturn(id);
        when(trip.getName()).thenReturn("San Francisco");
        when(trip.getPrimaryDestination()).thenReturn("San Francisco");
        when(trip.getStartDate()).thenReturn(LocalDate.of(2027, 5, 10));
        when(trip.getEndDate()).thenReturn(LocalDate.of(2027, 5, 15));
        when(trip.getCreatedAt()).thenReturn(createdAt);

        TripResponse response = TripResponse.from(trip);

        assertEquals(id, response.id());
        assertEquals("San Francisco", response.name());
        assertEquals("San Francisco", response.primaryDestination());
        assertEquals(LocalDate.of(2027, 5, 10), response.startDate());
        assertEquals(LocalDate.of(2027, 5, 15), response.endDate());
        assertEquals(createdAt, response.createdAt());
        assertRecordComponents(TripResponse.class,
                "id", "name", "primaryDestination", "startDate", "endDate", "createdAt");
    }

    @Test
    void reservationResponseContainsOnlyReservationFields() {
        UUID id = UUID.randomUUID();
        OffsetDateTime startsAt = OffsetDateTime.parse("2027-05-10T10:00:00-07:00");
        Reservation reservation = mock(Reservation.class);
        when(reservation.getId()).thenReturn(id);
        when(reservation.getReservationType()).thenReturn("FLIGHT");
        when(reservation.getTitle()).thenReturn("SFO flight");
        when(reservation.getProvider()).thenReturn("United");
        when(reservation.getConfirmationNumber()).thenReturn("ABC123");
        when(reservation.getTraveler()).thenReturn("Traveler");
        when(reservation.getStartsAt()).thenReturn(startsAt);
        when(reservation.getEndsAt()).thenReturn(null);
        when(reservation.getLocation()).thenReturn("SFO");

        ReservationResponse response = ReservationResponse.from(reservation);

        assertEquals(id, response.id());
        assertEquals("FLIGHT", response.reservationType());
        assertEquals("SFO flight", response.title());
        assertEquals(startsAt, response.startsAt());
        assertRecordComponents(ReservationResponse.class,
                "id", "reservationType", "title", "provider", "confirmationNumber",
                "traveler", "startsAt", "endsAt", "location");
    }

    @Test
    void briefingResponseContainsOnlyBriefingFields() {
        UUID id = UUID.randomUUID();
        Instant generatedAt = Instant.parse("2026-12-16T18:00:00Z");
        Briefing briefing = mock(Briefing.class);
        when(briefing.getId()).thenReturn(id);
        when(briefing.getBriefingDate()).thenReturn(LocalDate.of(2027, 5, 10));
        when(briefing.getContent()).thenReturn("Your trip briefing");
        when(briefing.getStatus()).thenReturn("PLACEHOLDER");
        when(briefing.getGeneratedAt()).thenReturn(generatedAt);

        BriefingResponse response = BriefingResponse.from(briefing);

        assertEquals(id, response.id());
        assertEquals("Your trip briefing", response.content());
        assertEquals(generatedAt, response.generatedAt());
        assertRecordComponents(BriefingResponse.class,
                "id", "briefingDate", "content", "status", "generatedAt");
    }

    private void assertRecordComponents(Class<?> type, String... expected) {
        List<String> actual = Arrays.stream(type.getRecordComponents())
                .map(component -> component.getName())
                .toList();
        assertEquals(List.of(expected), actual);
    }
}
