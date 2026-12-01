package com.linkflow.linkflow;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.List;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest(properties = {
    "jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @MockitoBean
    private UrlService urlService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void protectedEndpointShouldRejectRequestWithoutToken()
            throws Exception {

        mockMvc.perform(get("/api/urls/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointShouldAcceptValidToken()
            throws Exception {

        String token = "valid.jwt.token";
        String email = "test@gmail.com";

        AppUser user = new AppUser();

        user.setId(1L);
        user.setName("Test User");
        user.setEmail(email);
        user.setRole("USER");

        when(jwtService.extractUsername(token))
                .thenReturn(email);

        when(appUserRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(jwtService.isTokenValid(token, user))
                .thenReturn(true);

        when(urlService.getAllUrlsByOwner(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/urls/my")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void protectedEndpointShouldRejectInvalidToken()
            throws Exception {

        String token = "invalid.jwt.token";

        when(jwtService.extractUsername(token))
                .thenThrow(
                        new io.jsonwebtoken.JwtException(
                                "Invalid token"
                        )
                );

        mockMvc.perform(get("/api/urls/my")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}
