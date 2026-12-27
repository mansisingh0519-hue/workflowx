
package com.workflowx.controller;

import com.workflowx.dto.CreateUserRequest;
import com.workflowx.entity.User;
import com.workflowx.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> registerUser(
            @Valid @RequestBody CreateUserRequest request) {

        User user = userService.registerUser(
            request.name(),
            request.email(),
            request.password(),
            request.tenantId()
        );

        return Map.of(
            "message", "User registered successfully",
            "userId", user.getId(),
            "name", user.getName(),
            "email", user.getEmail(),
            "role", user.getRole(),
            "tenantId", user.getTenant().getId()
        );
    }
}
