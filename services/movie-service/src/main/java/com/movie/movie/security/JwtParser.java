package com.movie.movie.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtParser {
    private final SecretKey key;

    public JwtParser(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims parseBearer(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) {
            throw new RuntimeException("missing bearer token");
        }
        String token = bearer.substring(7);
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
