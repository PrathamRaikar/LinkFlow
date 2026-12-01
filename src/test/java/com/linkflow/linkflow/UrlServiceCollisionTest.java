package com.linkflow.linkflow;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class UrlServiceCollisionTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void createShortUrlShouldRetryWhenCollisionOccurs() {

        Url existingUrl = new Url();
        existingUrl.setShortCode("existing1");

        when(urlRepository.findByShortCode(any(String.class)))
                .thenReturn(
                    Optional.of(existingUrl),
                    Optional.empty()
                );

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        Url createdUrl = urlService.createShortUrl(
                "https://www.youtube.com",
                null,
                null
        );

        assertNotNull(createdUrl);

        assertEquals(
                "https://www.youtube.com",
                createdUrl.getOriginalUrl()
        );

        assertNotNull(createdUrl.getShortCode());

        verify(urlRepository, times(2))
                .findByShortCode(any(String.class));

        verify(urlRepository, times(1))
                .save(any(Url.class));
    }
}
