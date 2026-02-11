package com.movie.auth.service;

import com.movie.auth.dto.AuthDtos;
import com.movie.auth.exception.AuthException;
import com.movie.auth.exception.UserException;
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

/**
 * 认证服务。
 * <p>
 * 处理用户认证相关的业务逻辑，包括用户注册、登录、登出、Token刷新等功能。
 * 使用 JWT 进行身份验证，Redis 存储登录失败计数和刷新令牌。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 构造认证服务。
     *
     * @param userRepository 用户数据仓库
     * @param jwtService     JWT服务
     * @param redisTemplate  Redis模板
     */
    public AuthService(UserRepository userRepository, JwtService jwtService, StringRedisTemplate redisTemplate) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 用户注册。
     * <p>
     * 验证输入信息，检查用户名和邮箱是否已存在，创建新用户并保存。
     * 如果用户名为 "admin"，则自动赋予管理员角色。
     *
     * @param req 注册请求，包含用户名、密码、邮箱
     * @throws UserException 当缺少必填字段、用户名已存在或邮箱已存在时抛出
     */
    public void register(AuthDtos.RegisterReq req) {
        if (req.username == null || req.password == null || req.email == null) {
            throw new UserException("missing required fields");
        }
        if (userRepository.findByUsername(req.username).isPresent()) {
            throw new UserException("username already exists");
        }
        if (userRepository.findByEmail(req.email).isPresent()) {
            throw new UserException("email already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(req.username);
        user.setEmail(req.email);
        user.setPasswordHash(encoder.encode(req.password));
        if ("admin".equalsIgnoreCase(req.username)) {
            user.setRole("ROLE_ADMIN");
        }
        userRepository.save(user);
    }

    /**
     * 用户登录。
     * <p>
     * 验证用户名密码，登录失败5次后账户会被临时锁定15分钟。
     * 登录成功后清除失败计数，生成访问令牌和刷新令牌。
     *
     * @param req 登录请求，包含用户名、密码、设备ID
     * @return Token响应，包含访问令牌、刷新令牌和过期时间
     * @throws UserException 当账户被锁定时抛出
     * @throws AuthException 当用户名或密码错误时抛出
     */
    public AuthDtos.TokenResp login(AuthDtos.LoginReq req) {
        if (req.deviceId == null || req.deviceId.isBlank()) {
            req.deviceId = "web";
        }
        String failKey = "auth:login_fail:" + req.username;
        String failCount = redisTemplate.opsForValue().get(failKey);
        if (failCount != null && Integer.parseInt(failCount) >= 5) {
            throw new UserException("account temporarily locked, try later");
        }

        UserEntity user = userRepository.findByUsername(req.username)
                .orElseThrow(() -> new AuthException("invalid username or password"));
        if (!encoder.matches(req.password, user.getPasswordHash())) {
            Long count = redisTemplate.opsForValue().increment(failKey);
            if (count != null && count == 1) {
                redisTemplate.expire(failKey, Duration.ofMinutes(15));
            }
            throw new AuthException("invalid username or password");
        }

        redisTemplate.delete(failKey);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), req.deviceId);
        String refreshKey = "auth:refresh:" + user.getId() + ":" + req.deviceId;
        redisTemplate.opsForValue().set(refreshKey, refreshToken, Duration.ofSeconds(jwtService.getRefreshExpireSeconds()));
        return new AuthDtos.TokenResp(accessToken, refreshToken, jwtService.getAccessExpireSeconds());
    }

    /**
     * 刷新访问令牌。
     * <p>
     * 验证刷新令牌的有效性，从Redis中确认令牌是否有效，
     * 生成新的访问令牌和刷新令牌。
     *
     * @param req 刷新请求，包含刷新令牌
     * @return 新的Token响应
     * @throws AuthException 当令牌类型无效或刷新令牌不存在时抛出
     * @throws UserException 当用户不存在时抛出
     */
    public AuthDtos.TokenResp refresh(AuthDtos.RefreshReq req) {
        Claims claims = jwtService.parse(req.refreshToken);
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new AuthException("invalid token type");
        }
        Long userId = Long.valueOf(claims.getSubject());
        String deviceId = claims.get("deviceId", String.class);
        String refreshKey = "auth:refresh:" + userId + ":" + deviceId;
        String saved = redisTemplate.opsForValue().get(refreshKey);
        if (!req.refreshToken.equals(saved)) {
            throw new AuthException("refresh token not found");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserException("user not found"));
        String newAccess = jwtService.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String newRefresh = jwtService.generateRefreshToken(user.getId(), deviceId);
        redisTemplate.opsForValue().set(refreshKey, newRefresh, Duration.ofSeconds(jwtService.getRefreshExpireSeconds()));
        return new AuthDtos.TokenResp(newAccess, newRefresh, jwtService.getAccessExpireSeconds());
    }

    /**
     * 用户登出。
     * <p>
     * 将访问令牌加入黑名单，删除对应的刷新令牌。
     *
     * @param req 登出请求，包含访问令牌和设备ID
     */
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

    /**
     * 获取当前登录用户信息。
     * <p>
     * 从Authorization请求头中解析Token，查询用户信息。
     *
     * @param bearerToken HTTP请求头中的Authorization字段，格式为 "Bearer {token}"
     * @return 用户信息，包含ID、用户名、邮箱、角色
     * @throws AuthException 当Token格式错误或已被撤销时抛出
     * @throws UserException 当用户不存在时抛出
     */
    public Map<String, Object> me(String bearerToken) {
        Claims claims = jwtService.parse(extractToken(bearerToken));
        String jti = claims.getId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey("auth:blacklist:" + jti))) {
            throw new AuthException("token revoked");
        }

        Long userId = Long.valueOf(claims.getSubject());
        Optional<UserEntity> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new UserException("user not found");
        }
        return Map.of(
                "id", user.get().getId(),
                "username", user.get().getUsername(),
                "email", user.get().getEmail(),
                "role", user.get().getRole()
        );
    }

    /**
     * 从Bearer Token中提取JWT Token。
     *
     * @param bearer Authorization请求头值
     * @return JWT Token（去除 "Bearer " 前缀）
     * @throws AuthException 当Token格式错误时抛出
     */
    private String extractToken(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) {
            throw new AuthException("missing bearer token");
        }
        return bearer.substring(7);
    }
}
