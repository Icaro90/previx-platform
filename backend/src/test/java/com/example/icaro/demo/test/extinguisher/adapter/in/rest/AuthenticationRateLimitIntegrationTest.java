package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "app.security.rate-limit.maximum-entries=100",
        "app.security.rate-limit.login-requests=2",
        "app.security.rate-limit.login-window=60s",
        "app.security.rate-limit.password-reset-requests=2",
        "app.security.rate-limit.password-reset-window=600s"
})
@AutoConfigureMockMvc
class AuthenticationRateLimitIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    void loginReturns429AndRetryAfterAfterConfiguredQuota() throws Exception {
        String remoteAddress = "198.51.100.21";
        login(remoteAddress, "203.0.113.10").andExpect(status().isUnauthorized());
        login(remoteAddress, "203.0.113.11").andExpect(status().isUnauthorized());

        MvcResult limited = login(remoteAddress, "203.0.113.12").andReturn();
        assertEquals(429, limited.getResponse().getStatus(), diagnostic(limited));
        assertTrue(Pattern.matches("[1-9][0-9]*", limited.getResponse().getHeader(HttpHeaders.RETRY_AFTER)));
        assertEquals("no-store", limited.getResponse().getHeader(HttpHeaders.CACHE_CONTROL));
        assertEquals("", limited.getResponse().getContentAsString());
    }

    @Test
    void resetRequestsKeepGenericBodyUnderQuotaAndDoNotTrustForwardedFor() throws Exception {
        String remoteAddress = "198.51.100.31";
        MvcResult knownOrUnknown = reset(remoteAddress, "192.0.2.10", "missing-a").andExpect(status().isAccepted()).andReturn();
        MvcResult secondUnknown = reset(remoteAddress, "192.0.2.99", "missing-b").andExpect(status().isAccepted()).andReturn();
        assertEquals(knownOrUnknown.getResponse().getContentAsString(), secondUnknown.getResponse().getContentAsString());

        MvcResult limited = reset(remoteAddress, "192.0.2.77", "missing-c")
                .andExpect(status().isTooManyRequests()).andReturn();
        assertTrue(Pattern.matches("[1-9][0-9]*", limited.getResponse().getHeader(HttpHeaders.RETRY_AFTER)));
        assertEquals("", limited.getResponse().getContentAsString());
    }

    @Test
    void aDifferentPeerAddressGetsAnIndependentQuota() throws Exception {
        login("198.51.100.41", "192.0.2.1").andExpect(status().isUnauthorized());
        login("198.51.100.41", "192.0.2.1").andExpect(status().isUnauthorized());
        MvcResult limited = login("198.51.100.41", "192.0.2.1").andReturn();
        assertEquals(429, limited.getResponse().getStatus(), diagnostic(limited));
        login("198.51.100.42", "192.0.2.1").andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.ResultActions login(String remoteAddress, String forwardedFor)
            throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .with(source(remoteAddress))
                .header("X-Forwarded-For", forwardedFor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"unknown\",\"password\":\"wrong\"}"));
    }

    private org.springframework.test.web.servlet.ResultActions reset(String remoteAddress, String forwardedFor,
                                                                       String username) throws Exception {
        return mockMvc.perform(post("/api/auth/password-reset-requests")
                .with(source(remoteAddress))
                .header("X-Forwarded-For", forwardedFor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\"}"));
    }

    private String diagnostic(MvcResult result) {
        var request = result.getRequest();
        return "expected 429, actual=" + result.getResponse().getStatus()
                + ", method=" + request.getMethod()
                + ", requestURI=" + request.getRequestURI()
                + ", servletPath=" + request.getServletPath()
                + ", contextPath=" + request.getContextPath()
                + ", remoteAddr=" + request.getRemoteAddr()
                + ", forwardedFor=" + request.getHeader("X-Forwarded-For");
    }

    private RequestPostProcessor source(String remoteAddress) {
        return request -> {
            request.setRemoteAddr(remoteAddress);
            return request;
        };
    }
}
