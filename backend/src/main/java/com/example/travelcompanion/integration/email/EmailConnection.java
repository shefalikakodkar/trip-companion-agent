package com.example.travelcompanion.integration.email;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Provider-neutral mailbox connection.
 *
 * The legacy table name is intentionally retained so existing local Gmail
 * connections are not stranded during this refactor. A dedicated DB migration
 * can rename it once the project adopts a versioned migration tool.
 */
@Entity
@Table(name = "gmail_connections")
public class EmailConnection {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String emailAddress;

    @Column(nullable = false, length = 4096)
    private String encryptedRefreshToken;

    // Nullable for rows created by the original Gmail-only schema; those rows are Google connections.
    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type")
    private EmailProviderType providerType;

    @Column(nullable = false)
    private Instant connectedAt = Instant.now();

    protected EmailConnection() {}

    public EmailConnection(EmailProviderType providerType, String emailAddress, String encryptedRefreshToken) {
        this.providerType = providerType;
        this.emailAddress = emailAddress;
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.connectedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getEmailAddress() { return emailAddress; }
    public String getEncryptedRefreshToken() { return encryptedRefreshToken; }
    public EmailProviderType getProviderType() {
        return providerType == null ? EmailProviderType.GOOGLE : providerType;
    }
    public Instant getConnectedAt() { return connectedAt; }

    public void updateCredentials(EmailProviderType providerType, String encryptedRefreshToken) {
        this.providerType = providerType;
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.connectedAt = Instant.now();
    }
}
