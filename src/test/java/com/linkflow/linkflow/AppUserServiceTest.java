package com.linkflow.linkflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppUserServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AppUserService appUserService;

    @Test
    void registrationShouldHashPasswordAndSaveUser() {

        String rawPassword = "password123";
        String hashedPassword = "hashedPassword";

        when(appUserRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(rawPassword))
                .thenReturn(hashedPassword);

        AppUser savedUser = new AppUser();

        savedUser.setId(1L);
        savedUser.setName("Test User");
        savedUser.setEmail("test@gmail.com");
        savedUser.setPasswordHash(hashedPassword);

        when(appUserRepository.save(any(AppUser.class)))
                .thenReturn(savedUser);

        AppUser result = appUserService.registerUser(
                "Test User",
                "test@gmail.com",
                rawPassword
        );

        assertEquals("Test User", result.getName());
        assertEquals("test@gmail.com", result.getEmail());
        assertEquals(hashedPassword, result.getPasswordHash());

        verify(passwordEncoder).encode(rawPassword);
        verify(appUserRepository).save(any(AppUser.class));
    }

    @Test
    void registrationShouldRejectDuplicateEmail() {

        AppUser existingUser = new AppUser();

        existingUser.setEmail("test@gmail.com");

        when(appUserRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(existingUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> appUserService.registerUser(
                        "Another User",
                        "test@gmail.com",
                        "password123"
                )
        );

        verify(appUserRepository, never()).save(any(AppUser.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void authenticationShouldSucceedWithCorrectPassword() {

        AppUser user = new AppUser();

        user.setId(1L);
        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setPasswordHash("hashedPassword");

        when(appUserRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "hashedPassword"
        )).thenReturn(true);

        AppUser result = appUserService.authenticateUser(
                "test@gmail.com",
                "password123"
        );

        assertEquals(user, result);

        verify(passwordEncoder).matches(
                "password123",
                "hashedPassword"
        );
    }

    @Test
    void authenticationShouldFailWithWrongPassword() {

        AppUser user = new AppUser();

        user.setEmail("test@gmail.com");
        user.setPasswordHash("hashedPassword");

        when(appUserRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongpassword",
                "hashedPassword"
        )).thenReturn(false);

        assertThrows(
                ResponseStatusException.class,
                () -> appUserService.authenticateUser(
                        "test@gmail.com",
                        "wrongpassword"
                )
        );
    }

    @Test
    void authenticationShouldFailWhenUserDoesNotExist() {

        when(appUserRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> appUserService.authenticateUser(
                        "unknown@gmail.com",
                        "password123"
                )
        );

        verify(passwordEncoder, never()).matches(
                anyString(),
                anyString()
        );
    }
}