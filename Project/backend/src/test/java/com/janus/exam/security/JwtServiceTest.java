package com.janus.exam.security;

import com.janus.exam.config.JwtProperties;
import com.janus.exam.user.entity.AppUser;
import com.janus.exam.user.entity.Role;
import com.janus.exam.user.entity.RoleName;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "dGVzdC1vbmx5LWp3dC1zZWNyZXQta2V5LWZvci1qdW5pdC10ZXN0cy0yNTYtYml0cw==";

    @Test
    void generatesAndValidatesTokenForActiveUser() {
        JwtService jwtService = new JwtService(new JwtProperties(TEST_SECRET, 3600000L));
        UserPrincipal principal = createPrincipal(10L, "student@exam.local", RoleName.STUDENT, true, 0);

        String token = jwtService.generateToken(principal);
        Claims claims = jwtService.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("student@exam.local");
        assertThat(claims.get("role", String.class)).isEqualTo("STUDENT");
        assertThat(jwtService.isTokenValidForUser(claims, principal)).isTrue();
    }

    @Test
    void rejectsTokenWhenTokenVersionChangedOrUserDisabled() {
        JwtService jwtService = new JwtService(new JwtProperties(TEST_SECRET, 3600000L));
        UserPrincipal original = createPrincipal(11L, "faculty@exam.local", RoleName.FACULTY, true, 0);
        String token = jwtService.generateToken(original);
        Claims claims = jwtService.parseClaims(token);

        UserPrincipal loggedOut = createPrincipal(11L, "faculty@exam.local", RoleName.FACULTY, true, 1);
        UserPrincipal disabled = createPrincipal(11L, "faculty@exam.local", RoleName.FACULTY, false, 0);
        UserPrincipal mismatchedId = createPrincipal(999L, "faculty@exam.local", RoleName.FACULTY, true, 0);
        UserPrincipal mismatchedRole = createPrincipal(11L, "faculty@exam.local", RoleName.ADMIN, true, 0);

        assertThat(jwtService.isTokenValidForUser(claims, loggedOut)).isFalse();
        assertThat(jwtService.isTokenValidForUser(claims, disabled)).isFalse();
        assertThat(jwtService.isTokenValidForUser(claims, mismatchedId)).isFalse();
        assertThat(jwtService.isTokenValidForUser(claims, mismatchedRole)).isFalse();
    }

    @Test
    void rejectsTamperedTokenAndShortSecrets() {
        JwtService jwtService = new JwtService(new JwtProperties(TEST_SECRET, 3600000L));
        UserPrincipal principal = createPrincipal(12L, "admin@exam.local", RoleName.ADMIN, true, 0);
        String token = jwtService.generateToken(principal);
        String tampered = token.substring(0, token.length() - 4) + "abcd";

        assertThatThrownBy(() -> jwtService.parseClaims(tampered))
                .isInstanceOf(JwtException.class);

        JwtService expiredService = new JwtService(new JwtProperties(TEST_SECRET, -1000L));
        String expiredToken = expiredService.generateToken(principal);
        assertThatThrownBy(() -> expiredService.parseClaims(expiredToken))
                .isInstanceOf(JwtException.class);

        assertThatThrownBy(() -> new JwtService(new JwtProperties("too-short", 3600000L)))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtService(new JwtProperties("   ", 3600000L)))
                .isInstanceOf(IllegalStateException.class);
    }

    private UserPrincipal createPrincipal(Long id, String email, RoleName roleName, boolean enabled, int tokenVersion) {
        Role role = new Role(roleName, roleName.name());
        AppUser user = new AppUser();
        ReflectionTestUtils.setField(user, "id", id);
        user.setEmail(email);
        user.setPasswordHash("hashed");
        user.setFullName("Test User");
        user.setRole(role);
        user.setEnabled(enabled);
        user.setEmailVerified(true);
        user.setTokenVersion(tokenVersion);
        return new UserPrincipal(user);
    }
}
