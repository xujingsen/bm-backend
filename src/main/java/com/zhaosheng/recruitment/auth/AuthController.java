package com.zhaosheng.recruitment.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhaosheng.recruitment.common.ApiResponse;
import com.zhaosheng.recruitment.common.BusinessException;
import com.zhaosheng.recruitment.security.JwtTokenProvider;
import com.zhaosheng.recruitment.user.SysUser;
import com.zhaosheng.recruitment.user.SysUserMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final SysUserMapper userMapper;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider tokenProvider,
                          SysUserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userMapper = userMapper;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            SysUser user = findByUsername(authentication.getName());
            String token = tokenProvider.createToken(user.getUsername(), user.getRole());
            return ApiResponse.success(new LoginResponse(
                    token,
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getRole()
            ));
        } catch (AuthenticationException exception) {
            throw new BusinessException(401, "账号或密码错误");
        }
    }

    @GetMapping("/me")
    public ApiResponse<LoginResponse> me(Authentication authentication) {
        SysUser user = findByUsername(authentication.getName());
        return ApiResponse.success(new LoginResponse(
                null,
                user.getUsername(),
                user.getDisplayName(),
                user.getRole()
        ));
    }

    private SysUser findByUsername(String username) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new BusinessException(401, "账号不存在");
        }
        return user;
    }
}

