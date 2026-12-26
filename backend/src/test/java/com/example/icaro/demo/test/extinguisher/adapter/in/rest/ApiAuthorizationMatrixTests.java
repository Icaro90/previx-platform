package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class ApiAuthorizationMatrixTests {
    @Autowired private MockMvc mockMvc;

    @Test
    void anonymousCannotReachProtectedApiMethods() throws Exception {
        MockHttpServletRequestBuilder[] requests = {
                get("/api/customers"), post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("{}"),
                put("/api/customers/1").contentType(MediaType.APPLICATION_JSON).content("{}"),
                patch("/api/customers/1/status").contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"),
                delete("/api/customers/1"), get("/api/extinguishers"),
                post("/api/extinguishers").contentType(MediaType.APPLICATION_JSON).content("{}"),
                put("/api/extinguishers/1").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/extinguishers/1/history"), get("/api/service-orders"),
                post("/api/service-orders").contentType(MediaType.APPLICATION_JSON).content("{}"),
                post("/api/service-orders/1/complete").contentType(MediaType.APPLICATION_JSON).content("{}"),
                post("/api/service-orders/1/items/1/complete").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/equipment"), get("/api/equipment/1"),
                post("/api/equipment").contentType(MediaType.APPLICATION_JSON).content("{}"),
                put("/api/equipment/1").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/equipment-groups?customerId=1"),
                post("/api/equipment-groups").contentType(MediaType.APPLICATION_JSON).content("{}"),
                put("/api/equipment-groups/1/members").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/sales"), post("/api/sales").contentType(MediaType.APPLICATION_JSON).content("{}"),
                get("/api/dashboard"), get("/api/auth/password-reset-requests"),
                post("/api/auth/password-reset-requests/1/token"), get("/api/auth/first-access-accounts"),
                post("/api/auth/first-access-accounts/1/token")
        };

        for (MockHttpServletRequestBuilder request : requests) {
            assertEquals(401, mockMvc.perform(request).andReturn().getResponse().getStatus(),
                    request + " must require authentication");
        }
    }

    @Test
    void userAndAdminFollowExistingRolePolicyAcrossOperations() throws Exception {
        String userToken = createUserToken();
        String adminToken = loginToken("test-operator", "test-only-password");

        AdminOnlyRequest[] adminOnly = {
                new AdminOnlyRequest("POST /api/customers", () -> post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON).content("{}")),
                new AdminOnlyRequest("GET /api/auth/password-reset-requests",
                        () -> get("/api/auth/password-reset-requests")),
                new AdminOnlyRequest("POST /api/auth/password-reset-requests/999999/token",
                        () -> post("/api/auth/password-reset-requests/999999/token")),
                new AdminOnlyRequest("GET /api/auth/first-access-accounts",
                        () -> get("/api/auth/first-access-accounts")),
                new AdminOnlyRequest("POST /api/auth/first-access-accounts/999999/token",
                        () -> post("/api/auth/first-access-accounts/999999/token"))
        };
        for (AdminOnlyRequest adminOnlyRequest : adminOnly) {
            String route = adminOnlyRequest.route();
            assertEquals(403, mockMvc.perform(withToken(adminOnlyRequest.request().get(), userToken))
                            .andReturn().getResponse().getStatus(),
                    route + " must reject USER");
            int adminStatus = mockMvc.perform(withToken(adminOnlyRequest.request().get(), adminToken))
                    .andReturn().getResponse().getStatus();
            assertFalse(adminStatus == 401 || adminStatus == 403,
                    route + " must allow ADMIN; actual status=" + adminStatus);
        }

        MockHttpServletRequestBuilder[] authenticatedOperations = {
                get("/api/customers"), get("/api/extinguishers"), get("/api/extinguishers/999999/history"),
                get("/api/service-orders"), get("/api/equipment"), get("/api/equipment/999999"),
                get("/api/equipment-groups?customerId=999999"), get("/api/sales"), get("/api/dashboard"),
                put("/api/customers/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Não existe\"}"),
                patch("/api/customers/999999/status").contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"),
                delete("/api/customers/999999"),
                post("/api/extinguishers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"X\",\"equipmentType\":\"ABC\",\"capacityKg\":1,\"customerId\":999999}"),
                post("/api/service-orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":999999,\"extinguisherId\":1,\"type\":\"INSPECTION\"}"),
                post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":999999,\"equipmentType\":\"ABC\",\"quantity\":1,\"unitPrice\":1,\"saleDate\":\"2026-01-01\"}")
        };
        for (MockHttpServletRequestBuilder request : authenticatedOperations) {
            int status = mockMvc.perform(withToken(request, userToken)).andReturn().getResponse().getStatus();
            assertFalse(status == 401 || status == 403, request + " should preserve authenticated USER access");
        }
    }

    @Test
    void salesRoutesRemainAvailableAndPersistSalesForAuthenticatedUser() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        long customerId = createCustomer(adminToken, "Sales-" + UUID.randomUUID().toString().substring(0, 8));
        String userToken = createUserToken();

        // Keep the write on the ADMIN fixture: its customer was created by that account; USER reachability is
        // still covered above with the existing authenticated route matrix and the GET assertions below.
        MvcResult created = mockMvc.perform(withToken(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content(("{\"customerId\":%d,\"equipmentType\":\"Hidrante\",\"quantity\":3," +
                                "\"unitPrice\":25.00,\"saleDate\":\"2025-03-04\",\"notes\":\"Teste\"}")
                                .formatted(customerId)), adminToken))
                .andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        assertTrue(created.getResponse().getContentAsString().contains("\"equipmentType\":\"Hidrante\""));

        MvcResult userSales = mockMvc.perform(withToken(get("/api/sales"), userToken)).andReturn();
        assertEquals(200, userSales.getResponse().getStatus(), userSales.getResponse().getContentAsString());
        assertTrue(userSales.getResponse().getContentAsString().contains("\"notes\":\"Teste\""));
        MvcResult adminSales = mockMvc.perform(withToken(get("/api/sales"), adminToken)).andReturn();
        assertEquals(200, adminSales.getResponse().getStatus(), adminSales.getResponse().getContentAsString());
        assertTrue(adminSales.getResponse().getContentAsString().contains("\"equipmentType\":\"Hidrante\""));
    }

    @Test
    void crossCustomerEquipmentAssociationsAreRejectedWithoutCreatingServiceOrder() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        long customerA = createCustomer(adminToken, "A-" + UUID.randomUUID().toString().substring(0, 8));
        long customerB = createCustomer(adminToken, "B-" + UUID.randomUUID().toString().substring(0, 8));
        String userToken = createUserToken();

        MvcResult equipment = mockMvc.perform(withToken(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"H-1\",\"details\":{}}".formatted(customerA)), userToken))
                .andReturn();
        assertEquals(201, equipment.getResponse().getStatus(), equipment.getResponse().getContentAsString());
        long equipmentId = numberField(equipment, "id");

        MvcResult before = mockMvc.perform(withToken(get("/api/service-orders"), userToken)).andReturn();
        assertEquals(200, before.getResponse().getStatus());
        int beforeCount = countField(before.getResponse().getContentAsString(), "customerId");
        String request = "{\"customerId\":%d,\"items\":[{\"equipmentId\":%d,\"activityType\":\"INSPECTION\"}]}"
                .formatted(customerB, equipmentId);
        MvcResult rejected = mockMvc.perform(withToken(post("/api/service-orders")
                        .contentType(MediaType.APPLICATION_JSON).content(request), userToken))
                .andReturn();
        assertEquals(400, rejected.getResponse().getStatus(), rejected.getResponse().getContentAsString());
        assertTrue(rejected.getResponse().getContentAsString().contains("Todos os equipamentos"));
        MvcResult after = mockMvc.perform(withToken(get("/api/service-orders"), userToken)).andReturn();
        assertEquals(200, after.getResponse().getStatus());
        assertEquals(beforeCount, countField(after.getResponse().getContentAsString(), "customerId"),
                "rejected cross-customer request must not persist a partial order");

        MvcResult rejectedGroup = mockMvc.perform(withToken(post("/api/equipment-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"name\":\"Cross\",\"kind\":\"HYDRANT\",\"equipmentIds\":[%d]}"
                                .formatted(customerB, equipmentId)), userToken))
                .andReturn();
        assertEquals(400, rejectedGroup.getResponse().getStatus(), rejectedGroup.getResponse().getContentAsString());
        MvcResult groups = mockMvc.perform(withToken(get("/api/equipment-groups?customerId=%d".formatted(customerB)), userToken))
                .andReturn();
        assertEquals(200, groups.getResponse().getStatus());
        assertEquals(0, countField(groups.getResponse().getContentAsString(), "customerId"),
                "rejected group must not persist cross-customer members");
    }

    @Test
    void protectedCustomerAndFamilyDetailsPropertiesCannotBeMassAssigned() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        long customerId = createCustomer(adminToken, "Property-" + UUID.randomUUID().toString().substring(0, 8));
        String userToken = createUserToken();

        MvcResult inactive = mockMvc.perform(withToken(patch("/api/customers/%d/status".formatted(customerId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"), userToken))
                .andReturn();
        assertEquals(200, inactive.getResponse().getStatus(), inactive.getResponse().getContentAsString());

        MvcResult customerUpdate = mockMvc.perform(withToken(put("/api/customers/%d".formatted(customerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Atualizado\",\"active\":true,\"role\":\"ADMIN\"}"), userToken))
                .andReturn();
        assertEquals(200, customerUpdate.getResponse().getStatus(), customerUpdate.getResponse().getContentAsString());
        assertTrue(customerUpdate.getResponse().getContentAsString().contains("\"active\":false"),
                "unrecognized active field must not reactivate customer");

        long activeCustomerId = createCustomer(adminToken,
                "Details-" + UUID.randomUUID().toString().substring(0, 8));
        for (String family : new String[]{"HYDRANT", "FIRE_HOSE", "VALVE", "FIRE_ALARM_DETECTOR",
                "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL", "EMERGENCY_LIGHT"}) {
            MvcResult unknownDetail = mockMvc.perform(withToken(post("/api/equipment")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"customerId\":%d,\"family\":\"%s\",\"displayLabel\":\"Item\",\"details\":{\"role\":\"ADMIN\"}}"
                                    .formatted(activeCustomerId, family)), userToken))
                    .andReturn();
            assertEquals(400, unknownDetail.getResponse().getStatus(),
                    family + " should reject unknown detail keys: " + unknownDetail.getResponse().getContentAsString());
            assertFalse(unknownDetail.getResponse().getContentAsString().contains("stackTrace"));
            assertFalse(unknownDetail.getResponse().getContentAsString().contains("java.lang."));
        }
    }

    private String createUserToken() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String username = "matrix-" + UUID.randomUUID().toString().substring(0, 10);
        MvcResult created = mockMvc.perform(withToken(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Matrix\",\"username\":\"%s\",\"role\":\"ADMIN\"}"
                                .formatted(username)), adminToken))
                .andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        String firstAccess = stringField(created, "token");
        mockMvc.perform(post("/api/auth/first-access/complete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"%s\",\"password\":\"matrix-password-123\"}".formatted(firstAccess)))
                .andExpect(result -> assertEquals(204, result.getResponse().getStatus()));
        String token = loginToken(username, "matrix-password-123");
        int roleGuard = mockMvc.perform(withToken(get("/api/auth/password-reset-requests"), token))
                .andReturn().getResponse().getStatus();
        assertEquals(403, roleGuard, "unrecognized role in customer payload must not create ADMIN account");
        return token;
    }

    private long createCustomer(String adminToken, String name) throws Exception {
        MvcResult created = mockMvc.perform(withToken(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"%s\",\"username\":\"user-%s\"}".formatted(name, UUID.randomUUID().toString().substring(0, 8))), adminToken))
                .andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        return numberField(created, "id");
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }

    private record AdminOnlyRequest(String route, Supplier<MockHttpServletRequestBuilder> request) {}

    private String loginToken(String username, String password) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andReturn();
        assertEquals(200, login.getResponse().getStatus(), login.getResponse().getContentAsString());
        return stringField(login, "accessToken");
    }

    private String stringField(MvcResult result, String name) throws Exception {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(name) + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"")
                .matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find(), "Missing string field " + name);
        return matcher.group(1);
    }

    private long numberField(MvcResult result, String name) throws Exception {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(name) + "\\\"\\s*:\\s*(\\d+)")
                .matcher(result.getResponse().getContentAsString());
        assertTrue(matcher.find(), "Missing numeric field " + name);
        return Long.parseLong(matcher.group(1));
    }

    private int countField(String json, String name) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(name) + "\\\"\\s*:").matcher(json);
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }
}

