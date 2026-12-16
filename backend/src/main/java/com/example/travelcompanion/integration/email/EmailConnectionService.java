package com.example.travelcompanion.integration.email;

import com.example.travelcompanion.trip.TripService;
import com.example.travelcompanion.user.AppUser;
import com.example.travelcompanion.user.CurrentUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EmailConnectionService {
    private final EmailConnectionRepository connections;
    private final EmailProviderRegistry providers;
    private final EmailTokenCipher tokenCipher;
    private final TripService trips;
    private final CurrentUserService currentUser;

    public EmailConnectionService(EmailConnectionRepository connections, EmailProviderRegistry providers,
                                  EmailTokenCipher tokenCipher, TripService trips, CurrentUserService currentUser) {
        this.connections = connections; this.providers = providers; this.tokenCipher = tokenCipher;
        this.trips = trips; this.currentUser = currentUser;
    }

    public URI authorizationUri(String providerId, HttpSession session) {
        return providers.get(providerId).createAuthorizationUri(session);
    }

    @Transactional
    public void completeAuthorization(String providerId, String code, String state, HttpSession session) {
        EmailProvider provider = providers.get(providerId);
        ProviderAuthorizationResult result = provider.exchangeAuthorizationCode(code, state, session);
        AppUser user = currentUser.requireCurrentUser();
        String encryptedToken = tokenCipher.encrypt(result.refreshToken());
        EmailConnection connection = connections.findByUserIdAndProviderIdAndEmailAddress(
                        user.getId(), provider.providerId(), result.emailAddress())
                .orElseGet(() -> new EmailConnection(user, provider.providerId(), result.emailAddress(), encryptedToken));
        connection.updateCredentials(provider.providerId(), encryptedToken);
        connections.save(connection);
    }

    public Map<String, Object> status() {
        List<Map<String, Object>> accounts = connections.findAllByUserIdOrderByConnectedAtDesc(
                        currentUser.requireCurrentUser().getId()).stream()
                .map(c -> Map.<String, Object>of("id", c.getId(), "provider", c.getProviderId(),
                        "emailAddress", c.getEmailAddress(), "connectedAt", c.getConnectedAt()))
                .toList();
        return Map.of("connected", !accounts.isEmpty(), "accounts", accounts);
    }

    public List<EmailMessage> findTravelMessages(UUID tripId) {
        var trip = trips.requireOwnedTrip(tripId);
        return findMessagesForUser(currentUser.requireCurrentUser().getId(), trip.destination().value());
    }

    @Transactional(readOnly = true)
    public List<EmailMessage> findMessagesForUser(UUID userId, String destination) {
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("A destination is required to search travel emails.");
        }
        List<EmailConnection> userConnections = connections.findAllByUserIdOrderByConnectedAtDesc(userId);
        if (userConnections.isEmpty()) {
            throw new IllegalStateException("Connect an email account before searching messages.");
        }
        List<EmailMessage> messages = new ArrayList<>();
        for (EmailConnection connection : userConnections) {
            String token = tokenCipher.decrypt(connection.getEncryptedRefreshToken());
            messages.addAll(providers.get(connection.getProviderId())
                    .searchMessages(token, new EmailSearchCriteria(destination.trim(), 50)));
        }
        return messages;
    }
}