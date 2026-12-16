package com.example.travelcompanion.user;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserService {
    private final AppUserRepository users;
    public AppUserService(AppUserRepository users) { this.users = users; }

    @Transactional
    public AppUser upsertFromGoogle(OidcUser principal) {
        String subject = principal.getSubject();
        String email = principal.getEmail();
        if (subject == null || subject.isBlank() || email == null || email.isBlank()) {
            throw new IllegalArgumentException("Google did not provide a stable user ID and email address.");
        }
        String name = principal.getFullName() == null ? email : principal.getFullName();
        AppUser user = users.findByGoogleSubject(subject).orElseGet(() -> new AppUser(subject, email, name));
        user.updateProfile(email, name);
        return users.save(user);
    }
}