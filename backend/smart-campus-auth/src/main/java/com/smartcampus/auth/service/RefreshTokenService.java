package com.smartcampus.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final String KEY_PREFIX = "auth:refresh:";
    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(7);

    private final StringRedisTemplate stringRedisTemplate;

    public RefreshToken create(Long userId, String username) {
        String token = UUID.randomUUID().toString().replaceAll("-", "");
        Instant expiresAt = Instant.now().plus(REFRESH_TOKEN_TTL);
        stringRedisTemplate.opsForValue().set(buildKey(token), buildValue(userId, username), REFRESH_TOKEN_TTL);
        return new RefreshToken(token, expiresAt);
    }

    public Optional<RefreshTokenPayload> parse(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            return Optional.empty();
        }
        String stored = stringRedisTemplate.opsForValue().get(buildKey(refreshToken));
        if (!StringUtils.hasText(stored)) {
            return Optional.empty();
        }
        String[] parts = stored.split(":", 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        try {
            Long userId = Long.parseLong(parts[0]);
            return Optional.of(new RefreshTokenPayload(userId, parts[1]));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    public RefreshToken rotate(Long userId, String username, String refreshToken) {
        revoke(refreshToken);
        return create(userId, username);
    }

    public void revoke(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            return;
        }
        stringRedisTemplate.delete(buildKey(refreshToken));
    }

    private String buildKey(String token) {
        return KEY_PREFIX + token;
    }

    private String buildValue(Long userId, String username) {
        return userId + ":" + username;
    }

    public record RefreshToken(String token, Instant expiresAt) {}

    public record RefreshTokenPayload(Long userId, String username) {}
}
