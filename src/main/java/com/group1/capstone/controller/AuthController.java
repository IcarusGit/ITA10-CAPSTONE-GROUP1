package com.group1.capstone.controller;

import com.group1.capstone.dto.AuthRequest;
import com.group1.capstone.dto.AuthResponse;
import com.group1.capstone.dto.RegisterRequest;
import com.group1.capstone.model.entity.User;
import com.group1.capstone.security.CustomUserDetailsService;
import com.group1.capstone.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication operations")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userService;

    // // Registration endpoint
    // @PostMapping("/register")
    // public String register(@RequestBody RegisterRequest request) {
    // User user = userService.registerUser(request.getUsername(),
    // request.getPassword());
    // return "User registered with username: " + user.getUsername();
    // }

    // Registration endpoint
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        User user = userService.registerUser(request); // pass full DTO
        return "User registered with username: " + user.getUsername();
    }

    // Login endpoint
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        String token = jwtService.generateToken(request.getUsername());
        return new AuthResponse(token);
    }

    // Test protected endpoint
    @GetMapping("/test")
    public String test() {
        return "JWT authentication works";
    }

    // Test open endpoint
    @GetMapping("/open")
    public String testOpen() {
        return "Open endpoint";
    }
}
