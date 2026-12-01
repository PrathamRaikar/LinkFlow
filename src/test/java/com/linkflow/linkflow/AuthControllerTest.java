package com.linkflow.linkflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(AuthController.class)
class AuthControllerTest {

    @MockitoBean
    private AppUserService appUserService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registrationShouldReturn201AndResponseBody() throws Exception {

        AppUser savedUser = new AppUser();

        savedUser.setId(1L);
        savedUser.setName("Test User");
        savedUser.setEmail("test@gmail.com");

        when(appUserService.registerUser(
                "Test User",
                "test@gmail.com",
                "password123"
        )).thenReturn(savedUser);

        String requestBody = """
                {
                    "name": "Test User",
                    "email": "test@gmail.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@gmail.com"))
                .andExpect(jsonPath("$.message")
                        .value("Registration successful"));
    }

    @Test
    void loginShouldReturn200AndJwtToken() throws Exception {

        AppUser testUser = new AppUser();

        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@gmail.com");
        testUser.setRole("USER");

        String fakeToken = "mock.jwt.token";

        when(appUserService.authenticateUser(
                "test@gmail.com",
                "password123"
        )).thenReturn(testUser);

        when(jwtService.generateToken(testUser))
                .thenReturn(fakeToken);

        String requestBody = """
                {
                    "email": "test@gmail.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token")
                        .value(fakeToken))
                .andExpect(jsonPath("$.tokenType")
                        .value("Bearer"))
                .andExpect(jsonPath("$.message")
                        .value("Login successful"));
    }

    @Test
    void invalidRegistrationDataShouldReturn400() throws Exception {

        String requestBody = """
                {
                    "name": "",
                    "email": "not-an-email",
                    "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginWithInvalidCredentialsShouldReturn401() throws Exception {

        when(appUserService.authenticateUser(
                "test@gmail.com",
                "wrongpassword"
        )).thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        ));

        String requestBody = """
                {
                    "email": "test@gmail.com",
                    "password": "wrongpassword"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}