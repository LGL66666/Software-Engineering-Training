package com.community.groupbuy.security;

import com.community.groupbuy.domain.UserRole;

public class AuthUser {
    private final Long id;
    private final String username;
    private final UserRole role;

    public AuthUser(Long id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }
}
