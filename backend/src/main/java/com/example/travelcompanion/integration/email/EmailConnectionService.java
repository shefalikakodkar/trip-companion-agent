package com.example.travelcompanion.integration.email;

import com.example.travelcompanion.trip.TripService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EmailConnectionService {
    private final EmailConnectionRepository connections;
    private final EmailProviderRegistry providers;
    private final GmailTokenCipher tokenCipher;
    private final TripService trips;

    public EmailConnectionService(EmailConnectionRepository connections,
                                  EmailProviderRegistry providers,
                                  GmailTokenCipher tokenCipher,
                                  TripService trips) {
        this.connections = connections;
        this.providers = providers;
        this.tokenCipher = tokenCipher;
        this.trips = trips;
    }

    public URI authorizationUri(EmailProviderType providerType, HttpSession session) {
        return providers.get(providerType).createAuthorizationUri(session);
    }

    @Transactional
    public void completeAuthorization(EmailProviderType providerType, String code,
                                      String state, HttpSession session) {
        ProviderAuthorizationResult result = providers.get(providerType)
                .exchangeAuthorizationCode(code, state, session);
        String encryptedToken = tokenCipher.encrypt(result.refreshToken());
        EmailConnection connection = connections.findByEmailAddress(result.emailAddress())
                .orElseGet(() -> new EmailConnection(providerType, result.emailAddress(), encryptedToken));
        connection.updateCredentials(providerType, encryptedToken);
        connections.save(connection);
    }

    public Map<String, Object> status() {
        return connections.findFirstByOrderByConnectedAtDesc()
                .<Map<String, Object>>map(connection -> Map.of(
                        "connected", true,
                        "provider", connection.getProviderType().name(),
                        "emailAddress", connection.getEmailAddress(),
                        "connectedAt", connection.getConnectedAt()))
                .orElseGet(() -> Map.of("connected", false));
    }

    public List<EmailMessage> findTravelMessages(UUID tripId) {
        var trip = trips.findById(tripId);
        EmailConnection connection = connections.findFirstByOrderByConnectedAtDesc()
                .orElseThrow(() -> new IllegalStateException("Connect an email account before searching messages."));
        String refreshToken = tokenCipher.decrypt(connection.getEncryptedRefreshToken());
        EmailSearchCriteria criteria = new EmailSearchCriteria(trip.getPrimaryDestination(), 50);
        return providers.get(connection.getProviderType()).searchMessages(refreshToken, criteria);
    }
}
