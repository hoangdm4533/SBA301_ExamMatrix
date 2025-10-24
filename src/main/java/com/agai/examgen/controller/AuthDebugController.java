package com.agai.examgen.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@CrossOrigin(origins = "*")
public class AuthDebugController {

    @GetMapping("/auth-status")
    public ResponseEntity<Map<String, Object>> getAuthStatus() {
        Map<String, Object> response = new HashMap<>();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null) {
            response.put("authenticated", auth.isAuthenticated());
            response.put("username", auth.getName());
            response.put("authorities", auth.getAuthorities().toString());
            response.put("principal", auth.getPrincipal().toString());
            response.put("status", "SUCCESS");
        } else {
            response.put("authenticated", false);
            response.put("status", "NO_AUTHENTICATION");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/test-protected")
    public ResponseEntity<Map<String, String>> testProtected() {
        Map<String, String> response = new HashMap<>();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        response.put("message", "If you see this, authentication works!");
        response.put("user", auth != null ? auth.getName() : "unknown");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-token")
    public ResponseEntity<Map<String, Object>> checkToken() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> response = new HashMap<>();

        if (auth != null && auth.isAuthenticated()) {
            response.put("authenticated", true);
            response.put("username", auth.getName());
            response.put("authorities", auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toArray());
            response.put("hasRoleUser", auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        } else {
            response.put("authenticated", false);
        }

        return ResponseEntity.ok(response);
    }
}
