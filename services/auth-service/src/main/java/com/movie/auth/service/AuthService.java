package com.movie.auth.service;

import com.movie.auth.dto.AuthDtos;
import com.movie.auth.model.UserEntity;
import com.movie.auth.repo.UserRepository;
import com.movie.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtService jwtService, StringRedisTemplate redisTemplate) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.redisTemplate = redisTemplate;
    }

    public void register(AuthDtos.RegisterReq req) {
        if (req.username == null || req.password == null || req.email == null) {
            throw new RuntimeException("missing required fields");
        }
        if (userRepository.findByUsername(req.username).isPresent()) {
            throw new RuntimeException("username already exists");
        }
        if (userRepository.findByEmail(req.email).isPresent()) {
            throw new RuntimeException("email already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(req.username);
        user.setEmail(req.email);
        user.setPasswordHash(encoder.encode(req.password));
        if ("admin".equalsIgnoreCase(req.username)) {
            user.setRole("ADMIN");
        }
        userRepository.save(user);
    }

    public AuthDtos.TokenResp login(AuthDtos.LoginReq req) {
        if (req.deviceId == null || req.deviceId.isBlank()) {
            req.deviceId = "web";
        }
        String failKey = "auth:login_fail:" + req.username;
        String failCount = redisTemplate.opsForValue().get(failKey);
        if (failCount != null && Integer.parseInt(failCount) >= 5) {
            throw new RuntimeException("account temporarily locked, try later");
        }

        UserEntity user = userRepository.findByUsername(req.username)
                .orElseThrow(() -> new RuntimeException("invalid username or password"));
        if (!encoder.matches(req.password, user.getPasswordHash())) {
            Long count = redisTemplate.opsForValue().increment(failKey);
            if (count != null && count == 1) {
                redisTemplate.expire(failKey, Duration.ofMinutes(15));
            }
            throw new RuntimeException("invalid username or password");
        }

        redisTemplate.delete(failKey);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), req.deviceId);
        String refreshKey = "auth:refresh:" + user.getId() + ":" + req.deviceId;
        redisTemplate.opsForValue().set(refreshKey, refreshToken, Duration.ofSeconds(jwtService.getRefreshExpireSeconds()));
        return new AuthDtos.TokenResp(accessToken, refreshToken, jwtService.getAccessExpireSeconds());
    }

    public AuthDtos.TokenResp refresh(AuthDtos.RefreshReq req) {
        Claims claims = jwtService.parse(req.refreshToken);
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new RuntimeException("invalid token type");
        }
        Long userId = Long.valueOf(claims.getSubject());
        String deviceId = claims.get("deviceId", String.class);
        String refreshKey = "auth:refresh:" + userId + ":" + deviceId;
        String saved = redisTemplate.opsForValue().get(refreshKey);
        if (!req.refreshToken.equals(saved)) {
            throw new RuntimeException("refresh token not found");
        }

        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("user not found"));
        String newAccess = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String newRefresh = jwtService.generateRefreshToken(user.getId(), deviceId);
        redisTemplate.opsForValue().set(refreshKey, newRefresh, Duration.ofSeconds(jwtService.getRefreshExpireSeconds()));
        return new AuthDtos.TokenResp(newAccess, newRefresh, jwtService.getAccessExpireSeconds());
    }

    public void logout(AuthDtos.LogoutReq req) {
        Claims claims = jwtService.parse(req.accessToken);
        String jti = claims.getId();
        long expireAt = claims.getExpiration().getTime();
        long ttlMs = Math.max(expireAt - System.currentTimeMillis(), 0);
        redisTemplate.opsForValue().set("auth:blacklist:" + jti, "1", Duration.ofMillis(ttlMs));

        Long userId = Long.valueOf(claims.getSubject());
        String deviceId = req.deviceId == null || req.deviceId.isBlank() ? "web" : req.deviceId;
        redisTemplate.delete("auth:refresh:" + userId + ":" + deviceId);
    }

    public Map<String, Object> me(String bearerToken) {
        Claims claims = jwtService.parse(extractToken(bearerToken));
        String jti = claims.getId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey("auth:blacklist:" + jti))) {
            throw new RuntimeException("token revoked");
        }

        Long userId = Long.valueOf(claims.getSubject());
        Optional<UserEntity> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new RuntimeException("user not found");
        }
        return Map.of(
                "id", user.get().getId(),
                "username", user.get().getUsername(),
                "email", user.get().getEmail(),
                "role", user.get().getRole()
        );
    }

    private String extractToken(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) {
            throw new RuntimeException("missing bearer token");
        }
        return bearer.substring(7);
    }
}
