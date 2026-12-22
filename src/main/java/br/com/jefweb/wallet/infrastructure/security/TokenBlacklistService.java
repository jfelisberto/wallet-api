package br.com.jefweb.wallet.infrastructure.security;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String JTI_PREFIX = "wallet:auth:revoked:jti:";
    private static final String USER_CUTOFF_PREFIX = "wallet:auth:valid_after:user:";

    private final StringRedisTemplate redisTemplate;

    public void revokeToken(Claims claims) {
        String jti = claims.getId();
        if (jti == null || jti.isBlank() || claims.getExpiration() == null) {
            return;
        }

        Duration ttl = Duration.between(Instant.now(), claims.getExpiration().toInstant());
        if (ttl.isZero() || ttl.isNegative()) {
            return;
        }

        redisTemplate.opsForValue().set(JTI_PREFIX + jti, "1", ttl);
    }

    public boolean isJtiRevoked(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }

        return Boolean.TRUE.equals(redisTemplate.hasKey(JTI_PREFIX + jti));
    }

    public void revokeAllForUser(UUID userId, Duration sessionTtl) {
        long nowEpochSec = Instant.now().getEpochSecond();
        redisTemplate.opsForValue().set(
            USER_CUTOFF_PREFIX + userId,
            String.valueOf(nowEpochSec),
            sessionTtl
        );
    }

    public boolean isTokenIssuedBeforeUserLogout(UUID userId, Claims claims) {
        if (claims.getIssuedAt() == null) {
            return  false;
        }

        String rawCutoff = redisTemplate.opsForValue().get(USER_CUTOFF_PREFIX + userId);
        if (rawCutoff == null) {
            return false;
        }

        Long cutoffSec = Long.parseLong(rawCutoff);
        Long iatSec = claims.getIssuedAt().toInstant().getEpochSecond();

        return iatSec < cutoffSec;
    }
}
