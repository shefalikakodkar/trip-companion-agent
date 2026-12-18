package com.example.travelcompanion.infrastructure.integration.maps;

import com.example.travelcompanion.service.integration.DirectionsCapability;
import com.example.travelcompanion.service.integration.PlacesCapability;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
public class OpenStreetMapTravelAdapter implements DirectionsCapability, PlacesCapability {
    private static final String USER_AGENT = "TravelCompanion/0.1 (personal travel assistant)";
    private static final Map<String, String[]> CATEGORIES = Map.of(
            "restaurants", new String[]{"amenity", "restaurant"},
            "cafes", new String[]{"amenity", "cafe"},
            "museums", new String[]{"tourism", "museum"},
            "parks", new String[]{"leisure", "park"},
            "attractions", new String[]{"tourism", "attraction"},
            "hotels", new String[]{"tourism", "hotel"}
    );

    private final RestClient client;

    public OpenStreetMapTravelAdapter(RestClient.Builder builder) {
        this.client = builder.build();
    }

    @Override
    public String directions(String origin, String destination, String mode) {
        if (!"driving".equalsIgnoreCase(mode)) {
            return "The configured open routing provider currently supports driving directions only; "
                    + "walking, cycling, and transit directions are not available yet.";
        }
        JsonNode from = geocode(origin);
        JsonNode to = geocode(destination);
        if (from == null || to == null) return "A route could not be found because an address could not be located.";
        JsonNode route = client.get()
                .uri(uri -> uri.scheme("https").host("router.project-osrm.org")
                        .path("/route/v1/driving/{coordinates}")
                        .queryParam("overview", "false").queryParam("steps", "false")
                        .build(from.path("lon").asText() + "," + from.path("lat").asText()
                                + ";" + to.path("lon").asText() + "," + to.path("lat").asText()))
                .retrieve().body(JsonNode.class);
        JsonNode routes = route == null ? null : route.path("routes");
        if (routes == null || !routes.isArray() || routes.isEmpty()) {
            return "No driving route is currently available between " + origin + " and " + destination + ".";
        }
        JsonNode first = routes.get(0);
        double miles = first.path("distance").asDouble() / 1609.344;
        long minutes = Math.round(first.path("duration").asDouble() / 60);
        return "Driving route from " + origin + " to " + destination + ": about "
                + String.format("%.1f miles", miles) + " and " + minutes
                + " minutes. Estimate from OpenStreetMap/OSRM; check live traffic before departure.";
    }

    @Override
    public String searchNearby(String location, String category) {
        String normalized = category == null ? "" : category.trim().toLowerCase();
        String[] tag = CATEGORIES.get(normalized);
        if (tag == null) {
            return "Supported nearby categories are restaurants, cafes, museums, parks, attractions, and hotels.";
        }
        JsonNode point = geocode(location);
        if (point == null) return "A map location could not be found for " + location + ".";
        String lat = point.path("lat").asText();
        String lon = point.path("lon").asText();
        String query = "[out:json][timeout:15];(node(around:2500," + lat + "," + lon + ")["
                + tag[0] + "=" + tag[1] + "];way(around:2500," + lat + "," + lon + ")["
                + tag[0] + "=" + tag[1] + "];);out center tags;";
        JsonNode result = client.post().uri("https://overpass-api.de/api/interpreter")
                .header("User-Agent", USER_AGENT).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("data=" + URLEncoder.encode(query, StandardCharsets.UTF_8))
                .retrieve().body(JsonNode.class);
        JsonNode elements = result == null ? null : result.path("elements");
        if (elements == null || !elements.isArray() || elements.isEmpty()) {
            return "No nearby " + normalized + " were found around " + location + ".";
        }
        StringBuilder answer = new StringBuilder("Nearby ").append(normalized)
                .append(" around ").append(location).append(" (OpenStreetMap):");
        int count = 0;
        for (JsonNode element : elements) {
            String name = element.path("tags").path("name").asText("");
            if (name.isBlank()) continue;
            answer.append("\n- ").append(name);
            String address = element.path("tags").path("addr:street").asText("");
            if (!address.isBlank()) answer.append(" — ").append(address);
            if (++count == 8) break;
        }
        return count == 0 ? "No named nearby " + normalized + " were found around " + location + "." : answer.toString();
    }

    private JsonNode geocode(String location) {
        JsonNode results = client.get()
                .uri(uri -> uri.scheme("https").host("nominatim.openstreetmap.org")
                        .path("/search").queryParam("q", location).queryParam("format", "jsonv2")
                        .queryParam("limit", 1).build())
                .header("User-Agent", USER_AGENT).retrieve().body(JsonNode.class);
        return results != null && results.isArray() && !results.isEmpty() ? results.get(0) : null;
    }
}