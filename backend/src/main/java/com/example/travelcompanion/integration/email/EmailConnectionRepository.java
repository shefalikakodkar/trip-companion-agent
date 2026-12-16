package com.example.travelcompanion.integration.email;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface EmailConnectionRepository extends JpaRepository<EmailConnection, UUID> {
    Optional<EmailConnection> findFirstByOrderByConnectedAtDesc();
    Optional<EmailConnection> findByEmailAddress(String emailAddress);
}
