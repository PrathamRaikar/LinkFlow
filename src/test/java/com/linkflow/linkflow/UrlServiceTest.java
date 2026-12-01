package com.linkflow.linkflow;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    private AppUser testUser;

    @BeforeEach
    void setUp() {

        testUser = new AppUser();

        testUser.setId(1L);
        testUser.setName("Alex");
        testUser.setEmail("alex@gmail.com");
    }

    @Test
    void createShortUrlShouldSaveUrlSuccessfully() {

        String originalUrl = "https://www.youtube.com";

        when(urlRepository.findByShortCode(anyString()))
                .thenReturn(Optional.empty());

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url savedUrl = urlService.createShortUrl(
                originalUrl,
                null,
                testUser
        );

        assertNotNull(savedUrl.getShortCode());
        assertEquals(8, savedUrl.getShortCode().length());
        assertEquals(originalUrl, savedUrl.getOriginalUrl());
        assertEquals(testUser, savedUrl.getOwner());

        verify(urlRepository, times(1))
                .save(any(Url.class));
    }

    @Test
    void expiredUrlShouldNotIncrementClickCount() {

        String shortCode = "abc12345";

        Url expiredUrl = new Url();

        expiredUrl.setShortCode(shortCode);
        expiredUrl.setOriginalUrl("https://www.youtube.com");

        expiredUrl.setExpiresAt(
                LocalDateTime.now().minusDays(1)
        );

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.of(expiredUrl));

        Optional<Url> result =
                urlService.getUrlAndIncrementClick(shortCode);

        assertTrue(result.isEmpty());

        verify(urlRepository, never())
                .incrementClickCount(shortCode);
    }

    @Test
    void userShouldAccessOwnUrlAnalytics() {

        String shortCode = "abc12345";

        Url url = new Url();

        url.setShortCode(shortCode);
        url.setOriginalUrl("https://www.youtube.com");
        url.setClickCount(10L);
        url.setCreatedAt(LocalDateTime.now().minusDays(2));
        url.setLastClickedAt(LocalDateTime.now());
        url.setOwner(testUser);

        when(urlRepository.findByShortCodeAndOwnerId(
                shortCode, 1L))
                .thenReturn(Optional.of(url));

        Optional<UrlAnalyticsResponse> result =
                urlService.getUrlAnalytics(shortCode, 1L);

        assertTrue(result.isPresent());

        assertEquals(shortCode, result.get().getShortCode());
        assertEquals(10L, result.get().getClickCount());

        verify(urlRepository, times(1))
                .findByShortCodeAndOwnerId(shortCode, 1L);
    }

    @Test
    void userShouldNotAccessAnotherUsersAnalytics() {

        String shortCode = "xyz98765";

        when(urlRepository.findByShortCodeAndOwnerId(
                shortCode, 1L))
                .thenReturn(Optional.empty());

        Optional<UrlAnalyticsResponse> result =
                urlService.getUrlAnalytics(shortCode, 1L);

        assertTrue(result.isEmpty());

        verify(urlRepository, times(1))
                .findByShortCodeAndOwnerId(shortCode, 1L);
    }
}
