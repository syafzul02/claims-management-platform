package com.example.claims.auth;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public Map<String, String> getCurrentUser(
            Authentication authentication
    ) {

        String role = authentication.getAuthorities()
                .stream()
                .map(authority ->
                        authority.getAuthority()
                                .replaceFirst("^ROLE_", "")
                )
                .findFirst()
                .orElse("UNKNOWN");

        return Map.of(
                "email", authentication.getName(),
                "role", role
        );
    }
}