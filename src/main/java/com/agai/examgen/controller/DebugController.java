package com.agai.examgen.controller;

import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.TeacherRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Debug", description = "Debug endpoints - Remove in production!")
public class DebugController {

    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "List all teachers", description = "DEBUG: List all teachers in database")
    @GetMapping("/teachers")
    public ResponseEntity<List<Teacher>> getAllTeachers() {
        return ResponseEntity.ok(teacherRepository.findAll());
    }

    @Operation(summary = "Count teachers", description = "DEBUG: Count total teachers")
    @GetMapping("/teachers/count")
    public ResponseEntity<Map<String, Object>> countTeachers() {
        Map<String, Object> result = new HashMap<>();
        result.put("count", teacherRepository.count());
        result.put("teachers", teacherRepository.findAll().stream()
                .map(t -> Map.of(
                        "id", t.getId(),
                        "username", t.getUsername(),
                        "email", t.getEmail() != null ? t.getEmail() : "N/A",
                        "fullName", t.getFullName() != null ? t.getFullName() : "N/A"
                ))
                .toList());
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Check admin user", description = "DEBUG: Check if admin user exists")
    @GetMapping("/check-admin")
    public ResponseEntity<Map<String, Object>> checkAdmin() {
        Map<String, Object> result = new HashMap<>();
        var adminOpt = teacherRepository.findByUsername("admin");
        result.put("exists", adminOpt.isPresent());
        if (adminOpt.isPresent()) {
            Teacher admin = adminOpt.get();
            result.put("username", admin.getUsername());
            result.put("email", admin.getEmail());
            result.put("fullName", admin.getFullName());
            result.put("passwordSet", admin.getPassword() != null && !admin.getPassword().isEmpty());
        }
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Test password", description = "DEBUG: Test if password matches for a user")
    @PostMapping("/test-password")
    public ResponseEntity<Map<String, Object>> testPassword(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();
        var teacherOpt = teacherRepository.findByUsername(username);

        if (teacherOpt.isEmpty()) {
            result.put("error", "User not found");
            result.put("matches", false);
            return ResponseEntity.ok(result);
        }

        Teacher teacher = teacherOpt.get();
        boolean matches = passwordEncoder.matches(password, teacher.getPassword());
        result.put("username", username);
        result.put("matches", matches);
        result.put("encodedPassword", teacher.getPassword().substring(0, 20) + "...");

        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Create admin manually", description = "DEBUG: Manually create admin user")
    @PostMapping("/create-admin")
    public ResponseEntity<Map<String, String>> createAdmin() {
        Map<String, String> result = new HashMap<>();

        if (teacherRepository.findByUsername("admin").isPresent()) {
            result.put("status", "error");
            result.put("message", "Admin user already exists");
            return ResponseEntity.ok(result);
        }

        Teacher admin = new Teacher();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Administrator");
        admin.setEmail("admin@exam.com");
        teacherRepository.save(admin);

        result.put("status", "success");
        result.put("message", "Admin user created successfully");
        result.put("username", "admin");
        result.put("password", "admin123");

        return ResponseEntity.ok(result);
    }
}

