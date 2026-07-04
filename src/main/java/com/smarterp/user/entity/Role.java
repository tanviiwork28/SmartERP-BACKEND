package com.smarterp.user.entity;

/**
 * Application roles used for role-based authorization.
 * Spring Security authorities are derived as "ROLE_" + name() (see UserPrincipal).
 */
public enum Role {
    ADMIN,
    ACCOUNTANT,
    MANAGER,
    USER
}
