package com.example.tronco.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

import java.util.Map;
import java.util.UUID;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth-security-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.sql.init.mode=never",
        "spring.main.lazy-initialization=false",
        "jwt.secret=test-only-jwt-secret"
})
@AutoConfigureMockMvc
class AuthSecurityIntegrationTest {

    private static final String PASSWORD = "TestPassword123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void unauthenticatedUserCannotAccessProfile() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationRejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nome", "Invalid Email User",
                                "email", "not-an-email",
                                "senha", PASSWORD))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void registrationReturnsConflictForDuplicateEmail() throws Exception {
        TestUser user = createAuthenticatedUser();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nome", "Duplicate User",
                                "email", user.email(),
                                "senha", PASSWORD))))
                .andExpect(status().isConflict());
    }

    @Test
    void reservationsRejectOverlappingDatesAndAvailabilityQueryUsesDatabaseFilter() throws Exception {
        TestUser user = createAuthenticatedUser();
        LocalDate checkIn = LocalDate.now().plusDays(1000);
        LocalDate checkOut = checkIn.plusDays(2);
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "cabanaId", 1,
                "dataCheckIn", checkIn,
                "dataCheckOut", checkOut));

        mockMvc.perform(post("/api/v1/reservas")
                        .header("Authorization", bearerToken(user.token()))
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.precoTotal").value(1200.0));

        mockMvc.perform(post("/api/v1/reservas")
                        .header("Authorization", bearerToken(user.token()))
                        .contentType(APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/cabanas/available")
                        .param("dataInicio", checkIn.toString())
                        .param("dataFim", checkOut.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(not(hasItem(1))));
    }

    @Test
    void reservationRejectsCheckInInPast() throws Exception {
        TestUser user = createAuthenticatedUser();

        mockMvc.perform(post("/api/v1/reservas")
                        .header("Authorization", bearerToken(user.token()))
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "cabanaId", 1,
                                "dataCheckIn", LocalDate.now().minusDays(1),
                                "dataCheckOut", LocalDate.now().plusDays(1)))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void authenticatedUserCanAccessProfileButNotAdminUserList() throws Exception {
        TestUser user = createAuthenticatedUser();

        mockMvc.perform(get("/api/v1/usuarios/profile")
                        .header("Authorization", bearerToken(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.email()));

        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", bearerToken(user.token())))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCanAccessOwnRecordButNotAnotherUsersRecord() throws Exception {
        TestUser user = createAuthenticatedUser();
        TestUser anotherUser = createAuthenticatedUser();

        mockMvc.perform(get("/api/v1/usuarios/{id}", user.id())
                        .header("Authorization", bearerToken(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.email()));

        mockMvc.perform(get("/api/v1/usuarios/{id}", anotherUser.id())
                        .header("Authorization", bearerToken(user.token())))
                .andExpect(status().isForbidden());
    }

    private TestUser createAuthenticatedUser() throws Exception {
        String email = "test-" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "nome", "Integration Test User",
                                "email", email,
                                "senha", PASSWORD))))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "senha", PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginResponse = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        return new TestUser(
                loginResponse.get("id").asLong(),
                loginResponse.get("token").asText(),
                email);
    }

    private String bearerToken(String token) {
        return "Bearer " + token;
    }

    private record TestUser(long id, String token, String email) {
    }
}
