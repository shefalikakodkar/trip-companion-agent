package com.example.travelcompanion.reservation;
import com.example.travelcompanion.domain.reservation.Reservation;
import java.time.OffsetDateTime;import java.util.UUID;
public record ReservationResponse(UUID id,String reservationType,String title,String provider,String confirmationNumber,String traveler,OffsetDateTime startsAt,OffsetDateTime endsAt,String location){
 public static ReservationResponse from(Reservation r){return new ReservationResponse(r.id(),r.reservationType(),r.title(),r.provider(),r.confirmationNumber(),r.traveler(),r.startsAt(),r.endsAt(),r.location());}
}
