package com.movie.auth.controller;

import com.movie.auth.dto.AuthDtos;
import com.movie.auth.dto.CommonResponse;
import com.movie.auth.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public CommonResponse<String> register(@RequestBody AuthDtos.RegisterReq req) {
        authService.register(req);
        return CommonResponse.ok("registered");
    }

    @PostMapping("/login")
    public CommonResponse<AuthDtos.TokenResp> login(@RequestBody AuthDtos.LoginReq req) {
        return CommonResponse.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public CommonResponse<AuthDtos.TokenResp> refresh(@RequestBody AuthDtos.RefreshReq req) {
        return CommonResponse.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    public CommonResponse<String> logout(@RequestBody AuthDtos.LogoutReq req) {
        authService.logout(req);
        return CommonResponse.ok("logged out");
    }

    @GetMapping("/me")
    public CommonResponse<Map<String, Object>> me(@RequestHeader("Authorization") String authorization) {
        return CommonResponse.ok(authService.me(authorization));
    }
}
