package com.example.travelcompanion.infrastructure.persistence.entity;
import jakarta.persistence.*;import java.time.Instant;import java.time.LocalDate;import java.util.UUID;
@Entity @Table(name="briefings")
public class BriefingEntity {
 @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="trip_id",nullable=false) private TripEntity trip;
 @Column(nullable=false) private LocalDate briefingDate; @Column(nullable=false,length=12000) private String content;
 @Column(nullable=false) private String status="PLACEHOLDER"; @Column(nullable=false) private Instant generatedAt=Instant.now();
 protected BriefingEntity(){}
 public BriefingEntity(TripEntity trip,LocalDate date,String content,String status){this.trip=trip;this.briefingDate=date;this.content=content;this.status=status;}
 public UUID getId(){return id;} public TripEntity getTrip(){return trip;} public LocalDate getBriefingDate(){return briefingDate;}
 public String getContent(){return content;} public String getStatus(){return status;} public Instant getGeneratedAt(){return generatedAt;}
}
