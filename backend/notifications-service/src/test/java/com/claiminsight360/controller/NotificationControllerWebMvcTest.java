package com.claiminsight360.controller;

import com.claiminsight360.entity.Notification;
import com.claiminsight360.entity.NotificationStatus;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import(GlobalExceptionHandler.class)
class NotificationControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationRepository notificationRepository;

    @Test
    void createNotificationReturnsCreated() throws Exception {
        when(notificationRepository.save(any(Notification.class))).thenReturn(Notification.builder()
                .notificationId(19L)
                .userId(1L)
                .message("High risk claim")
                .category("ALERT")
                .status(NotificationStatus.UNREAD)
                .createdDate(LocalDateTime.of(2026, 3, 7, 10, 0))
                .build());

        String payload = """
                {
                  "userId":1,
                  "message":"High risk claim",
                  "category":"ALERT",
                  "status":"UNREAD"
                }
                """;

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.notificationId").value(19));
    }

    @Test
    void updateStatusReturnsNotFoundWhenMissing() throws Exception {
        when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/api/notifications/999/status").param("status", "READ")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notification not found"));
    }
}
