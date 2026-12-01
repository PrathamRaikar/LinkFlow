package com.linkflow.linkflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validTokenShouldAuthenticateUser() throws Exception {

        String token = "valid.jwt.token";
        String email = "test@gmail.com";

        AppUser user = new AppUser();

        user.setId(1L);
        user.setName("Test User");
        user.setEmail(email);
        user.setRole("USER");

        HttpServletRequest request =
                mock(HttpServletRequest.class);

        HttpServletResponse response =
                mock(HttpServletResponse.class);

        jakarta.servlet.FilterChain filterChain =
                mock(jakarta.servlet.FilterChain.class);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.extractUsername(token))
                .thenReturn(email);

        when(appUserRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(jwtService.isTokenValid(token, user))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertEquals(user, authentication.getPrincipal());
        assertEquals("ROLE_USER",
                authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void missingTokenShouldNotAuthenticateUser() throws Exception {

        HttpServletRequest request =
                mock(HttpServletRequest.class);

        HttpServletResponse response =
                mock(HttpServletResponse.class);

        jakarta.servlet.FilterChain filterChain =
                mock(jakarta.servlet.FilterChain.class);

        when(request.getHeader("Authorization"))
                .thenReturn(null);

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );

        verify(filterChain).doFilter(request, response);

        verifyNoInteractions(jwtService);
        verifyNoInteractions(appUserRepository);
    }

    @Test
    void invalidTokenShouldNotAuthenticateUser() throws Exception {

        String token = "invalid.jwt.token";

        HttpServletRequest request =
                mock(HttpServletRequest.class);

        HttpServletResponse response =
                mock(HttpServletResponse.class);

        jakarta.servlet.FilterChain filterChain =
                mock(jakarta.servlet.FilterChain.class);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.extractUsername(token))
                .thenThrow(
                        new io.jsonwebtoken.JwtException(
                                "Invalid token"
                        )
                );

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void validTokenForNonexistentUserShouldNotAuthenticate()
            throws Exception {

        String token = "valid.jwt.token";
        String email = "unknown@gmail.com";

        HttpServletRequest request =
                mock(HttpServletRequest.class);

        HttpServletResponse response =
                mock(HttpServletResponse.class);

        jakarta.servlet.FilterChain filterChain =
                mock(jakarta.servlet.FilterChain.class);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        when(jwtService.extractUsername(token))
                .thenReturn(email);

        when(appUserRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        jwtAuthenticationFilter.doFilter(
                request,
                response,
                filterChain
        );

        assertNull(
                SecurityContextHolder.getContext()
                        .getAuthentication()
        );

        verify(filterChain).doFilter(request, response);

        verify(jwtService, never())
                .isTokenValid(anyString(), any(AppUser.class));
    }
}