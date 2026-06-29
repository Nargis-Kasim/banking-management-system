package org.project.bankingmanagementsystem.controller;

import org.project.bankingmanagementsystem.dto.AuthRequest;
import org.project.bankingmanagementsystem.dto.AuthResponse;
import org.project.bankingmanagementsystem.entity.User;
import org.project.bankingmanagementsystem.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    // Constructor injection to wire up our service brain
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    //1. Endpoint for Registration: POST http://localhost:8080/api/auth/register
    @PostMapping("/register")
    public ResponseEntity<String> regiter(@RequestBody User user){
        String result = authService.registerUser(user);
        return ResponseEntity.ok(result);
    }

    // 2. Endpoint for Login: POST http://localhost:8080/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest){
        String token = authService.loginUser(authRequest.getUserName(), authRequest.getPassword());
        return ResponseEntity.ok(new AuthResponse(token));
    }
}
