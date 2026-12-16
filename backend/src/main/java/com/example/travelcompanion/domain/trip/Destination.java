package com.example.travelcompanion.domain.trip;

import java.util.Objects;

/** A normalized destination value. It cannot represent a blank destination. */
public record Destination(String value) {
    public Destination {
        Objects.requireNonNull(value, "Destination is required.");
        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Destination must not be blank.");
        }
    }
}
