package com.example.travelcompanion.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class AuthController {
    @GetMapping("/api/auth/me")
    public Map<String, Object> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser user)) {
            return Map.of("authenticated", false);
        }
        return Map.of("authenticated", true, "email", user.getEmail(),
                "name", user.getFullName() == null ? user.getEmail() : user.getFullName(),
                "picture", user.getPicture() == null ? "" : user.getPicture());
    }

    @GetMapping("/api/auth/csrf")
    public Map<String, String> csrf(@RequestAttribute("_csrf") CsrfToken token) {
        return Map.of("token", token.getToken());
    }
}