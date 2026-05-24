package com.community.groupbuy.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.community.groupbuy.common.BizException;
import com.community.groupbuy.domain.UserRole;
import com.community.groupbuy.dto.LoginRequest;
import com.community.groupbuy.dto.LoginResponse;
import com.community.groupbuy.dto.WxLoginRequest;
import com.community.groupbuy.mapper.AppUserMapper;
import com.community.groupbuy.model.AppUser;
import com.community.groupbuy.security.TokenService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AppUserMapper userMapper;
    private final TokenService tokenService;
    private final Optional<WxMaService> wxMaService;
    private final boolean wxLoginEnabled;

    public AuthService(
            AppUserMapper userMapper,
            TokenService tokenService,
            Optional<WxMaService> wxMaService,
            @Value("${group-buy.wx.miniapp.enabled:false}") boolean wxLoginEnabled
    ) {
        this.userMapper = userMapper;
        this.tokenService = tokenService;
        this.wxMaService = wxMaService;
        this.wxLoginEnabled = wxLoginEnabled;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new BizException("Username is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BizException("Password is required");
        }
        AppUser user = userMapper.selectOne(Wrappers.<AppUser>lambdaQuery()
                .eq(AppUser::getUsername, request.getUsername()));
        if (user == null || !user.getPasswordHash().equals(tokenService.hashPassword(user.getSalt(), request.getPassword()))) {
            throw new BizException(401, "Username or password is incorrect");
        }
        String token = tokenService.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
    }

    @Transactional
    public LoginResponse wxLogin(WxLoginRequest request) {
        if (!wxLoginEnabled || wxMaService.isEmpty()) {
            throw new BizException(400, "WeChat miniapp login is not enabled");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new BizException("WeChat login code is required");
        }
        try {
            WxMaJscode2SessionResult session = wxMaService.get().getUserService().getSessionInfo(request.getCode());
            String openid = session.getOpenid();
            AppUser user = userMapper.selectOne(Wrappers.<AppUser>lambdaQuery()
                    .eq(AppUser::getOpenid, openid));
            if (user == null) {
                String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
                String username = "wx_" + openid.substring(0, Math.min(12, openid.length()));
                user = new AppUser(
                        null,
                        username,
                        tokenService.hashPassword(salt, UUID.randomUUID().toString()),
                        salt,
                        UserRole.USER,
                        openid
                );
                userMapper.insert(user);
            }
            String token = tokenService.createToken(user.getId(), user.getUsername(), user.getRole());
            return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
        } catch (Exception exception) {
            throw new BizException(401, "WeChat login failed: " + exception.getMessage());
        }
    }
}
