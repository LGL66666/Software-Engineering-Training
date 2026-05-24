package com.community.groupbuy.controller;

import com.community.groupbuy.common.ApiResponse;
import com.community.groupbuy.dto.LoginRequest;
import com.community.groupbuy.dto.LoginResponse;
import com.community.groupbuy.dto.WxLoginRequest;
import com.community.groupbuy.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/wx-login")
    public ApiResponse<LoginResponse> wxLogin(@RequestBody WxLoginRequest request) {
        return ApiResponse.ok(authService.wxLogin(request));
    }
}
