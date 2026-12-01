package com.linkflow.linkflow;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;
    private final JwtService jwtService;

    public AuthController(
            AppUserService appUserService,
            JwtService jwtService) {

        this.appUserService = appUserService;
        this.jwtService = jwtService;
    }

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        AppUser savedUser = appUserService.registerUser(
                request.getName(),
                request.getEmail(),
                request.getPassword()
        );

        RegisterResponse response = new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                "Registration successful"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Login an existing user
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        // Verify email and password
        AppUser user = appUserService.authenticateUser(
                request.getEmail(),
                request.getPassword()
        );

        // Generate JWT
        String token = jwtService.generateToken(user);

        // Prepare login response
        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                "Login successful"
        );

        return ResponseEntity.ok(response);
    }
}
