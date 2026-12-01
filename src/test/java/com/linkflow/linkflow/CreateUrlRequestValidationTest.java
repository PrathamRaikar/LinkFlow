package com.linkflow.linkflow;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateUrlRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();
    }

    @Test
    void pastExpirationDateShouldFailValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("https://www.youtube.com");
        request.setExpiresAt(LocalDateTime.now().minusDays(1));

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());

        assertTrue(
            violations.stream().anyMatch(
                violation ->
                    violation.getPropertyPath()
                            .toString()
                            .equals("expiresAt")
            )
        );
    }

    @Test
    void futureExpirationDateShouldPassValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("https://www.youtube.com");
        request.setExpiresAt(LocalDateTime.now().plusDays(1));

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void nullExpirationDateShouldPassValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("https://www.youtube.com");
        request.setExpiresAt(null);

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankOriginalUrlShouldFailValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("   ");

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void unsupportedProtocolShouldFailValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("ftp://example.com");

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void validHttpUrlShouldPassValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("http://example.com");

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void validHttpsUrlShouldPassValidation() {

        CreateUrlRequest request = new CreateUrlRequest();

        request.setOriginalUrl("https://www.youtube.com");

        Set<ConstraintViolation<CreateUrlRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }
}
