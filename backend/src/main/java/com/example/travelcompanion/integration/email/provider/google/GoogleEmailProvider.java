package com.example.travelcompanion.integration.email.provider.google;

import com.example.travelcompanion.integration.email.*;
import jakarta.servlet.http.HttpSession;
import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Google/Gmail adapter. All Google API and OAuth details stay inside this class. */
@Component
public class GoogleEmailProvider implements EmailProvider {
    private static final String STATE_SESSION_KEY = "email_oauth_state_GOOGLE";
    private static final String GMAIL_SCOPE = "https://www.googleapis.com/auth/gmail.readonly";
    private static final String TRAVEL_TERMS =
            "{\"flight confirmation\" \"e-ticket\" \"hotel reservation\" \"booking confirmation\" itinerary \"reservation confirmation\"}";

    private final RestClient http = RestClient.builder().build();
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final SecureRandom secureRandom = new SecureRandom();

    public GoogleEmailProvider(
            @Value("${app.gmail.client-id:}") String clientId,
            @Value("${app.gmail.client-secret:}") String clientSecret,
            @Value("${app.gmail.redirect-uri:http://localhost:8080/api/integrations/gmail/callback}") String redirectUri) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
    }

    @Override
    public EmailProviderType getType() { return EmailProviderType.GOOGLE; }

    @Override
    public URI createAuthorizationUri(HttpSession session) {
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

    @Override
    public ProviderAuthorizationResult exchangeAuthorizationCode(
            String code, String state, HttpSession session) {
        Object expected = session.getAttribute(STATE_SESSION_KEY);
        session.removeAttribute(STATE_SESSION_KEY);
        if (!(expected instanceof String expectedState) || !expectedState.equals(state)) {
            throw new IllegalArgumentException("Email authorization state did not match. Please try connecting again.");
        }
        requireConfigured();

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");
        JsonNode token = http.post().uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                .retrieve().body(JsonNode.class);
        if (token == null || !token.hasNonNull("access_token")) {
            throw new IllegalStateException("Google did not return an access token.");
        }
        String refreshToken = token.path("refresh_token").asText("");
        if (refreshToken.isBlank()) {
            throw new IllegalStateException("Google did not return a refresh token. Revoke the app's previous access in your Google Account and connect again.");
        }
        String email = fetchEmailAddress(token.path("access_token").asText());
        return new ProviderAuthorizationResult(email, refreshToken);
    }

    @Override
    public List<EmailMessage> searchMessages(String refreshToken, EmailSearchCriteria criteria) {
        String accessToken = refreshAccessToken(refreshToken);
        String destination = criteria.destination() == null ? "" : criteria.destination().replace("\"", "").trim();
        String query = TRAVEL_TERMS + (destination.isBlank() ? "" : " \"" + destination + "\"");
        URI listUri = UriComponentsBuilder.fromUriString("https://gmail.googleapis.com/gmail/v1/users/me/messages")
                .queryParam("q", query)
                .queryParam("maxResults", criteria.maxResults())
                .build().encode().toUri();
        JsonNode list = http.get().uri(listUri)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().body(JsonNode.class);
        List<EmailMessage> results = new ArrayList<>();
        if (list == null || !list.has("messages")) return results;

        for (JsonNode item : list.path("messages")) {
            String id = item.path("id").asText();
            if (id.isBlank()) continue;
            JsonNode message = http.get()
                    .uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/{id}?format=metadata&metadataHeaders=Subject&metadataHeaders=From", id)
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve().body(JsonNode.class);
            if (message == null) continue;
            String subject = "";
            String sender = "";
            for (JsonNode header : message.path("payload").path("headers")) {
                String name = header.path("name").asText();
                if ("subject".equalsIgnoreCase(name)) subject = header.path("value").asText();
                if ("from".equalsIgnoreCase(name)) sender = header.path("value").asText();
            }
            long timestamp = message.path("internalDate").asLong(0);
            results.add(new EmailMessage(id, subject, sender,
                    timestamp > 0 ? Instant.ofEpochMilli(timestamp) : null,
                    message.path("snippet").asText("")));
        }
        return results;
    }

    private String refreshAccessToken(String refreshToken) {
        requireConfigured();
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("refresh_token", refreshToken);
        form.add("grant_type", "refresh_token");
        JsonNode token = http.post().uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                .retrieve().body(JsonNode.class);
        if (token == null || !token.hasNonNull("access_token")) {
            throw new IllegalStateException("Google could not refresh the email access token. Please reconnect the account.");
        }
        return token.path("access_token").asText();
    }

    private String fetchEmailAddress(String accessToken) {
        JsonNode profile = http.get().uri("https://gmail.googleapis.com/gmail/v1/users/me/profile")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().body(JsonNode.class);
        String email = profile == null ? "" : profile.path("emailAddress").asText("");
        if (email.isBlank()) throw new IllegalStateException("Could not determine the connected email address.");
        return email;
    }

    private void requireConfigured() {
        if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
            throw new IllegalStateException("Google email OAuth is not configured. Set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET.");
        }
    }
}
