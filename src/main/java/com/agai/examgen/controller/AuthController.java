package com.agai.examgen.controller;

import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.TeacherRepository;
import com.agai.examgen.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication endpoints using teachers table")
public class AuthController {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Login with teacher username and password to get JWT token")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<Teacher> teacherOpt = teacherRepository.findByUsername(request.getUsername());

        if (teacherOpt.isPresent() && passwordEncoder.matches(request.getPassword(), teacherOpt.get().getPassword())) {
            Teacher teacher = teacherOpt.get();
            String token = jwtUtil.generateToken(request.getUsername());
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("username", teacher.getUsername());
            response.put("fullName", teacher.getFullName());
            response.put("email", teacher.getEmail());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest().body("Invalid credentials");
    }

    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new teacher account")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (teacherRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        Teacher teacher = new Teacher();
        teacher.setUsername(request.getUsername());
        teacher.setPassword(passwordEncoder.encode(request.getPassword()));
        teacher.setFullName(request.getFullName());
        teacher.setEmail(request.getEmail());
        teacherRepository.save(teacher);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Teacher registered successfully");
        response.put("username", teacher.getUsername());
        return ResponseEntity.ok(response);
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String username;
        private String password;
        private String fullName;
        private String email;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
