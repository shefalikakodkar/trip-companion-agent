package com.example.travelcompanion.security;

import com.example.travelcompanion.user.AppUserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class GoogleLoginSuccessHandler implements AuthenticationSuccessHandler {
    private final AppUserService users;
    public GoogleLoginSuccessHandler(AppUserService users) { this.users = users; }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (!(authentication.getPrincipal() instanceof OidcUser principal)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Google OpenID Connect login was not completed.");
            return;
        }
        users.upsertFromGoogle(principal);
        response.sendRedirect("/");
    }
}