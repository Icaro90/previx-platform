package com.example.icaro.demo.test.extinguisher.adapter.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limits only the public login and password-reset request endpoints, using the peer address. */
public final class AuthenticationRateLimitFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationRateLimitFilter.class);
    private static final long RATE_LIMIT_WARNING_INTERVAL_NANOS = Duration.ofMinutes(1).toNanos();
    private static final ConcurrentHashMap<String, AtomicLong> LAST_WARNING_BY_ENDPOINT = new ConcurrentHashMap<>();

    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String PASSWORD_RESET_REQUESTS_PATH = "/api/auth/password-reset-requests";
    private static final String FIRST_ACCESS_COMPLETE_PATH = "/api/auth/first-access/complete";
    private static final String PASSWORD_RESET_COMPLETE_PATH = "/api/auth/password-reset/complete";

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
        boolean firstAccessCompletion = FIRST_ACCESS_COMPLETE_PATH.equals(path);
        String endpoint = switch (path) {
            case LOGIN_PATH -> "login";
            case PASSWORD_RESET_REQUESTS_PATH -> "password-reset";
            case FIRST_ACCESS_COMPLETE_PATH -> "first-access-completion";
            case PASSWORD_RESET_COMPLETE_PATH -> "password-reset-completion";
            default -> throw new IllegalStateException("Rota sem limite de autenticação: " + path);
        };
        int limit = loginRequest || firstAccessCompletion
                ? settings.loginRequests() : settings.passwordResetRequests();
        var window = loginRequest || firstAccessCompletion
                ? settings.loginWindow() : settings.passwordResetWindow();

        LocalRequestRateLimiter.Decision decision = limiter.acquire(endpoint, request.getRemoteAddr(), limit, window);
        if (!decision.allowed()) {
            logRateLimitWarning(endpoint, decision.retryAfterSeconds());
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader(HttpHeaders.RETRY_AFTER, Long.toString(decision.retryAfterSeconds()));
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void logRateLimitWarning(String endpoint, long retryAfterSeconds) {
        AtomicLong lastWarning = LAST_WARNING_BY_ENDPOINT.computeIfAbsent(endpoint, ignored -> new AtomicLong());
        long now = System.nanoTime();
        long previous;
        do {
            previous = lastWarning.get();
            if (previous != 0 && now - previous < RATE_LIMIT_WARNING_INTERVAL_NANOS) return;
        } while (!lastWarning.compareAndSet(previous, now));

        LOGGER.warn("Authentication rate limit activated endpoint={} retryAfterSeconds={}", endpoint, retryAfterSeconds);
    }

    static boolean isLimitedRequest(HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) return false;
        String path = requestPath(request);
        return LOGIN_PATH.equals(path) || PASSWORD_RESET_REQUESTS_PATH.equals(path)
                || FIRST_ACCESS_COMPLETE_PATH.equals(path) || PASSWORD_RESET_COMPLETE_PATH.equals(path);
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
