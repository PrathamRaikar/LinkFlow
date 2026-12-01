package com.linkflow.linkflow;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebMvcTest(UrlController.class)
@AutoConfigureMockMvc(addFilters = false)
class UrlControllerTest {

    @MockitoBean
    private UrlService urlService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shortUrlShouldRedirectToOriginalUrl() throws Exception {

        String shortCode = "abc12345";
        String originalUrl = "https://www.youtube.com";

        Url url = new Url();
        url.setShortCode(shortCode);
        url.setOriginalUrl(originalUrl);

        when(urlService.getUrlAndIncrementClick(shortCode))
                .thenReturn(Optional.of(url));

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", originalUrl));
    }

    @Test
    void nonexistentShortUrlShouldReturn404() throws Exception {

        String shortCode = "doesnotexist";

        when(urlService.getUrlAndIncrementClick(shortCode))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isNotFound());
    }

    @Test
    void expiredShortUrlShouldReturn404() throws Exception {

        String shortCode = "expired1";

        when(urlService.getUrlAndIncrementClick(shortCode))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidUrlShouldReturn400() throws Exception {

        String requestBody = """
                {
                    "originalUrl": "not-a-valid-url"
                }
                """;

        mockMvc.perform(post("/api/urls")
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void validUrlShouldReturn201AndResponseBody() throws Exception {

        AppUser testUser = new AppUser();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@gmail.com");
        testUser.setRole("USER");

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        testUser,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        Url savedUrl = new Url();
        savedUrl.setOriginalUrl("https://www.youtube.com");
        savedUrl.setShortCode("test1234");

        when(urlService.createShortUrl(
                "https://www.youtube.com",
                null,
                testUser
        )).thenReturn(savedUrl);

        String requestBody = """
                {
                    "originalUrl": "https://www.youtube.com"
                }
                """;

        mockMvc.perform(post("/api/urls")
                .with(request -> {
                    request.setUserPrincipal(authentication);
                    return request;
                })
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalUrl")
                        .value("https://www.youtube.com"))
                .andExpect(jsonPath("$.shortCode")
                        .value("test1234"))
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8080/test1234"));
    }
}