package com.example.icaro.demo.test.extinguisher.adapter.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limits only the public login and password-reset request endpoints, using the peer address. */
public final class AuthenticationRateLimitFilter extends OncePerRequestFilter {
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String PASSWORD_RESET_REQUESTS_PATH = "/api/auth/password-reset-requests";

    private final LocalRequestRateLimiter limiter;
    private final RateLimitSettings settings;

    public AuthenticationRateLimitFilter(LocalRequestRateLimiter limiter, RateLimitSettings settings) {
        this.limiter = limiter;
        this.settings = settings;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !isLimitedRequest(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = requestPath(request);
        boolean loginRequest = LOGIN_PATH.equals(path);
        String endpoint = loginRequest ? "login" : "password-reset";
        int limit = loginRequest ? settings.loginRequests() : settings.passwordResetRequests();
        var window = loginRequest ? settings.loginWindow() : settings.passwordResetWindow();

        LocalRequestRateLimiter.Decision decision = limiter.acquire(endpoint, request.getRemoteAddr(), limit, window);
        if (!decision.allowed()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(decision.retryAfterSeconds()));
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            return;
        }
        filterChain.doFilter(request, response);
    }

    static boolean isLimitedRequest(HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) return false;
        String path = requestPath(request);
        return LOGIN_PATH.equals(path) || PASSWORD_RESET_REQUESTS_PATH.equals(path);
    }

    static String requestPath(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        if (servletPath != null && !servletPath.isEmpty()) return servletPath;

        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (requestUri == null || requestUri.isEmpty() || contextPath == null) return null;
        if (!contextPath.isEmpty()) {
            if (!requestUri.startsWith(contextPath)) return null;
            int boundary = contextPath.length();
            if (requestUri.length() > boundary && requestUri.charAt(boundary) != '/') return null;
        }

        String path = requestUri.substring(contextPath.length());
        return path.startsWith("/") ? path : null;
    }
}
