package com.community.groupbuy.security;

import com.community.groupbuy.common.BizException;
import com.community.groupbuy.domain.UserRole;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final String secret;
    private final long ttlSeconds;

    public TokenService(
            @Value("${group-buy.auth.token-secret}") String secret,
            @Value("${group-buy.auth.token-ttl-seconds}") long ttlSeconds
    ) {
        this.secret = secret;
        this.ttlSeconds = ttlSeconds;
    }

    public String createToken(Long userId, String username, UserRole role) {
        long expiresAt = Instant.now().getEpochSecond() + ttlSeconds;
        String payload = userId + ":" + username + ":" + role.name() + ":" + expiresAt;
        String encodedPayload = encode(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    public AuthUser parseToken(String token) {
        try {
            if (token == null || token.isBlank()) {
                throw new BizException(401, "Login required");
            }
            String[] parts = token.split("\\.");
            if (parts.length != 2 || !constantEquals(sign(parts[0]), parts[1])) {
                throw new BizException(401, "Invalid token");
            }
            String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] fields = payload.split(":");
            if (fields.length != 4) {
                throw new BizException(401, "Invalid token");
            }
            long expiresAt = Long.parseLong(fields[3]);
            if (expiresAt < Instant.now().getEpochSecond()) {
                throw new BizException(401, "Token expired");
            }
            return new AuthUser(Long.valueOf(fields[0]), fields[1], UserRole.valueOf(fields[2]));
        } catch (BizException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BizException(401, "Invalid token");
        }
    }

    public String hashPassword(String salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((salt + ":" + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return encode(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to sign token", exception);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantEquals(String left, String right) {
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }
}
