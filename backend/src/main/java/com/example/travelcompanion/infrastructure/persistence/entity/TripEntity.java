package com.example.travelcompanion.infrastructure.persistence.entity;
import com.example.travelcompanion.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
@Entity @Table(name="trips")
public class TripEntity {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @Column(nullable=false) private String name;
 @Column(nullable=false) private String primaryDestination;
 private LocalDate startDate; private LocalDate endDate;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="owner_id") private AppUser owner;
 protected TripEntity(){}
 public TripEntity(String name,String destination,LocalDate start,LocalDate end,AppUser owner){this.name=name;this.primaryDestination=destination;this.startDate=start;this.endDate=end;this.owner=owner;}
 public UUID getId(){return id;} public String getName(){return name;} public String getPrimaryDestination(){return primaryDestination;}
 public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public Instant getCreatedAt(){return createdAt;}
 public AppUser getOwner(){return owner;} public void assignOwner(AppUser user){if(owner!=null)throw new IllegalStateException("Trip already belongs to a user.");owner=user;}
}
