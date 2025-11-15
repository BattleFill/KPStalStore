package com.stalstore.api.admin;

import com.stalstore.api.users.UserEntity;
import com.stalstore.api.users.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) { this.userRepository = userRepository; }

    @GetMapping
    public List<UserEntity> list() { return userRepository.findAll(); }

    @PostMapping("/{id}/role")
    public ResponseEntity<UserEntity> setRole(@PathVariable long id, @RequestBody Map<String, String> body) {
        String role = body.getOrDefault("role", "USER");
        return userRepository.findById(id)
                .map(u -> { u.setRole(role); return ResponseEntity.ok(userRepository.save(u)); })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<UserEntity> setEnabled(@PathVariable long id, @RequestParam boolean enabled) {
        return userRepository.findById(id)
                .map(u -> { u.setEnabled(enabled); return ResponseEntity.ok(userRepository.save(u)); })
                .orElse(ResponseEntity.notFound().build());
    }
}









