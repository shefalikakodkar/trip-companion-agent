package com.example.travelcompanion.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {
    private final AppUserRepository users;
    public CurrentUserService(AppUserRepository users) { this.users = users; }

    public AppUser requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser principal)) {
            throw new IllegalStateException("Sign in with Google to continue.");
        }
        return users.findByGoogleSubject(principal.getSubject())
                .orElseThrow(() -> new IllegalStateException("Your application profile could not be found. Please sign in again."));
    }
}