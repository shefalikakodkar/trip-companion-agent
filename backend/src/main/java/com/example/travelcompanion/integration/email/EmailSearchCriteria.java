package com.example.travelcompanion.integration.email;

/** Provider-neutral search intent. Providers translate this into their native query syntax. */
public record EmailSearchCriteria(String destination, int maxResults) {
    public EmailSearchCriteria {
        if (maxResults < 1 || maxResults > 100) {
            throw new IllegalArgumentException("maxResults must be between 1 and 100.");
        }
    }
}
