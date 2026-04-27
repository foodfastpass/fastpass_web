package com.fastpass.user.controller;

import com.fastpass.common.response.CommonResponse;
import com.fastpass.user.dto.UserResponse;
import com.fastpass.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public CommonResponse<UserResponse> getCurrentUser() {
        return CommonResponse.success("현재 로그인 사용자 조회 성공", userService.getCurrentUser());
    }
}
