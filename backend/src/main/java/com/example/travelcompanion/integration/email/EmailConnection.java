package com.example.travelcompanion.integration.email;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gmail_connections") // Retained temporarily to preserve existing local Gmail credentials.
public class EmailConnection {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true)
    private String emailAddress;
    @Column(nullable = false, length = 4096)
    private String encryptedRefreshToken;
    @Column(name = "provider_type")
    private String providerId;
    @Column(nullable = false)
    private Instant connectedAt = Instant.now();

    protected EmailConnection() {}
    public EmailConnection(String providerId, String emailAddress, String encryptedRefreshToken) {
        this.providerId = normalize(providerId);
        this.emailAddress = emailAddress;
        this.encryptedRefreshToken = encryptedRefreshToken;
    }
    public UUID getId() { return id; }
    public String getEmailAddress() { return emailAddress; }
    public String getEncryptedRefreshToken() { return encryptedRefreshToken; }
    public String getProviderId() { return providerId == null ? "google" : providerId; }
    public Instant getConnectedAt() { return connectedAt; }
    public void updateCredentials(String providerId, String encryptedRefreshToken) {
        this.providerId = normalize(providerId);
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.connectedAt = Instant.now();
    }
    private static String normalize(String value) { return value.trim().toLowerCase(java.util.Locale.ROOT); }
}
