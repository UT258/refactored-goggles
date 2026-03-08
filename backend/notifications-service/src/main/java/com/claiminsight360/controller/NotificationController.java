package com.claiminsight360.controller;

import com.claiminsight360.entity.Notification;
import com.claiminsight360.entity.NotificationStatus;
import com.claiminsight360.repository.NotificationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {
    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse create(@Valid @RequestBody NotificationRequest request) {
        Notification notification = notificationRepository.save(Notification.builder()
                .userId(request.userId())
                .message(request.message())
                .category(request.category())
                .status(request.status() == null ? NotificationStatus.UNREAD : request.status())
                .createdDate(LocalDateTime.now())
                .build());
        return toResponse(notification);
    }

    @GetMapping
    public List<NotificationResponse> list(@RequestParam(required = false) Long userId,
                                           @RequestParam(required = false) NotificationStatus status) {
        List<Notification> notifications;
        if (userId != null) {
            notifications = notificationRepository.findByUserId(userId);
        } else if (status != null) {
            notifications = notificationRepository.findByStatus(status);
        } else {
            notifications = notificationRepository.findAll();
        }
        return notifications.stream().map(this::toResponse).toList();
    }

    @PatchMapping("/{id}/status")
    public NotificationResponse updateStatus(@PathVariable Long id, @RequestParam NotificationStatus status) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        notification.setStatus(status);
        return toResponse(notificationRepository.save(notification));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getUserId(),
                notification.getMessage(),
                notification.getCategory(),
                notification.getStatus(),
                notification.getCreatedDate()
        );
    }

    public record NotificationRequest(@NotNull Long userId, @NotBlank String message, @NotBlank String category,
                                      NotificationStatus status) {
    }

    public record NotificationResponse(Long notificationId, Long userId, String message, String category,
                                       NotificationStatus status, LocalDateTime createdDate) {
    }
}
