package com.movie.movie.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtParser {
    private final SecretKey key;
    private final StringRedisTemplate redisTemplate;

    public JwtParser(@Value("${app.jwt.secret}") String secret, StringRedisTemplate redisTemplate) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.redisTemplate = redisTemplate;
    }

    public Claims parseBearer(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) {
            throw new RuntimeException("missing bearer token");
        }
        String token = bearer.substring(7);
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        String jti = claims.getId();
        if (jti != null && Boolean.TRUE.equals(redisTemplate.hasKey("auth:blacklist:" + jti))) {
            throw new RuntimeException("token revoked");
        }
        return claims;
    }
}
