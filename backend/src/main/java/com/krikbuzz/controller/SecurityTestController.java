package com.krikbuzz.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecurityTestController {

    @GetMapping("/api/test/auth")
    public Map<String, String> test(Authentication authentication) {
        return Map.of(
            "status", "authenticated",
            "username", authentication.getName(),
            "role", authentication.getAuthorities().toString()
        );
    }
}