package com.example.travelcompanion.infrastructure.persistence.repository;
import com.example.travelcompanion.infrastructure.persistence.entity.BriefingEntity;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface SpringDataBriefingRepository extends JpaRepository<BriefingEntity,UUID>{
 Optional<BriefingEntity> findFirstByTripIdOrderByGeneratedAtDesc(UUID tripId);
}
