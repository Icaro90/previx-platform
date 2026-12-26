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

    @Test
    void firstAccessCompletionIsRateLimitedByPeerAndNotForwardedFor() throws Exception {
        String remoteAddress = "198.51.100.51";
        MvcResult first = firstAccessCompletion(remoteAddress, "203.0.113.1", "invalid-first-a")
                .andExpect(status().isBadRequest()).andReturn();
        MvcResult second = firstAccessCompletion(remoteAddress, "203.0.113.2", "invalid-first-b")
                .andExpect(status().isBadRequest()).andReturn();
        assertEquals(first.getResponse().getContentAsString(), second.getResponse().getContentAsString());

        MvcResult limited = firstAccessCompletion(remoteAddress, "203.0.113.3", "invalid-first-c").andReturn();
        assertRateLimited(limited);
        firstAccessCompletion("198.51.100.52", "203.0.113.3", "invalid-first-d")
                .andExpect(status().isBadRequest());

        // First-access completion has a separate endpoint bucket from login and reset-request creation.
        login(remoteAddress, "203.0.113.1").andExpect(status().isUnauthorized());
        reset(remoteAddress, "203.0.113.1", "unknown-after-first-access").andExpect(status().isAccepted());
        passwordResetCompletion(remoteAddress, "203.0.113.1", "invalid-reset-after-first-access")
                .andExpect(status().isBadRequest());
    }

    @Test
    void passwordResetCompletionIsRateLimitedByPeerAndNotForwardedFor() throws Exception {
        String remoteAddress = "198.51.100.61";
        MvcResult first = passwordResetCompletion(remoteAddress, "203.0.113.4", "invalid-reset-a")
                .andExpect(status().isBadRequest()).andReturn();
        MvcResult second = passwordResetCompletion(remoteAddress, "203.0.113.5", "invalid-reset-b")
                .andExpect(status().isBadRequest()).andReturn();
        assertEquals(first.getResponse().getContentAsString(), second.getResponse().getContentAsString());

        MvcResult limited = passwordResetCompletion(remoteAddress, "203.0.113.6", "invalid-reset-c").andReturn();
        assertRateLimited(limited);
        passwordResetCompletion("198.51.100.62", "203.0.113.6", "invalid-reset-d")
                .andExpect(status().isBadRequest());

        // Reset completion has a separate endpoint bucket from reset-request creation.
        reset(remoteAddress, "203.0.113.4", "unknown-after-reset-completion").andExpect(status().isAccepted());
        firstAccessCompletion(remoteAddress, "203.0.113.4", "invalid-first-after-reset")
                .andExpect(status().isBadRequest());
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

    private org.springframework.test.web.servlet.ResultActions firstAccessCompletion(String remoteAddress,
            String forwardedFor, String token) throws Exception {
        return completion("/api/auth/first-access/complete", remoteAddress, forwardedFor, token);
    }

    private org.springframework.test.web.servlet.ResultActions passwordResetCompletion(String remoteAddress,
            String forwardedFor, String token) throws Exception {
        return completion("/api/auth/password-reset/complete", remoteAddress, forwardedFor, token);
    }

    private org.springframework.test.web.servlet.ResultActions completion(String path, String remoteAddress,
            String forwardedFor, String token) throws Exception {
        return mockMvc.perform(post(path)
                .with(source(remoteAddress))
                .header("X-Forwarded-For", forwardedFor)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\",\"password\":\"valid-password-123\"}"));
    }

    private void assertRateLimited(MvcResult limited) throws Exception {
        assertEquals(429, limited.getResponse().getStatus(), diagnostic(limited));
        assertTrue(Pattern.matches("[1-9][0-9]*", limited.getResponse().getHeader(HttpHeaders.RETRY_AFTER)));
        assertEquals("no-store", limited.getResponse().getHeader(HttpHeaders.CACHE_CONTROL));
        assertEquals("", limited.getResponse().getContentAsString());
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
