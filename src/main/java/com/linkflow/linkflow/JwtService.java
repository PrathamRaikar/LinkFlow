package com.linkflow.linkflow;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey secretKey;

    // Token validity: 24 hours
    private static final long JWT_EXPIRATION = 86400000;

    public JwtService(@Value("${jwt.secret}") String secret) {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate a JWT for an authenticated user
    public String generateToken(AppUser user) {

        Date issuedAt = new Date();

        Date expiration = new Date(
                issuedAt.getTime() + JWT_EXPIRATION
        );

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    // Extract the user's email from a JWT
    public String extractUsername(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // Validate a JWT against a user account
    public boolean isTokenValid(String token, AppUser user) {

        String username = extractUsername(token);

        return username.equals(user.getEmail());
    }
}
