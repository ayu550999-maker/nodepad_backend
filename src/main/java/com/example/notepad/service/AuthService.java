package com.example.notepad.service;

import com.example.notepad.dto.AuthRequest;
import com.example.notepad.dto.AuthResponse;
import com.example.notepad.entity.AppUser;
import com.example.notepad.repository.UserRepository;
import com.example.notepad.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(AuthRequest request) {
        // 用户名唯一校验后加密密码，再创建账号。
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        AppUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    public AuthResponse login(AuthRequest request) {
        // 使用 BCrypt 比对密码，故意统一错误文案以避免泄露账号是否存在。
        AppUser user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(AppUser user) {
        // 注册和登录共用的会话响应组装逻辑。
        return new AuthResponse(user.getId(), user.getUsername(), jwtService.createToken(user));
    }
}
