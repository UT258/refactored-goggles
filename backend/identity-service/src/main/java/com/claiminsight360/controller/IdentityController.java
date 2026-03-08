package com.claiminsight360.controller;

import com.claiminsight360.dto.LoginRequest;
import com.claiminsight360.dto.RegisterRequest;
import com.claiminsight360.entity.AuditLog;
import com.claiminsight360.entity.User;
import com.claiminsight360.repository.AuditLogRepository;
import com.claiminsight360.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/identity")
@CrossOrigin(origins = "*")
public class IdentityController {
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public IdentityController(UserRepository userRepository, AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        User user = userRepository.save(User.builder()
                .name(request.name())
                .role(request.role())
                .email(request.email())
                .phone(request.phone())
                .password(request.password())
                .build());

        auditLogRepository.save(AuditLog.builder()
                .userId(user.getUserId())
                .action("REGISTER")
                .resource("USER")
                .timestamp(Instant.now())
                .metadata("Self registration")
                .build());

        return toUserResponse(user);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .filter(u -> u.getPassword().equals(request.password()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        auditLogRepository.save(AuditLog.builder()
                .userId(user.getUserId())
                .action("LOGIN")
                .resource("AUTH")
                .timestamp(Instant.now())
                .metadata("Login success")
                .build());

        return new LoginResponse(
                "demo-token-" + user.getUserId(),
                user.getUserId(),
                user.getRole().name(),
                user.getName()
        );
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .toList();
    }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> auditLogs() {
        return auditLogRepository.findAll().stream()
                .map(this::toAuditLogResponse)
                .toList();
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getName(),
                user.getRole().name(),
                user.getEmail(),
                user.getPhone()
        );
    }

    private AuditLogResponse toAuditLogResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getAuditId(),
                log.getUserId(),
                log.getAction(),
                log.getResource(),
                log.getTimestamp(),
                log.getMetadata()
        );
    }

    public record UserResponse(Long userId, String name, String role, String email, String phone) {
    }

    public record LoginResponse(String token, Long userId, String role, String name) {
    }

    public record AuditLogResponse(Long auditId, Long userId, String action, String resource, Instant timestamp,
                                   String metadata) {
    }
}
