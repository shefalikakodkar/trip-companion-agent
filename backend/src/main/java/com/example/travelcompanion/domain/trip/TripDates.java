package com.example.travelcompanion.domain.trip;

import java.time.LocalDate;

/**
 * Trip date value object. Either boundary may be unknown, but when both are
 * known the end cannot precede the start.
 */
public record TripDates(LocalDate startDate, LocalDate endDate) {
    public TripDates {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Trip end date must be on or after its start date.");
        }
    }

    public boolean isUpcoming(LocalDate today) {
        return startDate != null && startDate.isAfter(today);
    }

    public boolean includes(LocalDate date) {
        return (startDate == null || !date.isBefore(startDate))
                && (endDate == null || !date.isAfter(endDate));
    }
}
