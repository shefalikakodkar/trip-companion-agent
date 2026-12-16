package com.example.travelcompanion.service.integration;

import java.util.UUID;

/** Implementations must scope searches to this authenticated application user. */
public interface EmailSearchCapability {
    String search(UUID authenticatedUserId, String query);
}
