
package com.example.employee.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.employee.dto.AdminRegistrationDTO;
import com.example.employee.entity.Admin;
import com.example.employee.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AdminService adminService;

    public AuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Register a new administrator
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody AdminRegistrationDTO dto) {

        try {
            Admin admin = adminService.registerAdmin(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Registration successful",
                            "username", admin.getUsername()
                    ));

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    // Get the currently logged-in administrator
    @GetMapping("/me")
    public ResponseEntity<?> currentAdmin(
            Authentication authentication) {

        return ResponseEntity.ok(
                Map.of("username", authentication.getName())
        );
    }
}
