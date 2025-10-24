package com.agai.examgen.service;

import com.agai.examgen.dto.request.LoginRequest;
import com.agai.examgen.dto.response.JwtResponse;
import com.agai.examgen.entity.Teacher;
import com.agai.examgen.repository.TeacherRepository;
import com.agai.examgen.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public JwtResponse login(LoginRequest loginRequest) {
        Teacher teacher = teacherRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), teacher.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtTokenProvider.generateToken(teacher.getUsername());
        return new JwtResponse(token, teacher.getId(), teacher.getUsername());
    }
}

