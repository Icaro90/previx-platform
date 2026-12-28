package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.icaro.demo.test.extinguisher.application.port.out.EquipmentFamilyExtensionPort;
import com.example.icaro.demo.test.extinguisher.domain.EquipmentFamily;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:equipment-family-integration;DB_CLOSE_DELAY=-1",
        "app.auth.username=equipment-test-operator",
        "app.auth.password=test-only-password",
        "app.auth.jwt-secret=test-only-jwt-secret-not-for-production-32-bytes",
        "app.auth.expiration-seconds=3600"
})
@AutoConfigureMockMvc
class EquipmentFamilyPersistenceIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private List<EquipmentFamilyExtensionPort> familyExtensions;

    @Test
    void hydraulicFamilyAdaptersAreDiscoveredAndPostPersistsFamilyDetails() throws Exception {
        assertTrue(familyExtensions.stream().anyMatch(adapter -> adapter.family() == EquipmentFamily.HYDRANT));
        assertTrue(familyExtensions.stream().anyMatch(adapter -> adapter.family() == EquipmentFamily.FIRE_HOSE));
        assertTrue(familyExtensions.stream().anyMatch(adapter -> adapter.family() == EquipmentFamily.VALVE));

        String token = loginToken();
        String username = "equipment-family-" + UUID.randomUUID().toString().substring(0, 8);
        JsonNode customer = body(mockMvc.perform(withToken(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyName\":\"Equipment Family Tenant\",\"username\":\"" + username + "\"}"), token))
                .andReturn());
        long customerId = customer.path("customer").path("id").asLong();

        JsonNode created = body(mockMvc.perform(withToken(post("/api/equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customerId + ",\"family\":\"HYDRANT\","
                                + "\"displayLabel\":\"H-INT-01\",\"locationDescription\":\"Pavimento 1\","
                                + "\"details\":{\"pointNumber\":\"H-INT-01\",\"systemReference\":\"STANDPIPE-A\"}}"), token))
                .andReturn());
        long equipmentId = created.path("id").asLong();
        assertEquals("HYDRANT", created.path("family").asText());

        JsonNode persisted = body(mockMvc.perform(withToken(get("/api/equipment/" + equipmentId), token)).andReturn());
        assertEquals("H-INT-01", persisted.path("details").path("pointNumber").asText());
        assertEquals("STANDPIPE-A", persisted.path("details").path("systemReference").asText());
    }

    private String loginToken() throws Exception {
        JsonNode response = body(mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"equipment-test-operator\",\"password\":\"test-only-password\"}"))
                .andReturn());
        return response.path("accessToken").asText();
    }

    private JsonNode body(MvcResult result) throws Exception {
        assertTrue(result.getResponse().getStatus() < 400, result.getResponse().getContentAsString());
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header("Authorization", "Bearer " + token);
    }
}
