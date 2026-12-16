package com.example.travelcompanion.integration.email;

import com.example.travelcompanion.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gmail_connections",
       uniqueConstraints = @UniqueConstraint(name = "uk_email_connection_user_provider_email",
               columnNames = {"user_id", "provider_type", "email_address"}))
public class EmailConnection {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;
    @Column(name = "email_address", nullable = false)
    private String emailAddress;
    @Column(nullable = false, length = 4096)
    private String encryptedRefreshToken;
    @Column(name = "provider_type")
    private String providerId;
    @Column(nullable = false)
    private Instant connectedAt = Instant.now();

    protected EmailConnection() {}
    public EmailConnection(AppUser user, String providerId, String emailAddress, String encryptedRefreshToken) {
        this.user = user;
        this.providerId = normalize(providerId);
        this.emailAddress = emailAddress;
        this.encryptedRefreshToken = encryptedRefreshToken;
    }
    public UUID getId() { return id; }
    public AppUser getUser() { return user; }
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