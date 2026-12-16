package com.example.travelcompanion.domain.briefing;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
/** Generated briefing snapshot. Content and status transitions are controlled by the aggregate. */
public final class Briefing {
 private final UUID id, tripId; private final LocalDate briefingDate; private final Instant generatedAt;
 private String content, status;
 private Briefing(UUID id,UUID tripId,LocalDate date,String content,String status,Instant generatedAt){
  this.id=id;this.tripId=Objects.requireNonNull(tripId);this.briefingDate=Objects.requireNonNull(date);
  this.content=required(content);this.status=required(status);this.generatedAt=generatedAt;
 }
 public static Briefing createPlaceholder(UUID tripId,LocalDate date,String content){
  return new Briefing(null,tripId,date,content,"PLACEHOLDER",null);
 }
 public static Briefing reconstitute(UUID id,UUID tripId,LocalDate date,String content,String status,Instant generatedAt){
  return new Briefing(Objects.requireNonNull(id),tripId,date,content,status,Objects.requireNonNull(generatedAt));
 }
 public void replaceContent(String newContent){this.content=required(newContent);}
 public void markReady(){if(content.isBlank())throw new IllegalStateException("A briefing must contain content before it can be marked ready.");this.status="READY";}
 public UUID id(){return id;} public UUID tripId(){return tripId;} public LocalDate briefingDate(){return briefingDate;}
 public String content(){return content;} public String status(){return status;} public Instant generatedAt(){return generatedAt;}
 private static String required(String v){Objects.requireNonNull(v,"Value is required.");String s=v.trim();if(s.isEmpty())throw new IllegalArgumentException("Value must not be blank.");return s;}
}
