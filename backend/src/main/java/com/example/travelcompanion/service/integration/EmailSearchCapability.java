package com.example.travelcompanion.service.integration;

/** Application-level capability. Implementations must scope searches to the authenticated user. */
public interface EmailSearchCapability {
    String search(String query);
}
