package com.movie.auth.controller;

import com.movie.auth.dto.AuthDtos;
import com.movie.auth.dto.CommonResponse;
import com.movie.auth.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器。
 * <p>
 * 处理用户认证相关的HTTP请求，包括注册、登录、登出、Token刷新等功能。
 * 所有接口都返回统一的 {@link CommonResponse} 格式。
 *
 * @author MovieHub Team
 * @version 1.0.0
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * 构造认证控制器。
     *
     * @param authService 认证服务
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册。
     *
     * @param req 注册请求，包含用户名、密码、邮箱
     * @return 注册成功响应
     */
    @PostMapping("/register")
    public CommonResponse<String> register(@RequestBody AuthDtos.RegisterReq req) {
        authService.register(req);
        return CommonResponse.ok("registered");
    }

    /**
     * 用户登录。
     *
     * @param req 登录请求，包含用户名、密码、设备ID
     * @return Token响应，包含访问令牌和刷新令牌
     */
    @PostMapping("/login")
    public CommonResponse<AuthDtos.TokenResp> login(@RequestBody AuthDtos.LoginReq req) {
        return CommonResponse.ok(authService.login(req));
    }

    /**
     * 刷新访问令牌。
     *
     * @param req 刷新请求，包含刷新令牌
     * @return 新的Token响应
     */
    @PostMapping("/refresh")
    public CommonResponse<AuthDtos.TokenResp> refresh(@RequestBody AuthDtos.RefreshReq req) {
        return CommonResponse.ok(authService.refresh(req));
    }

    /**
     * 用户登出。
     *
     * @param req 登出请求，包含访问令牌和设备ID
     * @return 登出成功响应
     */
    @PostMapping("/logout")
    public CommonResponse<String> logout(@RequestBody AuthDtos.LogoutReq req) {
        authService.logout(req);
        return CommonResponse.ok("logged out");
    }

    /**
     * 获取当前登录用户信息。
     *
     * @param authorization HTTP请求头中的Authorization字段，格式为 "Bearer {token}"
     * @return 用户信息，包含ID、用户名、邮箱、角色
     */
    @GetMapping("/me")
    public CommonResponse<Map<String, Object>> me(@RequestHeader("Authorization") String authorization) {
        return CommonResponse.ok(authService.me(authorization));
    }
}
