package com.agai.examgen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Authentication Test", description = "Test authentication status")
@SecurityRequirement(name = "Bearer Authentication")
public class AuthTestController {

    @GetMapping("/auth-status")
    @Operation(summary = "Check authentication status", description = "Returns current authentication details")
    public ResponseEntity<Map<String, Object>> checkAuthStatus() {
        Map<String, Object> response = new HashMap<>();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null) {
            response.put("authenticated", false);
            response.put("message", "No authentication found in SecurityContext");
        } else {
            response.put("authenticated", auth.isAuthenticated());
            response.put("username", auth.getName());
            response.put("principal", auth.getPrincipal().toString());
            response.put("authorities", auth.getAuthorities().toString());
            response.put("details", auth.getDetails() != null ? auth.getDetails().toString() : "null");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/public")
    @Operation(summary = "Public endpoint", description = "No authentication required")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is a public endpoint - no auth required");
        return ResponseEntity.ok(response);
    }
}

