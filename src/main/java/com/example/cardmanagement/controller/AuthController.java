package com.example.cardmanagement.controller;

import com.example.cardmanagement.model.User;
import com.example.cardmanagement.repository.UserRepository;
import com.example.cardmanagement.security.JwtUtil;
import lombok.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setRole(req.getRole());
        userRepository.save(u);
        String token = jwtUtil.generateToken(u.getUsername(), u.getRole().name());
        return new AuthResponse(token);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        User u = userRepository.findByUsername(req.getUsername()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), u.getPassword())) throw new RuntimeException("Invalid credentials");
        String token = jwtUtil.generateToken(u.getUsername(), u.getRole().name());
        return new AuthResponse(token);
    }

    @Data static class RegisterRequest {
        private String username;
        private String password;
        private com.example.cardmanagement.model.Role role;
    }
    @Data static class LoginRequest {
        private String username;
        private String password;
    }
    @Data @AllArgsConstructor static class AuthResponse { private String token; }
}
