package com.example.travelcompanion.domain.trip;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Rich Trip aggregate model. This class deliberately has no Spring, JPA,
 * Jackson, or database dependencies.
 */
public final class Trip {
    private final UUID id;
    private String name;
    private Destination destination;
    private TripDates dates;
    private final Instant createdAt;

    private Trip(UUID id, String name, Destination destination, TripDates dates, Instant createdAt) {
        this.id = id;
        this.name = requireName(name);
        this.destination = Objects.requireNonNull(destination, "Destination is required.");
        this.dates = Objects.requireNonNull(dates, "Trip dates are required.");
        this.createdAt = createdAt;
    }

    public static Trip plan(String name, Destination destination, LocalDate startDate, LocalDate endDate) {
        return new Trip(null, name, destination, new TripDates(startDate, endDate), null);
    }

    /** Rehydrates a domain aggregate from persisted state. */
    public static Trip reconstitute(UUID id, String name, Destination destination,
                                    LocalDate startDate, LocalDate endDate, Instant createdAt) {
        return new Trip(Objects.requireNonNull(id, "Trip id is required."), name, destination,
                new TripDates(startDate, endDate), Objects.requireNonNull(createdAt, "Created time is required."));
    }

    public void rename(String newName) {
        this.name = requireName(newName);
    }

    public void changeDestination(Destination newDestination) {
        this.destination = Objects.requireNonNull(newDestination, "Destination is required.");
    }

    public void reschedule(LocalDate newStartDate, LocalDate newEndDate) {
        this.dates = new TripDates(newStartDate, newEndDate);
    }

    public boolean isUpcoming(LocalDate today) {
        return dates.isUpcoming(Objects.requireNonNull(today, "Today is required."));
    }

    public boolean isActiveOn(LocalDate date) {
        return dates.includes(Objects.requireNonNull(date, "Date is required."));
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public Destination destination() { return destination; }
    public TripDates dates() { return dates; }
    public Instant createdAt() { return createdAt; }

    private static String requireName(String value) {
        Objects.requireNonNull(value, "Trip name is required.");
        String normalized = value.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Trip name must not be blank.");
        }
        return normalized;
    }
}
