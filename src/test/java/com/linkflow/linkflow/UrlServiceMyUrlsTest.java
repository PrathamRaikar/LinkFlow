package com.linkflow.linkflow;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class UrlServiceMyUrlsTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void getAllUrlsByOwnerShouldReturnUsersUrls() {

        Long ownerId = 1L;

        Url url1 = new Url();
        url1.setShortCode("abc12345");
        url1.setOriginalUrl("https://www.youtube.com");

        Url url2 = new Url();
        url2.setShortCode("def67890");
        url2.setOriginalUrl("https://www.google.com");

        List<Url> expectedUrls = List.of(url1, url2);

        when(urlRepository.findAllByOwnerId(ownerId))
                .thenReturn(expectedUrls);

        List<Url> result =
                urlService.getAllUrlsByOwner(ownerId);

        assertEquals(2, result.size());

        assertEquals(
                "abc12345",
                result.get(0).getShortCode()
        );

        assertEquals(
                "def67890",
                result.get(1).getShortCode()
        );

        verify(urlRepository)
                .findAllByOwnerId(ownerId);
    }
}
