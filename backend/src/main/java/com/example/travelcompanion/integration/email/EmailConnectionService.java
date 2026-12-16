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
    private final EmailTokenCipher tokenCipher;
    private final TripService trips;

    public EmailConnectionService(EmailConnectionRepository connections, EmailProviderRegistry providers,
                                  EmailTokenCipher tokenCipher, TripService trips) {
        this.connections = connections;
        this.providers = providers;
        this.tokenCipher = tokenCipher;
        this.trips = trips;
    }

    public URI authorizationUri(String providerId, HttpSession session) {
        return providers.get(providerId).createAuthorizationUri(session);
    }

    @Transactional
    public void completeAuthorization(String providerId, String code, String state, HttpSession session) {
        EmailProvider provider = providers.get(providerId);
        ProviderAuthorizationResult result = provider.exchangeAuthorizationCode(code, state, session);
        String encryptedToken = tokenCipher.encrypt(result.refreshToken());
        EmailConnection connection = connections.findByEmailAddress(result.emailAddress())
                .orElseGet(() -> new EmailConnection(provider.providerId(), result.emailAddress(), encryptedToken));
        connection.updateCredentials(provider.providerId(), encryptedToken);
        connections.save(connection);
    }

    public Map<String, Object> status() {
        return connections.findFirstByOrderByConnectedAtDesc()
                .<Map<String, Object>>map(c -> Map.of("connected", true, "provider", c.getProviderId(),
                        "emailAddress", c.getEmailAddress(), "connectedAt", c.getConnectedAt()))
                .orElseGet(() -> Map.of("connected", false));
    }

    public List<EmailMessage> findTravelMessages(UUID tripId) {
        var trip = trips.findById(tripId);
        EmailConnection connection = connections.findFirstByOrderByConnectedAtDesc()
                .orElseThrow(() -> new IllegalStateException("Connect an email account before searching messages."));
        String token = tokenCipher.decrypt(connection.getEncryptedRefreshToken());
        return providers.get(connection.getProviderId())
                .searchMessages(token, new EmailSearchCriteria(trip.getPrimaryDestination(), 50));
    }
}
