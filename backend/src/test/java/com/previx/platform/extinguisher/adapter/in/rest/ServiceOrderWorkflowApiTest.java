package com.previx.platform.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import com.previx.platform.extinguisher.adapter.out.persistence.ServiceOrderJpaAdapter;
import com.previx.platform.extinguisher.domain.ServiceOrder;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest(properties = {
        "app.auth.username=test-operator",
        "app.auth.password=test-only-password",
        "app.auth.jwt-secret=test-only-jwt-secret-not-for-production-32-bytes",
        "app.auth.expiration-seconds=3600"
})
@AutoConfigureMockMvc
class ServiceOrderWorkflowApiTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockitoSpyBean private ServiceOrderJpaAdapter serviceOrderStore;

    @Test
    void persistsMixedPerItemWorkflowAndKeepsTechnicalOutcomeSeparate() throws Exception {
        String token = loginToken();
        long customerId = createCustomer(token);
        String foreignTenantToken = createTenantUserToken(token);
        long fieldEquipmentId = createExtinguisher(token, customerId, "FIELD");
        long workshopEquipmentId = createExtinguisher(token, customerId, "SHOP");

        JsonNode created = body(mockMvc.perform(withToken(post("/api/service-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":%d,"items":[
                                  {"equipmentId":%d,"activityType":"INSPECTION","executionMode":"FIELD"},
                                  {"equipmentId":%d,"activityType":"INSPECTION","executionMode":"WORKSHOP"}]}
                                """.formatted(customerId, fieldEquipmentId, workshopEquipmentId)), token)).andReturn());
        assertEquals("OPEN", created.path("status").asText());
        JsonNode field = created.path("items").get(0);
        JsonNode workshop = created.path("items").get(1);
        assertEquals("FIELD", field.path("executionMode").asText());
        assertEquals("SCHEDULED", field.path("workflowStage").asText());
        assertEquals("WORKSHOP", workshop.path("executionMode").asText());
        assertEquals("AWAITING_COLLECTION", workshop.path("workflowStage").asText());
        long orderId = created.path("id").asLong();
        long fieldItemId = field.path("id").asLong();
        long workshopItemId = workshop.path("id").asLong();

        assertEquals(404, transition(foreignTenantToken, orderId, fieldItemId, "IN_PROGRESS", null, null)
                .getResponse().getStatus(), "An item from another tenant must not be exposed.");

        assertEquals(409, transition(token, orderId, fieldItemId, "COLLECTED", "Responsible", null)
                .getResponse().getStatus());
        assertEquals(400, transition(token, orderId, workshopItemId, "COLLECTED", null, null)
                .getResponse().getStatus());

        assertEquals(200, transition(token, orderId, fieldItemId, "IN_PROGRESS", null, null).getResponse().getStatus());
        completeItem(token, orderId, fieldItemId, "FAILED");
        MvcResult fieldCompletedResult = transition(token, orderId, fieldItemId, "FIELD_COMPLETED", null, "serviço registrado");
        assertEquals(200, fieldCompletedResult.getResponse().getStatus(), fieldCompletedResult.getResponse().getContentAsString());
        JsonNode fieldCompleted = body(fieldCompletedResult);
        assertEquals("FAILED", fieldCompleted.path("items").get(0).path("outcome").asText());
        assertEquals("FIELD_COMPLETED", fieldCompleted.path("items").get(0).path("workflowStage").asText());
        assertEquals("OPEN", fieldCompleted.path("status").asText(), "Workshop item still awaits delivery.");
        assertEquals("test-operator", fieldCompleted.path("items").get(0).path("workflowHistory").get(0).path("actor").asText());

        assertEquals(200, transition(token, orderId, workshopItemId, "COLLECTED", "Alex", null).getResponse().getStatus());
        assertEquals(200, transition(token, orderId, workshopItemId, "IN_WORKSHOP", null, null).getResponse().getStatus());
        completeItem(token, orderId, workshopItemId, "APPROVED");
        assertEquals(200, transition(token, orderId, workshopItemId, "READY_FOR_DELIVERY", null, null).getResponse().getStatus());
        MvcResult deliveredResult = transition(token, orderId, workshopItemId, "DELIVERED", "Sam", "recebido");
        assertEquals(200, deliveredResult.getResponse().getStatus(), deliveredResult.getResponse().getContentAsString());
        JsonNode delivered = body(deliveredResult);
        assertEquals("COMPLETED", delivered.path("status").asText());
        JsonNode deliveryEvent = delivered.path("items").get(1).path("workflowHistory").get(3);
        assertEquals("Sam", deliveryEvent.path("responsibleName").asText());
        assertEquals("DELIVERED", deliveryEvent.path("toStage").asText());
        assertTrue(deliveryEvent.path("occurredAt").asText().endsWith("Z"));

        JsonNode rereadOrders = body(mockMvc.perform(withToken(get("/api/service-orders"), token)).andReturn());
        JsonNode reread = null;
        for (JsonNode item : rereadOrders) if (item.path("id").asLong() == orderId) reread = item;
        assertTrue(reread != null, "Workflow order must remain visible after persistence reload.");
        assertEquals("COMPLETED", reread.path("status").asText());
        assertEquals("DELIVERED", reread.path("items").get(1).path("workflowStage").asText());
        assertEquals(4, reread.path("items").get(1).path("workflowHistory").size());

        JsonNode legacyOrder = body(mockMvc.perform(withToken(post("/api/service-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customerId + ",\"items\":[{\"equipmentId\":"
                                + fieldEquipmentId + ",\"activityType\":\"INSPECTION\"}]}"), token)).andReturn());
        assertNull(legacyOrder.path("items").get(0).path("executionMode").textValue());
        assertEquals(409, transition(token, legacyOrder.path("id").asLong(),
                legacyOrder.path("items").get(0).path("id").asLong(), "IN_PROGRESS", null, null)
                .getResponse().getStatus(), "Legacy rows must not receive an implicit workflow.");
    }

    @Test
    void concurrentTransitionsOnSameItemAllowOneAndRejectStaleCompetitor() throws Exception {
        String token = loginToken();
        long customerId = createCustomer(token);
        long equipmentId = createExtinguisher(token, customerId, "RACE");
        JsonNode created = body(mockMvc.perform(withToken(post("/api/service-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customerId + ",\"items\":[{\"equipmentId\":"
                                + equipmentId + ",\"activityType\":\"INSPECTION\",\"executionMode\":\"FIELD\"}]}"), token))
                .andReturn());
        long orderId = created.path("id").asLong();
        long itemId = created.path("items").get(0).path("id").asLong();

        CountDownLatch bothReadInitialState = new CountDownLatch(2);
        CountDownLatch releaseTransitions = new CountDownLatch(1);
        CountDownLatch startRequests = new CountDownLatch(1);
        AtomicInteger interceptedReads = new AtomicInteger();
        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Optional<ServiceOrder> result = (Optional<ServiceOrder>) invocation.callRealMethod();
            if (invocation.getArgument(0, Long.class).equals(orderId) && interceptedReads.incrementAndGet() <= 2) {
                bothReadInitialState.countDown();
                if (!releaseTransitions.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Both requests did not reach the same initial item state.");
                }
            }
            return result;
        }).when(serviceOrderStore).findById(eq(orderId), anyLong());

        CountDownLatch ready = new CountDownLatch(2);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var first = executor.submit(() -> concurrentTransition(token, orderId, itemId, ready, startRequests));
            var second = executor.submit(() -> concurrentTransition(token, orderId, itemId, ready, startRequests));
            assertTrue(ready.await(10, TimeUnit.SECONDS), "Both request threads must be ready.");
            startRequests.countDown();
            assertTrue(bothReadInitialState.await(10, TimeUnit.SECONDS), "Both requests must read the same initial state.");
            releaseTransitions.countDown();
            MvcResult firstResult = first.get(10, TimeUnit.SECONDS);
            MvcResult secondResult = second.get(10, TimeUnit.SECONDS);

            assertEquals(1, List.of(firstResult.getResponse().getStatus(), secondResult.getResponse().getStatus())
                    .stream().filter(status -> status == 200).count());
            assertEquals(1, List.of(firstResult.getResponse().getStatus(), secondResult.getResponse().getStatus())
                    .stream().filter(status -> status == 409).count(),
                    firstResult.getResponse().getContentAsString() + " | " + secondResult.getResponse().getContentAsString());
            JsonNode persisted = body(mockMvc.perform(withToken(get("/api/service-orders"), token)).andReturn())
                    .get(0).path("items").get(0);
            assertEquals("IN_PROGRESS", persisted.path("workflowStage").asText());
            assertEquals(1, persisted.path("workflowHistory").size(), "The losing transition must not append an event.");
        } finally {
            releaseTransitions.countDown();
            executor.shutdownNow();
        }
    }

    private MvcResult concurrentTransition(String token, long orderId, long itemId,
                                           CountDownLatch ready, CountDownLatch startRequests) throws Exception {
        ready.countDown();
        if (!startRequests.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Both request threads did not start together.");
        }
        return transition(token, orderId, itemId, "IN_PROGRESS", null, null);
    }

    private MvcResult transition(String token, long orderId, long itemId, String target,
                                 String responsible, String note) throws Exception {
        String responsibleJson = responsible == null ? "" : ",\"responsibleName\":\"" + responsible + "\"";
        String noteJson = note == null ? "" : ",\"note\":\"" + note + "\"";
        return mockMvc.perform(withToken(post("/api/service-orders/%d/items/%d/workflow-transitions"
                        .formatted(orderId, itemId)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStage\":\"" + target + "\"" + responsibleJson + noteJson
                                + ",\"actor\":\"forged-client-actor\",\"occurredAt\":\"2000-01-01T00:00:00Z\"}"), token))
                .andReturn();
    }

    private void completeItem(String token, long orderId, long itemId, String outcome) throws Exception {
        MvcResult result = mockMvc.perform(withToken(post("/api/service-orders/%d/items/%d/complete"
                        .formatted(orderId, itemId)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"result\":\"service\",\"outcome\":\"" + outcome + "\"}"), token))
                .andReturn();
        assertEquals(200, result.getResponse().getStatus(), result.getResponse().getContentAsString());
    }

    private long createCustomer(String token) throws Exception {
        String username = "workflow-" + UUID.randomUUID().toString().substring(0, 8);
        JsonNode created = body(mockMvc.perform(withToken(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Workflow Tenant\",\"username\":\"" + username + "\"}"), token))
                .andReturn());
        return created.path("customer").path("id").asLong();
    }

    private String createTenantUserToken(String adminToken) throws Exception {
        String username = "workflow-user-" + UUID.randomUUID().toString().substring(0, 8);
        JsonNode created = body(mockMvc.perform(withToken(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Foreign Workflow Tenant\",\"username\":\"" + username + "\"}"), adminToken))
                .andReturn());
        String initialPassword = "workflow-password-123";
        MvcResult completed = mockMvc.perform(post("/api/auth/first-access/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + initialPassword + "\"}"))
                .andReturn();
        assertEquals(204, completed.getResponse().getStatus());
        MvcResult login = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + initialPassword + "\"}"))
                .andReturn();
        assertEquals(200, login.getResponse().getStatus(), login.getResponse().getContentAsString());
        return body(login).path("accessToken").asText();
    }

    private long createExtinguisher(String token, long customerId, String label) throws Exception {
        JsonNode created = body(mockMvc.perform(withToken(post("/api/extinguishers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serialNumber\":\"WF-" + label + "-" + UUID.randomUUID().toString().substring(0, 6)
                                + "\",\"equipmentType\":\"ABC\",\"capacityKg\":6,\"customerId\":" + customerId + "}"), token))
                .andReturn());
        return created.path("id").asLong();
    }

    private String loginToken() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"test-operator\",\"password\":\"test-only-password\"}"))
                .andReturn();
        assertEquals(200, login.getResponse().getStatus(), login.getResponse().getContentAsString());
        return body(login).path("accessToken").asText();
    }

    private JsonNode body(MvcResult result) throws Exception {
        assertTrue(result.getResponse().getStatus() < 400, result.getResponse().getContentAsString());
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }
}
