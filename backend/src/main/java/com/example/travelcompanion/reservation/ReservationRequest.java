package com.example.travelcompanion.reservation;

import jakarta.validation.constraints.NotBlank;
import java.time.OffsetDateTime;

public record ReservationRequest(
    @NotBlank String reservationType,
    @NotBlank String title,
    String provider,
    String confirmationNumber,
    String traveler,
    OffsetDateTime startsAt,
    OffsetDateTime endsAt,
    String location,
    String sourceEmailId
) {}
