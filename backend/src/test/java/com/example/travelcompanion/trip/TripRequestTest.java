package com.example.travelcompanion.trip;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TripRequestTest {
    @Test
    void acceptsEndDateOnOrAfterStartDate() {
        TripRequest request = new TripRequest(
                "San Francisco trip",
                "San Francisco",
                LocalDate.of(2027, 5, 10),
                LocalDate.of(2027, 5, 15));

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void acceptsSameDayTrip() {
        TripRequest request = new TripRequest(
                "Day trip",
                "San Francisco",
                LocalDate.of(2027, 5, 10),
                LocalDate.of(2027, 5, 10));

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        TripRequest request = new TripRequest(
                "Invalid trip",
                "San Francisco",
                LocalDate.of(2027, 5, 15),
                LocalDate.of(2027, 5, 10));

        assertFalse(request.isDateRangeValid());
    }

    @Test
    void dateRangeCheckDoesNotMaskNotNullValidation() {
        TripRequest request = new TripRequest(
                "Missing dates",
                "San Francisco",
                null,
                null);

        assertTrue(request.isDateRangeValid());
    }
}
