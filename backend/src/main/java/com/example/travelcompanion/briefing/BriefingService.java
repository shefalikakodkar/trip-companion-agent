package com.example.travelcompanion.briefing;
import com.example.travelcompanion.domain.briefing.*;
import com.example.travelcompanion.reservation.ReservationService;import com.example.travelcompanion.trip.TripService;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;import java.util.UUID;
@Service
public class BriefingService {
 private final BriefingRepositoryPort briefings;private final TripService trips;private final ReservationService reservations;
 public BriefingService(BriefingRepositoryPort b,TripService t,ReservationService r){briefings=b;trips=t;reservations=r;}
 @Transactional(readOnly=true) public BriefingResponse latest(UUID id){trips.requireOwnedTrip(id);return briefings.findLatestByTripId(id).map(BriefingResponse::from).orElse(null);}
 @Transactional public BriefingResponse generatePlaceholder(UUID id,LocalDate date){
  var trip=trips.requireOwnedTrip(id);var items=reservations.findForTrip(id);
  StringBuilder content=new StringBuilder("This is a prototype briefing. Live weather, route, and flight data are not connected yet.\n\n");
  content.append("Trip: ").append(trip.name()).append("\nDestination: ").append(trip.destination().value()).append("\nDate: ").append(date).append("\n\nReservations currently on file:\n");
  if(items.isEmpty())content.append("- No reservations have been imported yet.\n");
  items.forEach(r->content.append("- ").append(r.reservationType()).append(": ").append(r.title()).append(" — ").append(r.startsAt()).append("\n"));
  return BriefingResponse.from(briefings.save(Briefing.createPlaceholder(id,date,content.toString())));
 }
}
