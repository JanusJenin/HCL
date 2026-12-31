package com.janus.exam.security;

import com.janus.exam.config.JwtProperties;
import com.janus.exam.user.entity.RoleName;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

/**
 * Generates and validates HMAC-SHA256 JSON Web Tokens using JWT_SECRET from configuration.
 */
@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        this.signingKey = buildSigningKey(jwtProperties.secret());
    }

    public String generateToken(UserPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.expirationMs());

        return Jwts.builder()
                .subject(principal.getUsername())
                .claim("uid", principal.getUserId())
                .claim("role", principal.getRole().name())
                .claim("tv", principal.getTokenVersion())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValidForUser(Claims claims, UserPrincipal principal) {
        String subject = claims.getSubject();
        Number userIdClaim = claims.get("uid", Number.class);
        String roleClaim = claims.get("role", String.class);
        Integer tokenVersion = claims.get("tv", Integer.class);
        Date expiration = claims.getExpiration();
        return subject != null
                && subject.equalsIgnoreCase(principal.getUsername())
                && userIdClaim != null
                && userIdClaim.longValue() == principal.getUserId()
                && roleClaim != null
                && roleClaim.equals(principal.getRole().name())
                && tokenVersion != null
                && tokenVersion == principal.getTokenVersion()
                && expiration != null
                && expiration.after(new Date())
                && principal.isEnabled()
                && (principal.getRole() == RoleName.ADMIN || principal.isEmailVerified());
    }

    public long getExpirationMs() {
        return jwtProperties.expirationMs();
    }

    private SecretKey buildSigningKey(String rawSecret) {
        if (rawSecret == null || rawSecret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured and non-blank");
        }
        byte[] keyBytes;
        try {
            byte[] decoded = Decoders.BASE64.decode(rawSecret);
            keyBytes = decoded.length >= 32 ? decoded : rawSecret.getBytes(StandardCharsets.UTF_8);
        } catch (DecodingException | IllegalArgumentException ex) {
            keyBytes = rawSecret.getBytes(StandardCharsets.UTF_8);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes (256 bits)");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
