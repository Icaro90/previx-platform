package com.previx.platform.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.UUID;
import java.time.LocalDate;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.previx.platform.extinguisher.application.port.out.AuthenticatedUserPort;

@SpringBootTest
@AutoConfigureMockMvc
class ApiAuthorizationMatrixTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountJpaRepository users;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuthenticatedUserPort authenticatedUsers;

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
                get("/api/dashboard"), get("/api/due-portfolio"), get("/api/auth/password-reset-requests"),
                post("/api/auth/password-reset-requests/1/token"), get("/api/auth/first-access-accounts"),
                post("/api/auth/first-access-accounts/1/token"),
                post("/api/customers/1/access/require-password-change"),
                post("/api/customers/1/access/first-access-token")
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
                new AdminOnlyRequest("POST /api/customers/999999/access/require-password-change",
                        () -> post("/api/customers/999999/access/require-password-change"))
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
        assertFalse(userSales.getResponse().getContentAsString().contains("\"notes\":\"Teste\""),
                "USER must not see another customer's sales");
        MvcResult adminSales = mockMvc.perform(withToken(get("/api/sales"), adminToken)).andReturn();
        assertEquals(200, adminSales.getResponse().getStatus(), adminSales.getResponse().getContentAsString());
        assertTrue(adminSales.getResponse().getContentAsString().contains("\"equipmentType\":\"Hidrante\""));
    }

    @Test
    void crossCustomerEquipmentAssociationsAreRejectedWithoutCreatingServiceOrder() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        TenantUser user = createTenantUser(adminToken, "A-" + UUID.randomUUID().toString().substring(0, 8));
        long customerA = user.customerId();
        long customerB = createCustomer(adminToken, "B-" + UUID.randomUUID().toString().substring(0, 8));
        String userToken = user.token();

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
        assertEquals(404, rejected.getResponse().getStatus(), rejected.getResponse().getContentAsString());
        MvcResult after = mockMvc.perform(withToken(get("/api/service-orders"), userToken)).andReturn();
        assertEquals(200, after.getResponse().getStatus());
        assertEquals(beforeCount, countField(after.getResponse().getContentAsString(), "customerId"),
                "rejected cross-customer request must not persist a partial order");

        MvcResult rejectedGroup = mockMvc.perform(withToken(post("/api/equipment-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"name\":\"Cross\",\"kind\":\"HYDRANT\",\"equipmentIds\":[%d]}"
                                .formatted(customerB, equipmentId)), userToken))
                .andReturn();
        assertEquals(404, rejectedGroup.getResponse().getStatus(), rejectedGroup.getResponse().getContentAsString());
        MvcResult groups = mockMvc.perform(withToken(get("/api/equipment-groups?customerId=%d".formatted(customerB)), userToken))
                .andReturn();
        assertEquals(404, groups.getResponse().getStatus(), groups.getResponse().getContentAsString());
    }

    @Test
    void userTenantCannotReadOrMutateOtherCustomersAndAdminRemainsGlobal() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        TenantUser tenantA = createTenantUser(adminToken, "Tenant-A-" + UUID.randomUUID().toString().substring(0, 8));
        TenantUser tenantB = createTenantUser(adminToken, "Tenant-B-" + UUID.randomUUID().toString().substring(0, 8));

        MvcResult equipmentB = mockMvc.perform(withToken(post("/api/equipment").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"B-PRIVATE\",\"details\":{}}"
                                .formatted(tenantB.customerId())), adminToken)).andReturn();
        assertEquals(201, equipmentB.getResponse().getStatus(), equipmentB.getResponse().getContentAsString());
        long equipmentBId = numberField(equipmentB, "id");
        completeDueItem(adminToken, tenantB.customerId(), equipmentBId, "FAILED", LocalDate.now().plusDays(12));
        completeDueItem(adminToken, tenantB.customerId(), equipmentBId, "NOT_TESTED", null);
        MvcResult extinguisherB = mockMvc.perform(withToken(post("/api/extinguishers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"B-PRIVATE-" + UUID.randomUUID().toString().substring(0, 6)
                                + "\",\"equipmentType\":\"ABC\",\"capacityKg\":6,\"customerId\":"
                                + tenantB.customerId() + ",\"nextInspectionDate\":\""
                                + LocalDate.now().plusDays(10) + "\"}"), adminToken)).andReturn();
        assertEquals(201, extinguisherB.getResponse().getStatus(), extinguisherB.getResponse().getContentAsString());
        long extinguisherBId = numberField(extinguisherB, "id");
        MvcResult duePortfolioA = mockMvc.perform(withToken(get("/api/due-portfolio"), tenantA.token())).andReturn();
        assertEquals(200, duePortfolioA.getResponse().getStatus(), duePortfolioA.getResponse().getContentAsString());
        assertFalse(duePortfolioA.getResponse().getContentAsString().contains("Tenant-B-"),
                "company due portfolio must not include another tenant's explicit dates");
        assertEquals(0, numberField(duePortfolioA, "totalElements"));
        MvcResult crossDueFilter = mockMvc.perform(withToken(get("/api/due-portfolio?customerId=" + tenantB.customerId()),
                tenantA.token())).andReturn();
        assertEquals(200, crossDueFilter.getResponse().getStatus(), crossDueFilter.getResponse().getContentAsString());
        assertEquals(0, numberField(crossDueFilter, "totalElements"));
        MvcResult duePortfolioAdmin = mockMvc.perform(withToken(get("/api/due-portfolio"), adminToken)).andReturn();
        assertEquals(200, duePortfolioAdmin.getResponse().getStatus(), duePortfolioAdmin.getResponse().getContentAsString());
        assertTrue(duePortfolioAdmin.getResponse().getContentAsString().contains("Tenant-B-"),
                "ADMIN due portfolio remains global");
        MvcResult latestNullBlocksPreviousHydrantDate = mockMvc.perform(withToken(
                get("/api/due-portfolio?family=HYDRANT&status=ALL"), adminToken)).andReturn();
        assertEquals(200, latestNullBlocksPreviousHydrantDate.getResponse().getStatus(),
                latestNullBlocksPreviousHydrantDate.getResponse().getContentAsString());
        assertEquals(0, numberField(latestNullBlocksPreviousHydrantDate, "totalElements"),
                "latest completed event without nextDate must not resurrect an older due date");
        MvcResult saleB = mockMvc.perform(withToken(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"equipmentType\":\"B-PRIVATE\",\"quantity\":1,\"unitPrice\":1,\"saleDate\":\"2026-01-01\",\"notes\":\"B-PRIVATE-NOTE\"}"
                                .formatted(tenantB.customerId())), adminToken)).andReturn();
        assertEquals(201, saleB.getResponse().getStatus(), saleB.getResponse().getContentAsString());
        MvcResult groupB = mockMvc.perform(withToken(post("/api/equipment-groups").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"name\":\"B-PRIVATE-GROUP\",\"kind\":\"HYDRANT\",\"equipmentIds\":[%d]}"
                                .formatted(tenantB.customerId(), equipmentBId)), adminToken)).andReturn();
        assertEquals(201, groupB.getResponse().getStatus(), groupB.getResponse().getContentAsString());
        long groupBId = numberField(groupB, "id");
        MvcResult groupA = mockMvc.perform(withToken(post("/api/equipment-groups").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"name\":\"A-GROUP\",\"kind\":\"HYDRANT\",\"equipmentIds\":[]}"
                                .formatted(tenantA.customerId())), tenantA.token())).andReturn();
        assertEquals(201, groupA.getResponse().getStatus(), groupA.getResponse().getContentAsString());
        long groupAId = numberField(groupA, "id");

        MvcResult customersA = mockMvc.perform(withToken(get("/api/customers"), tenantA.token())).andReturn();
        assertEquals(200, customersA.getResponse().getStatus(), customersA.getResponse().getContentAsString());
        assertTrue(customersA.getResponse().getContentAsString().contains("Tenant-A-"));
        assertFalse(customersA.getResponse().getContentAsString().contains("Tenant-B-"));
        assertEquals(404, mockMvc.perform(withToken(get("/api/equipment?customerId=" + tenantB.customerId()), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(get("/api/equipment/" + equipmentBId), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(get("/api/extinguishers?customerId=" + tenantB.customerId()), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(get("/api/extinguishers/" + extinguisherBId + "/history"), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(get("/api/equipment-groups?customerId=" + tenantB.customerId()), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(put("/api/equipment-groups/" + groupBId + "/members")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentIds\":[]}"), tenantA.token()))
                .andReturn().getResponse().getStatus());
        assertEquals(404, mockMvc.perform(withToken(put("/api/equipment-groups/" + groupAId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentIds\":[%d]}".formatted(equipmentBId)), tenantA.token()))
                .andReturn().getResponse().getStatus());
        MvcResult groupsA = mockMvc.perform(withToken(get("/api/equipment-groups?customerId=" + tenantA.customerId()), tenantA.token()))
                .andReturn();
        assertEquals(200, groupsA.getResponse().getStatus(), groupsA.getResponse().getContentAsString());
        assertTrue(groupsA.getResponse().getContentAsString().contains("\"equipmentIds\":[]"),
                "a cross-tenant member attempt must not modify the tenant's group");

        String crossEquipment = "{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"ATTACK\",\"details\":{}}"
                .formatted(tenantB.customerId());
        assertEquals(404, mockMvc.perform(withToken(post("/api/equipment").contentType(MediaType.APPLICATION_JSON)
                        .content(crossEquipment), tenantA.token())).andReturn().getResponse().getStatus());
        String crossSale = "{\"customerId\":%d,\"equipmentType\":\"ATTACK\",\"quantity\":1,\"unitPrice\":1,\"saleDate\":\"2026-01-01\"}"
                .formatted(tenantB.customerId());
        assertEquals(404, mockMvc.perform(withToken(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content(crossSale), tenantA.token())).andReturn().getResponse().getStatus());
        MvcResult salesA = mockMvc.perform(withToken(get("/api/sales"), tenantA.token())).andReturn();
        assertEquals(200, salesA.getResponse().getStatus());
        assertFalse(salesA.getResponse().getContentAsString().contains("B-PRIVATE-NOTE"));
        MvcResult dashboardA = mockMvc.perform(withToken(get("/api/dashboard"), tenantA.token())).andReturn();
        assertEquals(200, dashboardA.getResponse().getStatus(), dashboardA.getResponse().getContentAsString());
        assertFalse(dashboardA.getResponse().getContentAsString().contains("Tenant-B-"));
        assertFalse(dashboardA.getResponse().getContentAsString().contains("B-PRIVATE"));

        MvcResult adminCustomers = mockMvc.perform(withToken(get("/api/customers"), adminToken)).andReturn();
        assertTrue(adminCustomers.getResponse().getContentAsString().contains("Tenant-A-"));
        assertTrue(adminCustomers.getResponse().getContentAsString().contains("Tenant-B-"));
        MvcResult adminEquipment = mockMvc.perform(withToken(get("/api/equipment/" + equipmentBId), adminToken)).andReturn();
        assertEquals(200, adminEquipment.getResponse().getStatus(), adminEquipment.getResponse().getContentAsString());
        assertTrue(adminEquipment.getResponse().getContentAsString().contains("B-PRIVATE"));
    }

    @Test
    void userWithoutCustomerCannotReadGlobalExtinguisherList() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        TenantUser tenant = createTenantUser(adminToken, "Unlinked-" + UUID.randomUUID().toString().substring(0, 8));
        String serial = "UNLINKED-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult extinguisher = mockMvc.perform(withToken(post("/api/extinguishers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"%s\",\"equipmentType\":\"ABC\",\"capacityKg\":6,\"customerId\":%d}"
                                .formatted(serial, tenant.customerId())), adminToken)).andReturn();
        assertEquals(201, extinguisher.getResponse().getStatus(), extinguisher.getResponse().getContentAsString());

        String username = "invite-" + UUID.randomUUID().toString().substring(0, 8);
        String password = "invite-password-123";
        users.save(new UserAccountJpaEntity(username, passwordEncoder.encode(password), "USER"));
        String unlinkedToken = loginToken(username, password);
        MvcResult list = mockMvc.perform(withToken(get("/api/extinguishers"), unlinkedToken)).andReturn();
        assertEquals(200, list.getResponse().getStatus(), list.getResponse().getContentAsString());
        assertEquals("[]", list.getResponse().getContentAsString(), "an unlinked invitation account must see no tenant data");
        assertEquals(404, mockMvc.perform(withToken(get("/api/extinguishers?customerId=" + tenant.customerId()), unlinkedToken))
                .andReturn().getResponse().getStatus());
        assertTrue(mockMvc.perform(withToken(get("/api/extinguishers"), adminToken)).andReturn()
                .getResponse().getContentAsString().contains(serial), "ADMIN retains global extinguisher access");
    }

    @Test
    void protectedCustomerAndFamilyDetailsPropertiesCannotBeMassAssigned() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        TenantUser user = createTenantUser(adminToken, "Property-" + UUID.randomUUID().toString().substring(0, 8));
        long customerId = user.customerId();
        String userToken = user.token();

        MvcResult inactive = mockMvc.perform(withToken(patch("/api/customers/%d/status".formatted(customerId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"), userToken))
                .andReturn();
        assertEquals(200, inactive.getResponse().getStatus(), inactive.getResponse().getContentAsString());

        MvcResult customerUpdate = mockMvc.perform(withToken(put("/api/customers/%d".formatted(customerId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Atualizado\",\"active\":true,\"role\":\"ADMIN\"}"), adminToken))
                .andReturn();
        assertEquals(200, customerUpdate.getResponse().getStatus(), customerUpdate.getResponse().getContentAsString());
        assertTrue(customerUpdate.getResponse().getContentAsString().contains("\"active\":false"),
                "unrecognized active field must not reactivate customer");

        TenantUser detailsUser = createTenantUser(adminToken,
                "Details-" + UUID.randomUUID().toString().substring(0, 8));
        long activeCustomerId = detailsUser.customerId();
        for (String family : new String[]{"HYDRANT", "FIRE_HOSE", "VALVE", "FIRE_ALARM_DETECTOR",
                "FIRE_ALARM_SENSOR", "FIRE_ALARM_PANEL", "EMERGENCY_LIGHT"}) {
            MvcResult unknownDetail = mockMvc.perform(withToken(post("/api/equipment")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"customerId\":%d,\"family\":\"%s\",\"displayLabel\":\"Item\",\"details\":{\"role\":\"ADMIN\"}}"
                                    .formatted(activeCustomerId, family)), detailsUser.token()))
                    .andReturn();
            assertEquals(400, unknownDetail.getResponse().getStatus(),
                    family + " should reject unknown detail keys: " + unknownDetail.getResponse().getContentAsString());
            assertFalse(unknownDetail.getResponse().getContentAsString().contains("stackTrace"));
            assertFalse(unknownDetail.getResponse().getContentAsString().contains("java.lang."));
        }
    }

    private String createUserToken() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        return createTenantUser(adminToken, "Matrix-" + UUID.randomUUID().toString().substring(0, 8)).token();
    }

    private void completeDueItem(String adminToken, long customerId, long equipmentId,
                                 String outcome, LocalDate nextDate) throws Exception {
        MvcResult created = mockMvc.perform(withToken(post("/api/service-orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"items\":[{\"equipmentId\":%d,\"activityType\":\"INSPECTION\"}]}"
                                .formatted(customerId, equipmentId)), adminToken)).andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        long orderId = numberField(created, "id");
        String nextDateJson = nextDate == null ? "" : ",\"nextDate\":\"" + nextDate + "\"";
        MvcResult completed = mockMvc.perform(withToken(post("/api/service-orders/%d/complete".formatted(orderId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"result\":\"test result\",\"completedAt\":\"" + LocalDate.now()
                                + "\",\"outcome\":\"" + outcome + "\"" + nextDateJson + "}"), adminToken))
                .andReturn();
        assertEquals(200, completed.getResponse().getStatus(), completed.getResponse().getContentAsString());
    }

    private TenantUser createTenantUser(String adminToken, String companyName) throws Exception {
        String username = "tenant-" + UUID.randomUUID().toString().substring(0, 10);
        MvcResult created = mockMvc.perform(withToken(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"%s\",\"username\":\"%s\",\"role\":\"ADMIN\"}"
                                .formatted(companyName, username)), adminToken))
                .andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        long customerId = numberField(created, "id");
        String initialPassword = "matrix-password-123";
        mockMvc.perform(post("/api/auth/first-access/complete").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, initialPassword)))
                .andExpect(result -> assertEquals(204, result.getResponse().getStatus()));
        var provisioned = users.findByUsernameNormalizedWithCustomer(username.toLowerCase(java.util.Locale.ROOT)).orElseThrow();
        assertFalse(provisioned.isFirstAccessPending(), "first access should activate the provisioned account");
        assertTrue(passwordEncoder.matches(initialPassword, provisioned.getPasswordHash()), "first access should persist the new password hash");
        assertEquals(customerId, provisioned.getCustomer().getId(), "provisioned login should belong to the created customer");
        assertTrue(provisioned.getCustomer().isActive(), "new customer should be active for login");
        assertTrue(authenticatedUsers.authenticate(username, initialPassword).isPresent(), "authentication adapter should accept the persisted first-access credentials");
        String token = loginToken(username, initialPassword);
        int roleGuard = mockMvc.perform(withToken(post("/api/customers/%d/access/require-password-change".formatted(customerId)), token))
                .andReturn().getResponse().getStatus();
        assertEquals(403, roleGuard, "unrecognized role in customer payload must not create ADMIN account");
        return new TenantUser(token, customerId);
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
    private record TenantUser(String token, long customerId) {}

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

