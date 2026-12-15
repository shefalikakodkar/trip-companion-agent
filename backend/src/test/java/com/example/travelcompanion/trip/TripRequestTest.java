package com.example.travelcompanion.trip;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TripRequestTest {
    @Test
    void acceptsValidDateRange() {
        TripRequest request = request(
                LocalDate.of(2027, 5, 10),
                LocalDate.of(2027, 5, 15));

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void acceptsSameDayTrip() {
        TripRequest request = request(
                LocalDate.of(2027, 5, 10),
                LocalDate.of(2027, 5, 10));

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void acceptsTripWithoutDates() {
        TripRequest request = request(null, null);

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void acceptsTripWithOnlyStartDate() {
        TripRequest request = request(LocalDate.of(2027, 5, 10), null);

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void acceptsTripWithOnlyEndDate() {
        TripRequest request = request(null, LocalDate.of(2027, 5, 15));

        assertTrue(request.isDateRangeValid());
    }

    @Test
    void rejectsEndDateBeforeStartDateWhenBothArePresent() {
        TripRequest request = request(
                LocalDate.of(2027, 5, 15),
                LocalDate.of(2027, 5, 10));

        assertFalse(request.isDateRangeValid());
    }

    private TripRequest request(LocalDate startDate, LocalDate endDate) {
        return new TripRequest("San Francisco trip", "San Francisco", startDate, endDate);
    }
}
