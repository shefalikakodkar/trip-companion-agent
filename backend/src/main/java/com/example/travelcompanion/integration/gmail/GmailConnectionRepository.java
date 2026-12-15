package com.example.travelcompanion.integration.gmail;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface GmailConnectionRepository extends JpaRepository<GmailConnection, UUID> {
    Optional<GmailConnection> findFirstByOrderByConnectedAtDesc();
    Optional<GmailConnection> findByEmailAddress(String emailAddress);
}
