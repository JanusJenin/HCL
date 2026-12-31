package com.janus.exam.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds JWT configuration properties from application.yml (populated via JWT_SECRET and JWT_EXPIRATION_MS).
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        long expirationMs
) {
}
