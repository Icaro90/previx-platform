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
        if (!HttpMethod.POST.matches(request.getMethod())) return true;
        String path = request.getServletPath();
        return !LOGIN_PATH.equals(path) && !PASSWORD_RESET_REQUESTS_PATH.equals(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getServletPath();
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
}
