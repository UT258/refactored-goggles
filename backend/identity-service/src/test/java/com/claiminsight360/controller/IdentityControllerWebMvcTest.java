package com.claiminsight360.controller;

import com.claiminsight360.entity.AuditLog;
import com.claiminsight360.entity.Role;
import com.claiminsight360.entity.User;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.AuditLogRepository;
import com.claiminsight360.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IdentityController.class)
@Import(GlobalExceptionHandler.class)
class IdentityControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private AuditLogRepository auditLogRepository;

    @Test
    void registerReturnsCreatedUserDto() throws Exception {
        when(userRepository.findByEmail("new.user@ci360.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(User.builder()
                .userId(100L)
                .name("New User")
                .role(Role.ANALYST)
                .email("new.user@ci360.com")
                .phone("9999999999")
                .password("secret123")
                .build());
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String payload = """
                {
                  "name":"New User",
                  "role":"ANALYST",
                  "email":"new.user@ci360.com",
                  "phone":"9999999999",
                  "password":"secret123"
                }
                """;

        mockMvc.perform(post("/api/identity/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(100))
                .andExpect(jsonPath("$.email").value("new.user@ci360.com"));
    }

    @Test
    void duplicateRegisterReturnsConflict() throws Exception {
        when(userRepository.findByEmail("new.user@ci360.com")).thenReturn(Optional.of(User.builder().userId(1L).build()));

        String payload = """
                {
                  "name":"New User",
                  "role":"ANALYST",
                  "email":"new.user@ci360.com",
                  "phone":"9999999999",
                  "password":"secret123"
                }
                """;

        mockMvc.perform(post("/api/identity/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }
}
