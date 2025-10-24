package com.agai.examgen.controller;

import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple controller without security to test database access
 * This helps diagnose if the issue is with security config or database
 */
@RestController
@RequestMapping("/test")
public class SimpleTestController {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/ping")
    public Map<String, String> ping() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Server is running");
        return response;
    }

    @GetMapping("/db-status")
    public Map<String, Object> dbStatus() {
        Map<String, Object> response = new HashMap<>();
        try {
            long count = teacherRepository.count();
            response.put("status", "OK");
            response.put("teacherCount", count);
            response.put("message", "Database connection OK");
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
        }
        return response;
    }

    @GetMapping("/admin-exists")
    public Map<String, Object> adminExists() {
        Map<String, Object> response = new HashMap<>();
        try {
            var admin = teacherRepository.findByUsername("admin");
            response.put("exists", admin.isPresent());
            if (admin.isPresent()) {
                Teacher t = admin.get();
                response.put("id", t.getId());
                response.put("username", t.getUsername());
                response.put("email", t.getEmail());
                response.put("hasPassword", t.getPassword() != null && !t.getPassword().isEmpty());
            }
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }
        return response;
    }

    @PostMapping("/verify-password")
    public Map<String, Object> verifyPassword(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        try {
            var teacherOpt = teacherRepository.findByUsername(username);
            if (teacherOpt.isEmpty()) {
                response.put("error", "User not found");
                response.put("matches", false);
                return response;
            }

            Teacher teacher = teacherOpt.get();
            boolean matches = passwordEncoder.matches(password, teacher.getPassword());
            response.put("username", username);
            response.put("matches", matches);
            response.put("hashedPasswordPrefix", teacher.getPassword().substring(0, Math.min(20, teacher.getPassword().length())));
        } catch (Exception e) {
            response.put("error", e.getMessage());
        }
        return response;
    }
}

