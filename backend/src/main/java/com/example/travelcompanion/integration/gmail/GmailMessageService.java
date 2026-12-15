package com.example.travelcompanion.integration.gmail;

import com.example.travelcompanion.trip.Trip;
import com.example.travelcompanion.trip.TripService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class GmailMessageService {
    private static final String SEARCH_QUERY =
            "{\"flight confirmation\" \"e-ticket\" \"hotel reservation\" \"booking confirmation\" itinerary \"reservation confirmation\"}";
    private final GmailOAuthService oauth;
    private final TripService trips;
    private final RestClient restClient;

    public GmailMessageService(GmailOAuthService oauth, TripService trips, RestClient.Builder builder) {
        this.oauth = oauth;
        this.trips = trips;
        this.restClient = builder.build();
    }

    public List<GmailMessageSummary> findTravelMessages(java.util.UUID tripId) {
        Trip trip = trips.findById(tripId);
        String accessToken = oauth.getAccessToken();
        String query = SEARCH_QUERY + " \"" + trip.getPrimaryDestination().replace("\"", "") + "\"";
        var listUri = UriComponentsBuilder.fromUriString("https://gmail.googleapis.com/gmail/v1/users/me/messages")
                .queryParam("q", query)
                .queryParam("maxResults", 50)
                .build().encode().toUri();

        JsonNode list = restClient.get().uri(listUri)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().body(JsonNode.class);
        List<GmailMessageSummary> results = new ArrayList<>();
        if (list == null || !list.has("messages")) return results;

        for (JsonNode item : list.path("messages")) {
            String id = item.path("id").asText();
            if (id.isBlank()) continue;
            JsonNode message = restClient.get()
                    .uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/{id}?format=metadata&metadataHeaders=Subject&metadataHeaders=From",
                            id)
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
            results.add(new GmailMessageSummary(id, subject, sender,
                    timestamp > 0 ? Instant.ofEpochMilli(timestamp) : null,
                    message.path("snippet").asText("")));
        }
        return results;
    }
}
