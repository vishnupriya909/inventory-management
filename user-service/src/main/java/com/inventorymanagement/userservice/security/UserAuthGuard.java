package com.inventorymanagement.userservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Used in @PreAuthorize expressions via @userAuthGuard.isSelf(...)
 * Allows users to access/modify their own resources without needing ADMIN role.
 */
@Component("userAuthGuard")
public class UserAuthGuard {

    public boolean isSelf(Authentication authentication, Long userId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (authentication.getPrincipal() instanceof AuthenticatedUser authUser) {
            return authUser.getId().equals(userId);
        }
        return false;
    }
}
