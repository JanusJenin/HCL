package com.janus.exam.test.service;

import com.janus.exam.common.exception.ForbiddenOperationException;
import com.janus.exam.security.UserPrincipal;
import com.janus.exam.test.entity.Test;
import com.janus.exam.user.entity.RoleName;
import org.springframework.stereotype.Component;

/**
 * Enforces test-ownership authorization: ADMIN can access any test, while FACULTY can access only tests they created.
 */
@Component
public class TestAccessValidator {

    public void requireAdminOrTestOwner(Test test, UserPrincipal principal) {
        if (principal.getRole() == RoleName.ADMIN) {
            return;
        }
        if (principal.getRole() == RoleName.FACULTY) {
            Long ownerUserId = test.getCreatedBy().getUser().getId();
            if (ownerUserId.equals(principal.getUserId())) {
                return;
            }
            throw new ForbiddenOperationException(
                    "Faculty can only access or manage tests they created");
        }
        throw new ForbiddenOperationException("Only ADMIN or owning FACULTY is authorized");
    }
}
