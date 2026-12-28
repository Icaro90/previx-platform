package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthHttpSecurityTests {
    @Autowired private MockMvc mockMvc;

    @Test
    void loginIsPublicAndValidCredentialsIssueBearerTokenThatUnlocksApi() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-operator","password":"test-only-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(1800))
                .andExpect(jsonPath("$.username").value("test-operator"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        String token = tokenFrom(login);
        mockMvc.perform(get("/api/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerCount").isNumber());
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void firstAccessAndResetTokensOnlySetPasswordAndCannotBeReused() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String username = "employee-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult created = mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"companyName":"Empresa de teste","username":"%s"}
                                """.formatted(username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer.companyName").value("Empresa de teste"))
                .andExpect(jsonPath("$.userAccount.username").value(username))
                .andExpect(jsonPath("$.firstAccessToken.expiresAt").isNotEmpty())
                .andReturn();
        String firstAccessToken = jsonStringField(created, "token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"any-long-password\"}".formatted(username)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/first-access/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"first-password-123\"}".formatted(firstAccessToken)))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/first-access/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"second-password-123\"}".formatted(firstAccessToken)))
                .andExpect(status().isBadRequest());

        String userToken = loginToken(username, "first-password-123");
        mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Sem permissão\",\"username\":\"denied-user\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/auth/password-reset-requests")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        String knownRequest = requestPasswordReset(username);
        String unknownRequest = requestPasswordReset("missing-" + UUID.randomUUID());
        assertEquals(knownRequest, unknownRequest, "public response must not enumerate registered accounts");

        MvcResult pending = mockMvc.perform(get("/api/auth/password-reset-requests")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value(username))
                .andReturn();
        long requestId = resetRequestId(pending, username);
        MvcResult issued = mockMvc.perform(post("/api/auth/password-reset-requests/%d/token".formatted(requestId))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andReturn();
        String resetToken = jsonStringField(issued, "token");

        mockMvc.perform(post("/api/auth/password-reset/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"reset-password-456\"}".formatted(resetToken)))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/password-reset/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"another-password-789\"}".formatted(resetToken)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"first-password-123\"}".formatted(username)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"reset-password-456\"}".formatted(username)))
                .andExpect(status().isOk());
    }

    @Test
    void adminRequiresPasswordChangeAndRestrictsThenRevokesEveryOlderSession() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String username = "change-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult created = mockMvc.perform(post("/api/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Conta protegida\",\"username\":\"%s\"}".formatted(username)))
                .andExpect(status().isCreated()).andReturn();
        long customerId = numberField(created, "id");
        MvcResult reissued = mockMvc.perform(post("/api/customers/%d/access/first-access-token".formatted(customerId))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andReturn();
        String firstAccessToken = jsonStringField(reissued, "token");
        mockMvc.perform(post("/api/auth/first-access/complete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"initial-password-123\"}".formatted(firstAccessToken)))
                .andExpect(status().isNoContent());

        String existingSession = loginToken(username, "initial-password-123");
        MvcResult customerList = mockMvc.perform(get("/api/customers").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andReturn();
        assertTrue(customerList.getResponse().getContentAsString().contains("\"username\":\"" + username + "\""));
        assertTrue(customerList.getResponse().getContentAsString().contains("\"firstAccessPending\":false"));
        assertFalse(customerList.getResponse().getContentAsString().contains(firstAccessToken),
                "customer reads must never return a raw token");

        mockMvc.perform(post("/api/customers/%d/access/require-password-change".formatted(customerId))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustChangePassword").value(true));
        mockMvc.perform(post("/api/customers/%d/access/first-access-token".formatted(customerId))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + existingSession))
                .andExpect(status().isForbidden());

        MvcResult restrictedLogin = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"initial-password-123\"}".formatted(username)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mustChangePassword").value(true)).andReturn();
        String restrictedToken = jsonStringField(restrictedLogin, "accessToken");
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + restrictedToken))
                .andExpect(status().isForbidden());

        MvcResult completed = mockMvc.perform(post("/api/auth/required-password-change/complete")
                        .header("Authorization", "Bearer " + restrictedToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"replacement-password-456\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mustChangePassword").value(false)).andReturn();
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + restrictedToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + jsonStringField(completed, "accessToken")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"initial-password-123\"}".formatted(username)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCreationRequiresAdminAndInvitationCodeFlowIsGone() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"No admin\",\"username\":\"no-admin\"}"))
                .andExpect(status().isUnauthorized());
        String adminToken = loginToken("test-operator", "test-only-password");
        mockMvc.perform(post("/api/auth/invitations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"legacy-invite\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/auth/invitations/accept")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"invitationCode\":\"unused\",\"password\":\"long-enough-password\"}"))
                .andExpect(status().isNotFound());
    }

    private String requestPasswordReset(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/password-reset-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\"}".formatted(username)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andReturn();
        return result.getResponse().getContentAsString();
    }

    private String loginToken(String username, String password) throws Exception {
        return tokenFrom(mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andExpect(status().isOk()).andReturn());
    }

    private String tokenFrom(MvcResult result) throws Exception { return jsonStringField(result, "accessToken"); }

    private String jsonStringField(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(field) + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"")
                .matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find(), "JSON string field not found: " + field);
        return matcher.group(1);
    }

    private long numberField(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(field) + "\\\"\\s*:\\s*(\\d+)")
                .matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find(), "JSON numeric field not found: " + field);
        return Long.parseLong(matcher.group(1));
    }

    private long resetRequestId(MvcResult result, String username) throws Exception {
        Pattern itemPattern = Pattern.compile("\\{[^{}]*\\\"username\\\"\\s*:\\s*\\\"" + Pattern.quote(username) + "\\\"[^{}]*\\}");
        Matcher item = itemPattern.matcher(result.getResponse().getContentAsString());
        assertTrue(item.find(), "reset request not found for username");
        Matcher id = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(item.group());
        assertTrue(id.find(), "reset request id not found");
        return Long.parseLong(id.group(1));
    }
}
