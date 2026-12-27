package com.krikbuzz.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.krikbuzz.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            if (request.username() == null || request.username().isBlank()
                    || request.email() == null || request.email().isBlank()
                    || request.password() == null || request.password().length() < 8) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Provide a username, valid email and password of at least 8 characters"));
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(
                authService.signup(
                    request.username().trim(),
                    request.email().trim().toLowerCase(),
                    request.password()
                )
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            if (request.email() == null || request.password() == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email and password are required"));
            }

            return ResponseEntity.ok(
                authService.login(
                    request.email().trim().toLowerCase(),
                    request.password()
                )
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", e.getMessage()));
        }
    }

    public record SignupRequest(String username, String email, String password) {}
    public record LoginRequest(String email, String password) {}
}