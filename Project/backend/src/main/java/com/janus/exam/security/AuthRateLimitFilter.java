package com.janus.exam.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.janus.exam.common.response.ApiResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lightweight single-node per-IP fixed-window rate limiter for sensitive authentication endpoints.
 * Production multi-instance deployments should supplement or replace this with an API gateway / Redis limiter.
 */
@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/verify-email",
            "/api/v1/auth/resend-otp",
            "/api/v1/auth/change-password"
    );

    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final int maxRequests;
    private final long windowMillis;
    private final ConcurrentHashMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public AuthRateLimitFilter(
            ObjectMapper objectMapper,
            @Value("${app.security.rate-limit.enabled:true}") boolean enabled,
            @Value("${app.security.rate-limit.max-requests:30}") int maxRequests,
            @Value("${app.security.rate-limit.window-seconds:60}") long windowSeconds
    ) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.maxRequests = Math.max(1, maxRequests);
        this.windowMillis = Math.max(1L, windowSeconds) * 1000L;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!enabled) {
            return true;
        }
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return true;
        }
        return !PROTECTED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String key = resolveClientKey(request) + ":" + request.getRequestURI();
        long now = Instant.now().toEpochMilli();

        WindowCounter updated = counters.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStartMs() >= windowMillis) {
                return new WindowCounter(now, 1);
            }
            return new WindowCounter(existing.windowStartMs(), existing.count() + 1);
        });

        if (counters.size() > 10_000) {
            counters.entrySet().removeIf(e -> now - e.getValue().windowStartMs() >= windowMillis);
        }

        if (updated.count() > maxRequests) {
            long retryAfterSeconds = Math.max(1L, (windowMillis - (now - updated.windowStartMs()) + 999L) / 1000L);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
            objectMapper.writeValue(response.getOutputStream(),
                    ApiResponse.error("Too many authentication requests. Please retry later.",
                            Map.of("retryAfterSeconds", retryAfterSeconds)));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientKey(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr != null && !remoteAddr.isBlank() ? remoteAddr : "unknown";
    }

    private record WindowCounter(long windowStartMs, int count) {
    }
}
