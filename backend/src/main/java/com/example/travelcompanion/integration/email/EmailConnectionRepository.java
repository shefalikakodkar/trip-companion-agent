package com.example.travelcompanion.integration.email;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailConnectionRepository extends JpaRepository<EmailConnection, UUID> {
    List<EmailConnection> findAllByUserIdOrderByConnectedAtDesc(UUID userId);
    Optional<EmailConnection> findByUserIdAndProviderIdAndEmailAddress(UUID userId, String providerId, String emailAddress);
}