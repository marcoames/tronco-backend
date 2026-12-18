package com.example.tronco.integration;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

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
        "spring.main.lazy-initialization=false"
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
