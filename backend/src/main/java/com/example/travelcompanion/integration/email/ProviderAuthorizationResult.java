package com.example.travelcompanion.integration.email;

/** Credentials and identity returned by a provider after OAuth authorization. */
public record ProviderAuthorizationResult(String emailAddress, String refreshToken) {}
