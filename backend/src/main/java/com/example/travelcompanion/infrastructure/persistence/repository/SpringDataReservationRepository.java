package com.example.travelcompanion.infrastructure.persistence.repository;
import com.example.travelcompanion.infrastructure.persistence.entity.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface SpringDataReservationRepository extends JpaRepository<ReservationEntity,UUID>{
 List<ReservationEntity> findByTripIdOrderByStartsAtAsc(UUID tripId);
}
