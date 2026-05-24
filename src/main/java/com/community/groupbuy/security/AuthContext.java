package com.community.groupbuy.security;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.domain.UserRole;

public final class AuthContext {
    private static final ThreadLocal<AuthUser> CURRENT_USER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(AuthUser user) {
        CURRENT_USER.set(user);
    }

    public static AuthUser getRequired() {
        AuthUser user = CURRENT_USER.get();
        if (user == null) {
            throw new BizException(401, "Login required");
        }
        return user;
    }

    public static void requireRole(UserRole role) {
        AuthUser user = getRequired();
        if (user.getRole() != role) {
            throw new BizException(403, "Permission denied");
        }
    }

    public static void requireSelf(Long userId) {
        AuthUser user = getRequired();
        if (!user.getId().equals(userId)) {
            throw new BizException(403, "Permission denied");
        }
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
