package com.example.travelcompanion.user;
import com.example.travelcompanion.domain.trip.TripRepositoryPort;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service
public class AppUserService {
 private final AppUserRepository users;private final TripRepositoryPort trips;
 public AppUserService(AppUserRepository users,TripRepositoryPort trips){this.users=users;this.trips=trips;}
 @Transactional public AppUser upsertFromGoogle(OidcUser p){
  String subject=p.getSubject(),email=p.getEmail();if(subject==null||subject.isBlank()||email==null||email.isBlank())throw new IllegalArgumentException("Google did not provide a stable user ID and email address.");
  String name=p.getFullName()==null?email:p.getFullName();AppUser user=users.findByGoogleSubject(subject).orElse(null);
  if(user==null){user=users.save(new AppUser(subject,email,name));trips.assignUnownedTripsTo(user.getId());}
  user.updateProfile(email,name);return users.save(user);
 }
}
