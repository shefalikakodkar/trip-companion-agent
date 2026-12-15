package com.example.travelcompanion.integration.gmail;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "gmail_connections")
public class GmailConnection {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String emailAddress;

    @Column(nullable = false, length = 4096)
    private String encryptedRefreshToken;

    @Column(nullable = false)
    private Instant connectedAt = Instant.now();

    protected GmailConnection() {}

    public GmailConnection(String emailAddress, String encryptedRefreshToken) {
        this.emailAddress = emailAddress;
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.connectedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getEmailAddress() { return emailAddress; }
    public String getEncryptedRefreshToken() { return encryptedRefreshToken; }
    public Instant getConnectedAt() { return connectedAt; }

    public void updateRefreshToken(String encryptedRefreshToken) {
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.connectedAt = Instant.now();
    }
}
