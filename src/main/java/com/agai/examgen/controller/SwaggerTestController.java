package com.agai.examgen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@Tag(name = "Test Controller", description = "Simple test endpoints to verify Swagger is working")
public class SwaggerTestController {

    @GetMapping("/hello")
    @Operation(summary = "Simple Hello World", description = "Returns a hello world message to test Swagger")
    public ResponseEntity<Map<String, String>> hello() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Hello from Swagger Test Controller!");
        response.put("status", "SUCCESS");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    @Operation(summary = "API Status Check", description = "Returns the current API status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> response = new HashMap<>();
        response.put("api", "Exam Generator API");
        response.put("version", "1.0.0");
        response.put("status", "RUNNING");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/echo")
    @Operation(summary = "Echo Test", description = "Echoes back the input message")
    public ResponseEntity<Map<String, String>> echo(@RequestBody Map<String, String> input) {
        Map<String, String> response = new HashMap<>();
        response.put("echo", input.getOrDefault("message", "No message provided"));
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return ResponseEntity.ok(response);
    }
}
