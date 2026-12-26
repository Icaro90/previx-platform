package com.example.icaro.demo.test.extinguisher.adapter.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class AuthenticationRateLimitFilterTest {
    @Test
    void matchesLoginWhenServletPathIsEmptyAndQueryStringIsPresent() {
        MockHttpServletRequest request = request("POST", "/api/auth/login", "");
        request.setQueryString("source=ui");

        assertEquals("/api/auth/login", AuthenticationRateLimitFilter.requestPath(request));
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(request));
    }

    @Test
    void removesNonEmptyContextPathBeforeMatchingExactEndpoint() {
        MockHttpServletRequest request = request("POST", "/tenant-a/api/auth/password-reset-requests", "/tenant-a");

        assertEquals("/api/auth/password-reset-requests", AuthenticationRateLimitFilter.requestPath(request));
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(request));
    }

    @Test
    void ignoresContextPathNearPrefixAndEndpointNearPrefix() {
        MockHttpServletRequest wrongContextPrefix = request("POST", "/tenant-ab/api/auth/login", "/tenant-a");
        MockHttpServletRequest wrongEndpointPrefix = request("POST", "/api/auth/login-extra", "");

        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(wrongContextPrefix));
        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(wrongEndpointPrefix));
    }

    @Test
    void onlyPostRequestsAreRateLimited() {
        MockHttpServletRequest request = request("GET", "/api/auth/login", "");

        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(request));
    }

    @Test
    void matchesExactPublicCredentialCompletionPosts() {
        MockHttpServletRequest firstAccess = request("POST", "/api/auth/first-access/complete", "");
        MockHttpServletRequest passwordReset = request("POST", "/api/auth/password-reset/complete", "");
        MockHttpServletRequest firstAccessNearPrefix = request("POST", "/api/auth/first-access/complete-extra", "");
        MockHttpServletRequest passwordResetGet = request("GET", "/api/auth/password-reset/complete", "");

        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(firstAccess));
        assertTrue(AuthenticationRateLimitFilter.isLimitedRequest(passwordReset));
        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(firstAccessNearPrefix));
        assertFalse(AuthenticationRateLimitFilter.isLimitedRequest(passwordResetGet));
    }

    private MockHttpServletRequest request(String method, String requestUri, String contextPath) {
        MockHttpServletRequest request = new MockHttpServletRequest(method, requestUri);
        request.setContextPath(contextPath);
        request.setServletPath("");
        return request;
    }
}
