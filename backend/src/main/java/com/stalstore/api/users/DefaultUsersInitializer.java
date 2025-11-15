package com.stalstore.api.users;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import jakarta.annotation.PostConstruct;

@Component
public class DefaultUsersInitializer {
    private final UserRepository userRepository;
    private static final String DEFAULT_PASSWORD = "password";
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DefaultUsersInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    @Transactional
    public void seedUsers() {
        ensureUserExists("admin@stalstore.app", "admin", "ADMIN");
        ensureUserExists("support@stalstore.app", "support", "SUPPORT");
    }

    private void ensureUserExists(String email, String username, String role) {
        userRepository.findByEmail(email).ifPresentOrElse(
                existing -> {
                    boolean needsUpdate = false;
                    if (!username.equals(existing.getUsername())) {
                        existing.setUsername(username);
                        needsUpdate = true;
                    }
                    if (!role.equals(existing.getRole())) {
                        existing.setRole(role);
                        needsUpdate = true;
                    }
                    if (!existing.isEnabled()) {
                        existing.setEnabled(true);
                        needsUpdate = true;
                    }
                    if (!passwordEncoder.matches(DEFAULT_PASSWORD, existing.getPasswordHash())) {
                        existing.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
                        needsUpdate = true;
                    }
                    if (needsUpdate) {
                        userRepository.save(existing);
                    }
                },
                () -> {
                    UserEntity user = new UserEntity();
                    user.setEmail(email);
                    user.setUsername(username);
                    user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
                    user.setRole(role);
                    user.setEnabled(true);
                    userRepository.save(user);
                }
        );
    }
}
