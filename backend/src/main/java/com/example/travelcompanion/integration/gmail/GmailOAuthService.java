package com.example.travelcompanion.integration.gmail;

import com.example.travelcompanion.trip.TripNotFoundException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class GmailOAuthService {
    public static final String GMAIL_SCOPE = "https://www.googleapis.com/auth/gmail.readonly";
    private static final String STATE_SESSION_KEY = "gmail_oauth_state";
    private final GmailConnectionRepository connections;
    private final GmailTokenCipher cipher;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final String frontendUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public GmailOAuthService(GmailConnectionRepository connections, GmailTokenCipher cipher,
                             RestClient.Builder restClientBuilder, ObjectMapper objectMapper,
                             @Value("${app.gmail.client-id:}") String clientId,
                             @Value("${app.gmail.client-secret:}") String clientSecret,
                             @Value("${app.gmail.redirect-uri:http://localhost:8080/api/integrations/gmail/callback}") String redirectUri,
                             @Value("${app.gmail.frontend-url:http://localhost:5173/}") String frontendUrl) {
        this.connections = connections;
        this.cipher = cipher;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.frontendUrl = frontendUrl;
    }

    public boolean isConfigured() {
        return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
    }

    public Map<String, Object> status() {
        return connections.findFirstByOrderByConnectedAtDesc()
                .<Map<String, Object>>map(connection -> Map.of(
                        "connected", true,
                        "emailAddress", connection.getEmailAddress(),
                        "connectedAt", connection.getConnectedAt()))
                .orElseGet(() -> Map.of("connected", false));
    }

    public URI authorizationUri(HttpSession session) {
        requireConfigured();
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(STATE_SESSION_KEY, state);
        return UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", GMAIL_SCOPE)
                .queryParam("access_type", "offline")
                .queryParam("prompt", "consent")
                .queryParam("include_granted_scopes", "true")
                .queryParam("state", state)
                .build().encode().toUri();
    }

    @Transactional
    public void completeAuthorization(String code, String state, HttpSession session) {
        Object expectedState = session.getAttribute(STATE_SESSION_KEY);
        session.removeAttribute(STATE_SESSION_KEY);
        if (!(expectedState instanceof String expected) || !expected.equals(state)) {
            throw new IllegalArgumentException("Gmail authorization state did not match. Please try connecting again.");
        }
        requireConfigured();

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");

        JsonNode token = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class);

        if (token == null || !token.hasNonNull("access_token")) {
            throw new IllegalStateException("Google did not return an access token.");
        }
        String refreshToken = token.path("refresh_token").asText("");
        if (refreshToken.isBlank()) {
            throw new IllegalStateException("Google did not return a refresh token. Revoke the app's previous access in your Google Account and connect again.");
        }
        String email = fetchEmailAddress(token.path("access_token").asText());
        String encrypted = cipher.encrypt(refreshToken);
        GmailConnection connection = connections.findByEmailAddress(email)
                .orElseGet(() -> new GmailConnection(email, encrypted));
        connection.updateRefreshToken(encrypted);
        connections.save(connection);
    }

    public String getAccessToken() {
        GmailConnection connection = connections.findFirstByOrderByConnectedAtDesc()
                .orElseThrow(() -> new IllegalStateException("Connect a Gmail account before syncing messages."));
        String refreshToken = cipher.decrypt(connection.getEncryptedRefreshToken());
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("refresh_token", refreshToken);
        form.add("grant_type", "refresh_token");
        JsonNode token = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class);
        if (token == null || !token.hasNonNull("access_token")) {
            throw new IllegalStateException("Google could not refresh the Gmail access token. Please reconnect Gmail.");
        }
        return token.path("access_token").asText();
    }

    public String connectedEmail() {
        return connections.findFirstByOrderByConnectedAtDesc()
                .map(GmailConnection::getEmailAddress)
                .orElseThrow(() -> new IllegalStateException("Connect Gmail first."));
    }

    public String frontendUrl() { return frontendUrl; }

    private String fetchEmailAddress(String accessToken) {
        JsonNode profile = restClient.get()
                .uri("https://gmail.googleapis.com/gmail/v1/users/me/profile")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(JsonNode.class);
        String email = profile == null ? "" : profile.path("emailAddress").asText("");
        if (email.isBlank()) throw new IllegalStateException("Could not determine the connected Gmail address.");
        return email;
    }

    private void requireConfigured() {
        if (!isConfigured()) {
            throw new IllegalStateException("Gmail OAuth is not configured. Set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET in the backend environment.");
        }
    }
}
