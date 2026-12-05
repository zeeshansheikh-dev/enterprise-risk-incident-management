package com.sjec.erims.security;

/** Principal placed in the SecurityContext for every authenticated request. */
public record AuthUser(Long id, String username, String role) {
    public boolean isEmployee() { return "ROLE_EMPLOYEE".equals(role); }
}
