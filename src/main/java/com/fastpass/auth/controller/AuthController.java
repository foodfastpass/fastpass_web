package com.fastpass.auth.controller;

import com.fastpass.auth.dto.LoginRequest;
import com.fastpass.auth.dto.LoginResponse;
import com.fastpass.auth.dto.SignupRequest;
import com.fastpass.auth.service.AuthService;
import com.fastpass.common.response.CommonResponse;
import com.fastpass.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public CommonResponse<UserResponse> signup(@Valid @RequestBody SignupRequest request) {
        return CommonResponse.success("회원가입 성공", authService.signup(request));
    }

    @PostMapping("/login")
    public CommonResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return CommonResponse.success("로그인 성공", authService.login(request));
    }
}
