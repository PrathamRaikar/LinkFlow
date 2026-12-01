package com.linkflow.linkflow;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new user
    public AppUser registerUser(
            String name,
            String email,
            String password) {

        // Check whether the email is already registered
        if (appUserRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        // Create a new user
        AppUser user = new AppUser();

        user.setName(name);
        user.setEmail(email);

        // Hash the password before saving
        user.setPasswordHash(
                passwordEncoder.encode(password)
        );

        // Save the user in the database
        return appUserRepository.save(user);
    }

    // Authenticate an existing user
    public AppUser authenticateUser(
            String email,
            String password) {

        // Find the user using their email
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Verify the submitted password
        boolean passwordMatches = passwordEncoder.matches(
                password,
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        return user;
    }
}
