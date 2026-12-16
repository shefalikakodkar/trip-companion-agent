package com.example.travelcompanion.domain.reservation;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
/** Reservation aggregate: owns its identity, descriptive details and temporal consistency. */
public final class Reservation {
 private final UUID id, tripId;
 private final String reservationType, title, provider, confirmationNumber, traveler, location, sourceEmailId;
 private final OffsetDateTime startsAt, endsAt;
 private final Instant createdAt;
 private Reservation(UUID id, UUID tripId, String type, String title, String provider, String confirmation,
   String traveler, OffsetDateTime startsAt, OffsetDateTime endsAt, String location, String sourceEmailId, Instant createdAt) {
  this.id=id; this.tripId=Objects.requireNonNull(tripId); this.reservationType=required(type,"Reservation type");
  this.title=required(title,"Reservation title"); this.provider=provider; this.confirmationNumber=confirmation;
  this.traveler=traveler; this.startsAt=startsAt; this.endsAt=endsAt; this.location=location;
  this.sourceEmailId=sourceEmailId; this.createdAt=createdAt;
  if(startsAt!=null && endsAt!=null && endsAt.isBefore(startsAt)) throw new IllegalArgumentException("Reservation end must not precede its start.");
 }
 public static Reservation book(UUID tripId,String type,String title,String provider,String confirmation,String traveler,
   OffsetDateTime startsAt,OffsetDateTime endsAt,String location,String sourceEmailId) {
  return new Reservation(null,tripId,type,title,provider,confirmation,traveler,startsAt,endsAt,location,sourceEmailId,null);
 }
 public static Reservation reconstitute(UUID id,UUID tripId,String type,String title,String provider,String confirmation,
   String traveler,OffsetDateTime startsAt,OffsetDateTime endsAt,String location,String sourceEmailId,Instant createdAt) {
  return new Reservation(Objects.requireNonNull(id),tripId,type,title,provider,confirmation,traveler,startsAt,endsAt,location,sourceEmailId,createdAt);
 }
 public boolean isScheduledOn(java.time.LocalDate date) {
  return (startsAt==null || !startsAt.toLocalDate().isAfter(date)) && (endsAt==null || !endsAt.toLocalDate().isBefore(date));
 }
 public UUID id(){return id;} public UUID tripId(){return tripId;} public String reservationType(){return reservationType;}
 public String title(){return title;} public String provider(){return provider;} public String confirmationNumber(){return confirmationNumber;}
 public String traveler(){return traveler;} public OffsetDateTime startsAt(){return startsAt;} public OffsetDateTime endsAt(){return endsAt;}
 public String location(){return location;} public String sourceEmailId(){return sourceEmailId;} public Instant createdAt(){return createdAt;}
 private static String required(String v,String label){Objects.requireNonNull(v,label+" is required.");String s=v.trim();if(s.isEmpty())throw new IllegalArgumentException(label+" must not be blank.");return s;}
}
