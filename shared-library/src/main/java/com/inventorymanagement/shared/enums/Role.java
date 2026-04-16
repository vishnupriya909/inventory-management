package com.inventorymanagement.shared.enums;

/**
 * Application roles used for JWT claims and Spring Security authorities.
 * All roles are prefixed with ROLE_ per Spring Security convention.
 */
public enum Role {

    ROLE_ADMIN,         // Full system access
    ROLE_MANAGER,       // Can manage inventory, customers, vendors
    ROLE_STAFF,         // Can view and update inventory
    ROLE_VIEWER;        // Read-only access

    /** Returns the role name without the ROLE_ prefix (useful for display) */
    public String getAuthority() {
        return this.name();
    }
}
