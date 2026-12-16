package com.example.travelcompanion.infrastructure.persistence.adapter;
import com.example.travelcompanion.domain.briefing.*;
import com.example.travelcompanion.infrastructure.persistence.entity.*;
import com.example.travelcompanion.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Repository;import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Repository
public class BriefingRepositoryAdapter implements BriefingRepositoryPort {
 private final SpringDataBriefingRepository briefings;private final SpringDataTripRepository trips;
 public BriefingRepositoryAdapter(SpringDataBriefingRepository briefings,SpringDataTripRepository trips){this.briefings=briefings;this.trips=trips;}
 @Override @Transactional(readOnly=true) public Optional<Briefing> findLatestByTripId(UUID id){return briefings.findFirstByTripIdOrderByGeneratedAtDesc(id).map(this::toDomain);}
 @Override @Transactional public Briefing save(Briefing b){
  TripEntity trip=trips.findById(b.tripId()).orElseThrow(()->new IllegalArgumentException("Trip does not exist."));
  return toDomain(briefings.save(new BriefingEntity(trip,b.briefingDate(),b.content(),b.status())));
 }
 private Briefing toDomain(BriefingEntity e){return Briefing.reconstitute(e.getId(),e.getTrip().getId(),e.getBriefingDate(),e.getContent(),e.getStatus(),e.getGeneratedAt());}
}
