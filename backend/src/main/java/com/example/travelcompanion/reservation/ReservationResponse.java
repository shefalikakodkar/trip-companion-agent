package com.example.travelcompanion.reservation;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        String reservationType,
        String title,
        String provider,
        String confirmationNumber,
        String traveler,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        String location
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(reservation.getId(), reservation.getReservationType(),
                reservation.getTitle(), reservation.getProvider(), reservation.getConfirmationNumber(),
                reservation.getTraveler(), reservation.getStartsAt(), reservation.getEndsAt(),
                reservation.getLocation());
    }
}
