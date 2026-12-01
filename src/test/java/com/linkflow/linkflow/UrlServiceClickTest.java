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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class UrlServiceClickTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void validUrlAccessShouldIncrementClickCount() {

        String shortCode = "test1234";

        Url url = new Url();

        url.setShortCode(shortCode);
        url.setOriginalUrl("https://www.youtube.com");
        url.setClickCount(5L);

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(
                    Optional.of(url),
                    Optional.of(url)
                );

        when(urlRepository.incrementClickCount(shortCode))
                .thenReturn(1);

        Optional<Url> result =
                urlService.getUrlAndIncrementClick(shortCode);

        assertTrue(result.isPresent());

        assertEquals(
                shortCode,
                result.get().getShortCode()
        );

        assertEquals(
                "https://www.youtube.com",
                result.get().getOriginalUrl()
        );

        verify(urlRepository, times(2))
                .findByShortCode(shortCode);

        verify(urlRepository, times(1))
                .incrementClickCount(shortCode);
    }
}
