
package com.workflowx.controller;

import com.workflowx.dto.LoginRequest;
import com.workflowx.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Map<String, String> login(
            @Valid @RequestBody LoginRequest request) {

        String token = authService.login(request);

        return Map.of(
            "message", "Login successful",
            "token", token
        );
    }
}
