package com.example.travelcompanion.infrastructure.persistence.entity;
import jakarta.persistence.*;
import java.time.Instant;import java.time.OffsetDateTime;import java.util.UUID;
@Entity @Table(name="reservations",indexes=@Index(name="idx_reservation_trip",columnList="trip_id"))
public class ReservationEntity {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="trip_id",nullable=false) private TripEntity trip;
 @Column(nullable=false) private String reservationType; @Column(nullable=false) private String title;
 private String provider; private String confirmationNumber; private String traveler; private OffsetDateTime startsAt;
 private OffsetDateTime endsAt; private String location; private String sourceEmailId;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected ReservationEntity(){}
 public ReservationEntity(TripEntity trip,String type,String title,String provider,String confirmation,String traveler,
   OffsetDateTime startsAt,OffsetDateTime endsAt,String location,String sourceEmailId){
  this.trip=trip;this.reservationType=type;this.title=title;this.provider=provider;this.confirmationNumber=confirmation;
  this.traveler=traveler;this.startsAt=startsAt;this.endsAt=endsAt;this.location=location;this.sourceEmailId=sourceEmailId;
 }
 public UUID getId(){return id;} public TripEntity getTrip(){return trip;} public String getReservationType(){return reservationType;}
 public String getTitle(){return title;} public String getProvider(){return provider;} public String getConfirmationNumber(){return confirmationNumber;}
 public String getTraveler(){return traveler;} public OffsetDateTime getStartsAt(){return startsAt;} public OffsetDateTime getEndsAt(){return endsAt;}
 public String getLocation(){return location;} public String getSourceEmailId(){return sourceEmailId;} public Instant getCreatedAt(){return createdAt;}
}
