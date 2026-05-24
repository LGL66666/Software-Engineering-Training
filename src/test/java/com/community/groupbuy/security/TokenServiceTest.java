package com.community.groupbuy.security;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.domain.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    @Test
    void parsesSignedToken() {
        TokenService tokenService = new TokenService("test-secret", 60);

        String token = tokenService.createToken(100L, "user", UserRole.USER);
        AuthUser user = tokenService.parseToken(token);

        assertEquals(100L, user.getId());
        assertEquals("user", user.getUsername());
        assertEquals(UserRole.USER, user.getRole());
    }

    @Test
    void rejectsTamperedToken() {
        TokenService tokenService = new TokenService("test-secret", 60);

        String token = tokenService.createToken(100L, "user", UserRole.USER);

        assertThrows(BizException.class, () -> tokenService.parseToken(token + "x"));
    }

    @Test
    void rejectsInvalidAndExpiredToken() {
        TokenService expiredTokenService = new TokenService("test-secret", -1);
        String expiredToken = expiredTokenService.createToken(100L, "user", UserRole.USER);

        assertThrows(BizException.class, () -> expiredTokenService.parseToken(expiredToken));
        assertThrows(BizException.class, () -> expiredTokenService.parseToken("bad-token"));
    }
}
