package com.stalstore.api.auth;

import com.stalstore.api.auth.dto.AuthDtos;
import com.stalstore.api.security.JwtService;
import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public void register(AuthDtos.RegisterRequest req) {
        UserEntity user = new UserEntity();
        user.setEmail(req.email.trim().toLowerCase());
        user.setUsername(req.username.trim());
        user.setPasswordHash(passwordEncoder.encode(req.password));
        userRepository.save(user);
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req) {
        String login = req.login.trim();
        UserEntity user = userRepository.findByEmail(login.toLowerCase())
                .or(() -> userRepository.findByUsername(login))
                .orElse(null);
        if (user == null || !passwordEncoder.matches(req.password, user.getPasswordHash())) {
            throw new IllegalArgumentException("invalid_credentials");
        }
        if (!user.isEnabled()) {
            throw new IllegalStateException("user_disabled");
        }
        String access = jwtService.generateAccessToken(user.getId().toString(), Map.of(
                "role", user.getRole(),
                "username", user.getUsername()
        ));
        String refresh = jwtService.generateRefreshToken(user.getId().toString());
        return new AuthDtos.TokenResponse(access, refresh);
    }
}


