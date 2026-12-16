package com.example.travelcompanion.user;

import com.example.travelcompanion.trip.Trip;
import com.example.travelcompanion.trip.TripRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AppUserService {
    private final AppUserRepository users;
    private final TripRepository trips;

    public AppUserService(AppUserRepository users, TripRepository trips) {
        this.users = users; this.trips = trips;
    }

    @Transactional
    public AppUser upsertFromGoogle(OidcUser principal) {
        String subject = principal.getSubject();
        String email = principal.getEmail();
        if (subject == null || subject.isBlank() || email == null || email.isBlank()) {
            throw new IllegalArgumentException("Google did not provide a stable user ID and email address.");
        }
        String name = principal.getFullName() == null ? email : principal.getFullName();
        AppUser user = users.findByGoogleSubject(subject).orElse(null);
        if (user == null) {
            user = users.save(new AppUser(subject, email, name));
            // Preserve trips created by the original single-user local prototype for its first signed-in user.
            AppUser firstUser = user;
            List<Trip> unownedTrips = trips.findAllByOwnerIsNull();
            unownedTrips.forEach(trip -> trip.assignOwner(firstUser));
            trips.saveAll(unownedTrips);
        }
        user.updateProfile(email, name);
        return users.save(user);
    }
}