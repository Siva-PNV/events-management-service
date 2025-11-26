package com.university.events.service.admin.controller;

import com.university.events.service.admin.AdminUser;
import com.university.events.service.admin.CreateAdmin;
import com.university.events.service.admin.dto.AdminLoginRequest;
import com.university.events.service.admin.dto.AdminLoginResponse;
import com.university.events.service.admin.dto.AuthResult;
import com.university.events.service.admin.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@CrossOrigin(value = "http://localhost:4200", allowCredentials = "true")
public class AdminAuthController {

    private final AdminAuthService authService;

    public AdminAuthController(AdminAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AdminLoginRequest request) {
        AuthResult authResult = authService.login(request.getUsername(), request.getPassword());
        if (authResult == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
        return ResponseEntity.ok(new AdminLoginResponse(
                authResult.getToken(),
                authResult.getExpiresAt(),
                authResult.getId(),
                authResult.getUsername(),
                authResult.getRole()
        ));
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateAdmin request) {
        try{
            AdminUser newUser = authService.createUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @DeleteMapping("/users")
    public ResponseEntity<?> deleteUserByQuery(@RequestParam Long id) {
        try {
            authService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
}
