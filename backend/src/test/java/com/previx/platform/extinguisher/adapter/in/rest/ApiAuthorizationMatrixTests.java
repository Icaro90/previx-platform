package com.previx.platform.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.mock.web.MockMultipartFile;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.UserAccountJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.UserAccountJpaRepository;
import com.previx.platform.extinguisher.adapter.out.persistence.repository.ServiceProviderJpaRepository;
import com.previx.platform.extinguisher.evidence.adapter.out.persistence.ServiceOrderEvidenceJpaEntity;
import com.previx.platform.extinguisher.evidence.adapter.out.persistence.ServiceOrderEvidenceJpaRepository;
import com.previx.platform.extinguisher.evidence.domain.EvidenceMetadata;
import com.previx.platform.extinguisher.evidence.domain.EvidenceType;
import com.previx.platform.extinguisher.application.port.out.AuthenticatedUserPort;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(properties = {
        "app.auth.username=test-operator",
        "app.auth.password=test-only-password",
        "app.auth.jwt-secret=test-only-jwt-secret-not-for-production-32-bytes",
        "app.auth.expiration-seconds=1800"
})
@AutoConfigureMockMvc
class ApiAuthorizationMatrixTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountJpaRepository users;
    @Autowired private ServiceProviderJpaRepository providers;
    @Autowired private ServiceOrderEvidenceJpaRepository evidence;
    @Autowired private JdbcTemplate jdbc;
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
        var provider = users.findByUsernameNormalizedWithCustomer("test-operator").orElseThrow().getProvider();
        users.save(new UserAccountJpaEntity(username, passwordEncoder.encode(password), "USER", provider));
        String unlinkedToken = loginToken(username, password);
        MvcResult list = mockMvc.perform(withToken(get("/api/extinguishers"), unlinkedToken)).andReturn();
        assertEquals(200, list.getResponse().getStatus(), list.getResponse().getContentAsString());
        assertEquals("[]", list.getResponse().getContentAsString(), "an unlinked invitation account must see no tenant data");
        assertEquals(404, mockMvc.perform(withToken(get("/api/extinguishers?customerId=" + tenant.customerId()), unlinkedToken))
                .andReturn().getResponse().getStatus());
        assertTrue(mockMvc.perform(withToken(get("/api/extinguishers"), adminToken)).andReturn()
                .getResponse().getContentAsString().contains(serial), "ADMIN retains provider-scoped extinguisher access");
    }

    @Test
    void adminsAndUsersCannotCrossServiceProviderBoundaries() throws Exception {
        String firstAdminToken = loginToken("test-operator", "test-only-password");
        String firstCustomerMarker = "FirstProviderCustomer-" + UUID.randomUUID().toString().substring(0, 8);
        long firstCustomerId = createCustomer(firstAdminToken, firstCustomerMarker);
        String firstEquipmentMarker = "FIRST-PROVIDER-EQUIPMENT-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult firstEquipment = mockMvc.perform(withToken(post("/api/equipment").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"%s\",\"details\":{}}"
                                .formatted(firstCustomerId, firstEquipmentMarker)), firstAdminToken)).andReturn();
        assertEquals(201, firstEquipment.getResponse().getStatus(), firstEquipment.getResponse().getContentAsString());
        long firstEquipmentId = numberField(firstEquipment, "id");
        MvcResult firstOrder = mockMvc.perform(withToken(post("/api/service-orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"items\":[{\"equipmentId\":%d,\"activityType\":\"INSPECTION\"}]}"
                                .formatted(firstCustomerId, firstEquipmentId)), firstAdminToken)).andReturn();
        assertEquals(201, firstOrder.getResponse().getStatus(), firstOrder.getResponse().getContentAsString());
        long firstOrderId = numberField(firstOrder, "id");
        long firstOrderItemId = jdbc.queryForObject(
                "SELECT id FROM service_order_items WHERE service_order_id = ? ORDER BY id LIMIT 1", Long.class, firstOrderId);
        String firstSaleMarker = "FIRST-PROVIDER-SALE-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult firstSale = mockMvc.perform(withToken(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"equipmentType\":\"HYDRANT\",\"quantity\":1,\"unitPrice\":123.45,\"saleDate\":\"2026-01-01\",\"notes\":\"%s\"}"
                                .formatted(firstCustomerId, firstSaleMarker)), firstAdminToken)).andReturn();
        assertEquals(201, firstSale.getResponse().getStatus(), firstSale.getResponse().getContentAsString());
        String secondProviderName = "Provider-" + UUID.randomUUID();
        jdbc.update("INSERT INTO service_providers(name) VALUES (?)", secondProviderName);
        long secondProviderId = jdbc.queryForObject("SELECT id FROM service_providers WHERE name = ?", Long.class, secondProviderName);
        String secondAdminUsername = "provider-admin-" + UUID.randomUUID().toString().substring(0, 8);
        String secondAdminPassword = "provider-admin-password";
        users.saveAndFlush(new UserAccountJpaEntity(secondAdminUsername, passwordEncoder.encode(secondAdminPassword), "ADMIN",
                providers.getReferenceById(secondProviderId)));
        String secondAdminToken = loginToken(secondAdminUsername, secondAdminPassword);

        String secondCustomerMarker = "SecondProviderCustomer-" + UUID.randomUUID().toString().substring(0, 8);
        long secondCustomerId = createCustomer(secondAdminToken, secondCustomerMarker);
        MvcResult secondEquipment = mockMvc.perform(withToken(post("/api/equipment").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"SECOND-PROVIDER-EQUIPMENT\",\"details\":{}}"
                                .formatted(secondCustomerId)), secondAdminToken)).andReturn();
        assertEquals(201, secondEquipment.getResponse().getStatus(), secondEquipment.getResponse().getContentAsString());
        long secondEquipmentId = numberField(secondEquipment, "id");

        MvcResult firstProviderCustomers = mockMvc.perform(withToken(get("/api/customers"), firstAdminToken)).andReturn();
        assertEquals(200, firstProviderCustomers.getResponse().getStatus(), firstProviderCustomers.getResponse().getContentAsString());
        assertFalse(firstProviderCustomers.getResponse().getContentAsString().contains(secondCustomerMarker));
        assertEquals(404, mockMvc.perform(withToken(get("/api/equipment/" + secondEquipmentId), firstAdminToken))
                .andReturn().getResponse().getStatus());

        MvcResult secondProviderCustomers = mockMvc.perform(withToken(get("/api/customers"), secondAdminToken)).andReturn();
        assertEquals(200, secondProviderCustomers.getResponse().getStatus(), secondProviderCustomers.getResponse().getContentAsString());
        assertTrue(secondProviderCustomers.getResponse().getContentAsString().contains(secondCustomerMarker));
        assertFalse(secondProviderCustomers.getResponse().getContentAsString().contains(firstCustomerMarker));
        assertEquals(200, mockMvc.perform(withToken(get("/api/equipment/" + secondEquipmentId), secondAdminToken))
                .andReturn().getResponse().getStatus());

        TenantUser secondProviderUser = createTenantUser(secondAdminToken, "SecondProviderUser-" + UUID.randomUUID().toString().substring(0, 8));
        assertTrue(users.findAllByProvider_IdAndCustomer_IdIsNotNullOrderByUsernameNormalizedAsc(secondProviderId)
                .stream().anyMatch(account -> account.getCustomer().getId().equals(secondProviderUser.customerId())
                        && account.getProvider().getId().equals(secondProviderId)));
        assertEquals(secondProviderId, jdbc.queryForObject("SELECT provider_id FROM customers WHERE id = ?", Long.class,
                secondProviderUser.customerId()));

        MvcResult secondUserCustomers = mockMvc.perform(withToken(get("/api/customers"), secondProviderUser.token())).andReturn();
        assertEquals(200, secondUserCustomers.getResponse().getStatus(), secondUserCustomers.getResponse().getContentAsString());
        assertFalse(secondUserCustomers.getResponse().getContentAsString().contains(firstCustomerMarker),
                "a USER in another provider must not see the legacy provider's customer list");
        assertEquals(404, mockMvc.perform(withToken(get("/api/equipment?customerId=" + firstCustomerId), secondProviderUser.token()))
                .andReturn().getResponse().getStatus(), "customerId from another provider must be rejected");
        MvcResult hiddenEquipment = mockMvc.perform(withToken(get("/api/equipment/" + firstEquipmentId), secondProviderUser.token()))
                .andReturn();
        assertEquals(404, hiddenEquipment.getResponse().getStatus(), hiddenEquipment.getResponse().getContentAsString());
        assertFalse(hiddenEquipment.getResponse().getContentAsString().contains(firstEquipmentMarker));

        MvcResult equipmentMutation = mockMvc.perform(withToken(put("/api/equipment/" + firstEquipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"family\":\"HYDRANT\",\"displayLabel\":\"CROSS-TENANT-UPDATE\",\"details\":{}}"
                                .formatted(firstCustomerId)), secondProviderUser.token())).andReturn();
        assertEquals(404, equipmentMutation.getResponse().getStatus(), equipmentMutation.getResponse().getContentAsString());
        MvcResult hiddenOrders = mockMvc.perform(withToken(get("/api/service-orders"), secondProviderUser.token())).andReturn();
        assertEquals(200, hiddenOrders.getResponse().getStatus(), hiddenOrders.getResponse().getContentAsString());
        assertFalse(hiddenOrders.getResponse().getContentAsString().contains(firstEquipmentMarker));
        MvcResult orderMutation = mockMvc.perform(withToken(post("/api/service-orders/%d/complete".formatted(firstOrderId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"result\":\"cross tenant\",\"completedAt\":\"2026-01-01\"}"), secondProviderUser.token()))
                .andReturn();
        assertEquals(404, orderMutation.getResponse().getStatus(), orderMutation.getResponse().getContentAsString());
        MvcResult customerMutation = mockMvc.perform(withToken(patch("/api/customers/%d/status".formatted(firstCustomerId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"), secondProviderUser.token()))
                .andReturn();
        assertEquals(404, customerMutation.getResponse().getStatus(), customerMutation.getResponse().getContentAsString());

        MvcResult hiddenSales = mockMvc.perform(withToken(get("/api/sales"), secondProviderUser.token())).andReturn();
        assertEquals(200, hiddenSales.getResponse().getStatus(), hiddenSales.getResponse().getContentAsString());
        assertFalse(hiddenSales.getResponse().getContentAsString().contains(firstSaleMarker),
                "a USER in another provider must not see the legacy provider's sales");
        String deniedSaleMarker = "CROSS-PROVIDER-SALE-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult deniedSale = mockMvc.perform(withToken(post("/api/sales").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":%d,\"equipmentType\":\"HYDRANT\",\"quantity\":1,\"unitPrice\":1,\"saleDate\":\"2026-01-01\",\"notes\":\"%s\"}"
                                .formatted(firstCustomerId, deniedSaleMarker)), secondProviderUser.token())).andReturn();
        assertEquals(404, deniedSale.getResponse().getStatus(), deniedSale.getResponse().getContentAsString());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM sales WHERE notes = ?", Integer.class, deniedSaleMarker),
                "a denied cross-provider sale must not be persisted");

        String evidenceRoute = "/api/service-orders/%d/items/%d/evidences".formatted(firstOrderId, firstOrderItemId);
        String evidenceMarker = "FIRST-PROVIDER-EVIDENCE-" + UUID.randomUUID().toString().substring(0, 8);
        String evidenceStorageKey = UUID.randomUUID().toString();
        evidence.saveAndFlush(new ServiceOrderEvidenceJpaEntity(new EvidenceMetadata(null,
                firstOrderItemId, "test-operator", java.time.Instant.now(), evidenceMarker, EvidenceType.PDF,
                32, evidenceMarker + ".pdf", evidenceStorageKey)));
        long persistedEvidenceId = jdbc.queryForObject("SELECT id FROM service_order_item_evidence WHERE storage_key = ?",
                Long.class, evidenceStorageKey);
        MvcResult evidenceCapability = mockMvc.perform(withToken(get(evidenceRoute + "/capability"), secondProviderUser.token())).andReturn();
        assertEquals(404, evidenceCapability.getResponse().getStatus(), evidenceCapability.getResponse().getContentAsString());
        assertFalse(evidenceCapability.getResponse().getContentAsString().contains("uploadAvailable"));
        MvcResult evidenceList = mockMvc.perform(withToken(get(evidenceRoute), secondProviderUser.token())).andReturn();
        assertEquals(404, evidenceList.getResponse().getStatus(), evidenceList.getResponse().getContentAsString());
        assertFalse(evidenceList.getResponse().getContentAsString().contains(evidenceMarker));
        MockMultipartFile foreignEvidence = new MockMultipartFile("file", "foreign.pdf", "application/pdf",
                "%PDF-1.4\nforeign tenant content".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult evidenceUpload = mockMvc.perform(multipart(evidenceRoute).file(foreignEvidence)
                        .param("description", "cross-provider upload")
                        .header("Authorization", "Bearer " + secondProviderUser.token())).andReturn();
        assertEquals(404, evidenceUpload.getResponse().getStatus(), evidenceUpload.getResponse().getContentAsString());
        assertFalse(evidenceUpload.getResponse().getContentAsString().contains("foreign.pdf"));
        MvcResult evidenceContent = mockMvc.perform(withToken(get(evidenceRoute + "/" + persistedEvidenceId + "/content"), secondProviderUser.token()))
                .andReturn();
        assertEquals(404, evidenceContent.getResponse().getStatus(), evidenceContent.getResponse().getContentAsString());
        assertFalse(evidenceContent.getResponse().getContentAsString().contains("foreign tenant content"));
    }

    @Test
    void importPreviewAndConfirmAreAdminOnlyTenantScopedAndIdempotent() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String userToken = createUserToken();
        String marker = "Imported-Customer-" + UUID.randomUUID().toString().substring(0, 8);
        byte[] csv = ("Empresa,document,contactName,phone,email,address\n" + marker + ",,Contact,,,\n")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        MockMultipartFile part = new MockMultipartFile("customers", "customers.csv", "text/csv", csv);
        MvcResult denied = mockMvc.perform(multipart("/api/imports/preview").file(part)
                        .header("Authorization", "Bearer " + userToken)).andReturn();
        assertEquals(403, denied.getResponse().getStatus(), denied.getResponse().getContentAsString());

        MvcResult preview = mockMvc.perform(multipart("/api/imports/preview").file(part)
                        .param("mapping", "{\"customers\":{\"companyName\":\"Empresa\"}}")
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, preview.getResponse().getStatus(), preview.getResponse().getContentAsString());
        String batchId = stringField(preview, "batchId");
        assertTrue(preview.getResponse().getContentAsString().contains("valid"));
        MvcResult result = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
        assertEquals(200, result.getResponse().getStatus(), result.getResponse().getContentAsString());
        assertTrue(result.getResponse().getContentAsString().contains("imported"));
        Long providerId = users.findByUsernameNormalizedWithCustomer("test-operator").orElseThrow().getProvider().getId();
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, marker, providerId));
        MvcResult repeated = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
        assertEquals(200, repeated.getResponse().getStatus(), repeated.getResponse().getContentAsString());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, marker, providerId), "retrying a completed batch must not duplicate imported rows");
        MvcResult xlsxTemplate = mockMvc.perform(withToken(get("/api/imports/templates/customers"), adminToken)).andReturn();
        assertEquals(200, xlsxTemplate.getResponse().getStatus());
        assertTrue(xlsxTemplate.getResponse().getContentAsByteArray().length > 100);
        assertTrue(xlsxTemplate.getResponse().getContentType().contains("spreadsheetml"));
    }

    @Test
    void importRejectsEveryExactDuplicateAndKeepsValidRowsWhenOtherRowsFail() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String prefix = "Import-Isolation-" + UUID.randomUUID().toString().substring(0, 8);
        String duplicateName = prefix + "-duplicate";
        String exceedsDatabaseColumn = "X".repeat(181);
        String firstValid = prefix + "-valid-1";
        String lastValid = prefix + "-valid-2";
        String csv = "companyName,document\n" + firstValid + ",\n" + duplicateName + ",\n"
                + duplicateName + ",\n" + exceedsDatabaseColumn + ",\n" + lastValid + ",\n";
        MockMultipartFile part = new MockMultipartFile("customers", "customers.csv", "text/csv",
                csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult preview = mockMvc.perform(multipart("/api/imports/preview").file(part)
                        .param("mapping", "{\"customers\":{\"companyName\":\"companyName\"}}")
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, preview.getResponse().getStatus(), preview.getResponse().getContentAsString());
        String body = preview.getResponse().getContentAsString();
        assertEquals(2, body.split("Registro duplicado dentro do arquivo", -1).length - 1,
                "both members of an exact duplicate set must be rejected in preview");
        String batchId = stringField(preview, "batchId");
        MvcResult result = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
        assertEquals(200, result.getResponse().getStatus(), result.getResponse().getContentAsString());
        Long providerId = users.findByUsernameNormalizedWithCustomer("test-operator").orElseThrow().getProvider().getId();
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, firstValid, providerId));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, duplicateName, providerId));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, lastValid, providerId), "a database write failure must not prevent valid rows from committing");
        MvcResult retry = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
        assertEquals(200, retry.getResponse().getStatus(), retry.getResponse().getContentAsString());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM customers WHERE company_name = ? AND provider_id = ?",
                Integer.class, firstValid, providerId), "retry must return stored result without duplicating rows");
    }

    @Test
    void importPreviewAcceptsFilesLargerThanOneMegabyteWithinConfiguredLimit() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String padding = "x".repeat(1_100_000);
        byte[] csv = ("companyName,unused\nLarge-file-preview," + padding + "\n")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        MockMultipartFile part = new MockMultipartFile("customers", "large.csv", "text/csv", csv);
        MvcResult response = mockMvc.perform(multipart("/api/imports/preview").file(part)
                        .param("mapping", "{\"customers\":{\"companyName\":\"companyName\"}}")
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, response.getResponse().getStatus(), response.getResponse().getContentAsString());
        assertTrue(response.getResponse().getContentAsString().contains("Large-file-preview"));
    }

    @Test
    void invalidSalesValuesRemainInPreviewConfirmationAndErrorReport() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String csv = "customerDocument,equipmentType,quantity,unitPrice,saleDate\n"
                + "04252011000110,EXTINGUISHER,,10.00,2026-12-20\n"
                + "04252011000110,EXTINGUISHER,2,not-a-price,2026-12-20\n";
        MockMultipartFile part = new MockMultipartFile("sales", "sales.csv", "text/csv",
                csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult preview = mockMvc.perform(multipart("/api/imports/preview").file(part)
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, preview.getResponse().getStatus(), preview.getResponse().getContentAsString());
        String batchId = stringField(preview, "batchId");
        assertTrue(preview.getResponse().getContentAsString().contains("Formato ou valor inválido."));
        MvcResult report = mockMvc.perform(withToken(get("/api/imports/" + batchId + "/report"), adminToken)).andReturn();
        assertEquals(200, report.getResponse().getStatus(), report.getResponse().getContentAsString());
        assertTrue(report.getResponse().getContentAsString().contains("\"sales\",2,"));
        assertTrue(report.getResponse().getContentAsString().contains("\"sales\",3,"));
        MvcResult confirmed = mockMvc.perform(withToken(post("/api/imports/" + batchId + "/confirm"), adminToken)).andReturn();
        assertEquals(200, confirmed.getResponse().getStatus(), confirmed.getResponse().getContentAsString());
        assertTrue(confirmed.getResponse().getContentAsString().contains("Campo obrigatório ausente: quantity"));
        assertTrue(confirmed.getResponse().getContentAsString().contains("Formato ou valor inválido."));
    }

    @Test
    void importCanonicalizesCnpjForFileAndPersistedDuplicateDetection() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String name = "Import-CNPJ-" + UUID.randomUUID().toString().substring(0, 8);
        String username = "import-cnpj-" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult created = mockMvc.perform(withToken(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"%s\",\"document\":\"04.252.011/0001-10\",\"username\":\"%s\"}"
                                .formatted(name, username)), adminToken)).andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());

        MockMultipartFile persistedMatch = new MockMultipartFile("customers", "persisted.csv", "text/csv",
                ("companyName,document\nDifferent-Name,04252011000110\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult existing = mockMvc.perform(multipart("/api/imports/preview").file(persistedMatch)
                        .param("mapping", "{\"customers\":{\"companyName\":\"companyName\",\"document\":\"document\"}}")
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, existing.getResponse().getStatus(), existing.getResponse().getContentAsString());
        assertTrue(existing.getResponse().getContentAsString().contains("Registro possivelmente duplicado"),
                "formatting differences must match the canonical persisted CNPJ");

        MockMultipartFile withinFile = new MockMultipartFile("customers", "duplicates.csv", "text/csv",
                ("companyName,document\nFirst-Name,04.252.011/0001-10\nSecond-Name,04252011000110\n")
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult duplicates = mockMvc.perform(multipart("/api/imports/preview").file(withinFile)
                        .param("mapping", "{\"customers\":{\"companyName\":\"companyName\",\"document\":\"document\"}}")
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, duplicates.getResponse().getStatus(), duplicates.getResponse().getContentAsString());
        assertEquals(2, duplicates.getResponse().getContentAsString()
                        .split("Registro duplicado dentro do arquivo", -1).length - 1,
                "formatted and unformatted representations of one CNPJ must reject both file rows");
    }

    @Test
    void importResolvesEquipmentOrdersAndSalesByFormattedCnpj() throws Exception {
        String adminToken = loginToken("test-operator", "test-only-password");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String companyName = "Import-CNPJ-Chain-" + suffix;
        String username = "import-chain-" + suffix;
        MvcResult created = mockMvc.perform(withToken(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"%s\",\"document\":\"04252011000110\",\"username\":\"%s\"}"
                                .formatted(companyName, username)), adminToken)).andReturn();
        assertEquals(201, created.getResponse().getStatus(), created.getResponse().getContentAsString());
        String formattedDocument = "04.252.011/0001-10";
        String equipmentLabel = "Import-CNPJ-Equipment-" + suffix;

        MockMultipartFile equipment = new MockMultipartFile("equipment", "equipment.csv", "text/csv",
                ("customerDocument,family,displayLabel,locationDescription\n" + formattedDocument
                        + ",HYDRANT," + equipmentLabel + ",Hall\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult equipmentPreview = mockMvc.perform(multipart("/api/imports/preview").file(equipment)
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, equipmentPreview.getResponse().getStatus(), equipmentPreview.getResponse().getContentAsString());
        MvcResult equipmentResult = mockMvc.perform(withToken(post("/api/imports/" + stringField(equipmentPreview, "batchId") + "/confirm"), adminToken)).andReturn();
        assertEquals(200, equipmentResult.getResponse().getStatus(), equipmentResult.getResponse().getContentAsString());
        assertTrue(equipmentResult.getResponse().getContentAsString().contains("imported"), equipmentResult.getResponse().getContentAsString());

        MockMultipartFile serviceOrder = new MockMultipartFile("service-orders", "service-orders.csv", "text/csv",
                ("customerDocument,equipmentLabel,type,scheduledDate,activityType\n" + formattedDocument + ","
                        + equipmentLabel + ",INSPECTION,2027-01-30,INSPECTION\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult orderPreview = mockMvc.perform(multipart("/api/imports/preview").file(serviceOrder)
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, orderPreview.getResponse().getStatus(), orderPreview.getResponse().getContentAsString());
        MvcResult orderResult = mockMvc.perform(withToken(post("/api/imports/" + stringField(orderPreview, "batchId") + "/confirm"), adminToken)).andReturn();
        assertEquals(200, orderResult.getResponse().getStatus(), orderResult.getResponse().getContentAsString());
        assertTrue(orderResult.getResponse().getContentAsString().contains("imported"), orderResult.getResponse().getContentAsString());

        MockMultipartFile sale = new MockMultipartFile("sales", "sales.csv", "text/csv",
                ("customerDocument,equipmentType,quantity,unitPrice,saleDate\n" + formattedDocument
                        + ",HYDRANT,2,125.50,2026-12-29\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        MvcResult salePreview = mockMvc.perform(multipart("/api/imports/preview").file(sale)
                        .header("Authorization", "Bearer " + adminToken)).andReturn();
        assertEquals(200, salePreview.getResponse().getStatus(), salePreview.getResponse().getContentAsString());
        MvcResult saleResult = mockMvc.perform(withToken(post("/api/imports/" + stringField(salePreview, "batchId") + "/confirm"), adminToken)).andReturn();
        assertEquals(200, saleResult.getResponse().getStatus(), saleResult.getResponse().getContentAsString());
        assertTrue(saleResult.getResponse().getContentAsString().contains("imported"), saleResult.getResponse().getContentAsString());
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
        if (username.equals("test-operator")) {
            var bootstrap = users.findByUsernameNormalizedWithCustomer("test-operator").orElse(null);
            assertTrue(bootstrap != null, "bootstrap ADMIN row must be initialized before tests");
            assertEquals("ADMIN", bootstrap.getRole());
            assertTrue(passwordEncoder.matches(password, bootstrap.getPasswordHash()), "configured password must be persisted");
        }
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

