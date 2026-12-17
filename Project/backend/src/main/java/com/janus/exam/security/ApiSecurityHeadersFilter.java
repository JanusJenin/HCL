package com.janus.exam.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Adds strict Content-Security-Policy and Permissions-Policy headers on API endpoints
 * while allowing Swagger UI assets to render cleanly in local development.
 */
@Component
public class ApiSecurityHeadersFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path != null && (path.startsWith("/api/") || path.startsWith("/actuator/"))) {
            response.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
            response.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
        }
        filterChain.doFilter(request, response);
    }
}
