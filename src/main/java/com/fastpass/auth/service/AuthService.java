package com.fastpass.auth.service;

import com.fastpass.auth.dto.LoginRequest;
import com.fastpass.auth.dto.LoginResponse;
import com.fastpass.auth.dto.SignupRequest;
import com.fastpass.auth.jwt.JwtTokenProvider;
import com.fastpass.user.dto.UserResponse;
import com.fastpass.user.entity.User;
import com.fastpass.user.enums.UserRole;
import com.fastpass.user.enums.UserStatus;
import com.fastpass.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }

        UserRole role = request.getRole() == null ? UserRole.CUSTOMER : request.getRole();
        User user = User.create(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                request.getName(),
                request.getPhone(),
                role,
                UserStatus.ACTIVE
        );

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("활성 상태가 아닌 사용자입니다.");
        }

        String accessToken = jwtTokenProvider.generateToken(user);
        return LoginResponse.of(accessToken, user);
    }
}
