package com.example.travelcompanion.domain.trip;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TripTest {
    @Test
    void planningNormalizesNameAndDestination() {
        Trip trip = Trip.plan("  Summer break  ", new Destination("  San Francisco  "),
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 8));

        assertEquals("Summer break", trip.name());
        assertEquals("San Francisco", trip.destination().value());
    }

    @Test
    void rejectsInvalidDateRange() {
        assertThrows(IllegalArgumentException.class, () -> Trip.plan("Trip",
                new Destination("Chicago"), LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 1)));
    }

    @Test
    void domainOwnsRenameAndRescheduleBehavior() {
        Trip trip = Trip.plan("Trip", new Destination("Chicago"), null, null);
        trip.rename("  Updated trip ");
        trip.reschedule(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 4));

        assertEquals("Updated trip", trip.name());
        assertTrue(trip.isUpcoming(LocalDate.of(2027, 6, 1)));
        assertTrue(trip.isActiveOn(LocalDate.of(2027, 7, 2)));
        assertFalse(trip.isActiveOn(LocalDate.of(2027, 7, 5)));
    }

    @Test
    void permitsPartiallyKnownDates() {
        Trip trip = Trip.plan("Trip", new Destination("Chicago"), LocalDate.of(2027, 7, 1), null);
        assertTrue(trip.isActiveOn(LocalDate.of(2027, 8, 1)));
    }
}
