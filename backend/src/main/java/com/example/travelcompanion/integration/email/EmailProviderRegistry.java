package com.example.travelcompanion.integration.email;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class EmailProviderRegistry {
    private final Map<String, EmailProvider> providers;

    public EmailProviderRegistry(List<EmailProvider> implementations) {
        this.providers = implementations.stream().collect(Collectors.toUnmodifiableMap(
                provider -> normalize(provider.providerId()), Function.identity(),
                (first, second) -> { throw new IllegalStateException("Duplicate email provider id: " + first.providerId()); }));
    }

    public EmailProvider get(String providerId) {
        EmailProvider provider = providers.get(normalize(providerId));
        if (provider == null) throw new IllegalArgumentException("Unsupported email provider: " + providerId);
        return provider;
    }

    private static String normalize(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Email provider id is required.");
        return id.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
