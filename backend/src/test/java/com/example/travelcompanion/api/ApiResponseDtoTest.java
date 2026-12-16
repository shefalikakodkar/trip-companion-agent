package com.example.travelcompanion.api;
import com.example.travelcompanion.domain.briefing.Briefing;
import com.example.travelcompanion.domain.reservation.Reservation;
import com.example.travelcompanion.domain.trip.Destination;
import com.example.travelcompanion.domain.trip.Trip;
import com.example.travelcompanion.briefing.BriefingResponse;
import com.example.travelcompanion.reservation.ReservationResponse;
import com.example.travelcompanion.trip.TripResponse;
import org.junit.jupiter.api.Test;
import java.time.*;import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ApiResponseDtoTest {
 @Test void tripResponseContainsOnlyPublicTripFields(){
  UUID id=UUID.randomUUID();Instant created=Instant.parse("2026-12-16T18:00:00Z");
  Trip trip=Trip.reconstitute(id,"San Francisco",new Destination("San Francisco"),LocalDate.of(2027,5,10),LocalDate.of(2027,5,15),created);
  TripResponse response=TripResponse.from(trip);
  assertEquals(id,response.id());assertEquals("San Francisco",response.name());assertEquals("San Francisco",response.primaryDestination());
  assertEquals(LocalDate.of(2027,5,10),response.startDate());assertEquals(LocalDate.of(2027,5,15),response.endDate());assertEquals(created,response.createdAt());
  assertRecordComponents(TripResponse.class,"id","name","primaryDestination","startDate","endDate","createdAt");
 }
 @Test void reservationResponseContainsOnlyPublicReservationFields(){
  UUID id=UUID.randomUUID(),tripId=UUID.randomUUID();OffsetDateTime starts=OffsetDateTime.parse("2027-05-10T10:00:00-07:00");
  Reservation reservation=Reservation.reconstitute(id,tripId,"FLIGHT","SFO flight","United","ABC123","Traveler",starts,null,"SFO",null,Instant.parse("2026-12-16T18:00:00Z"));
  ReservationResponse response=ReservationResponse.from(reservation);
  assertEquals(id,response.id());assertEquals("FLIGHT",response.reservationType());assertEquals("SFO flight",response.title());assertEquals(starts,response.startsAt());
  assertRecordComponents(ReservationResponse.class,"id","reservationType","title","provider","confirmationNumber","traveler","startsAt","endsAt","location");
 }
 @Test void briefingResponseContainsOnlyPublicBriefingFields(){
  UUID id=UUID.randomUUID(),tripId=UUID.randomUUID();Instant generated=Instant.parse("2026-12-16T18:00:00Z");
  Briefing briefing=Briefing.reconstitute(id,tripId,LocalDate.of(2027,5,10),"Your trip briefing","PLACEHOLDER",generated);
  BriefingResponse response=BriefingResponse.from(briefing);
  assertEquals(id,response.id());assertEquals("Your trip briefing",response.content());assertEquals(generated,response.generatedAt());
  assertRecordComponents(BriefingResponse.class,"id","briefingDate","content","status","generatedAt");
 }
 private void assertRecordComponents(Class<?> type,String...expected){
  List<String> actual=Arrays.stream(type.getRecordComponents()).map(c->c.getName()).toList();assertEquals(List.of(expected),actual);
 }
}
