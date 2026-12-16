package com.example.travelcompanion.trip;
import com.example.travelcompanion.domain.trip.Trip;
import java.time.Instant;import java.time.LocalDate;import java.util.UUID;
public record TripResponse(UUID id,String name,String primaryDestination,LocalDate startDate,LocalDate endDate,Instant createdAt){
 public static TripResponse from(Trip t){return new TripResponse(t.id(),t.name(),t.destination().value(),t.dates().startDate(),t.dates().endDate(),t.createdAt());}
}
