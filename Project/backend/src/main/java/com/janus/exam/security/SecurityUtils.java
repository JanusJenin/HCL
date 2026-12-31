package com.janus.exam.security;

import com.janus.exam.common.exception.ForbiddenOperationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility for accessing the currently authenticated UserPrincipal safely.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal getCurrentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new ForbiddenOperationException("No authenticated user found");
        }
        return principal;
    }

    public static Long getCurrentUserId() {
        return getCurrentPrincipal().getUserId();
    }
}
