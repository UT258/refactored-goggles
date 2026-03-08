package com.claiminsight360.controller;

import com.claiminsight360.entity.AnalyticsReport;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.AnalyticsReportRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@Import(GlobalExceptionHandler.class)
class DashboardControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnalyticsReportRepository reportRepository;

    @Test
    void createReportReturnsCreated() throws Exception {
        when(reportRepository.save(any(AnalyticsReport.class))).thenReturn(AnalyticsReport.builder()
                .reportId(14L)
                .scope("WEEKLY")
                .metrics("{\"kpi\":12}")
                .generatedDate(LocalDate.of(2026, 3, 7))
                .build());

        String payload = """
                {
                  "scope":"WEEKLY",
                  "metrics":"{\\"kpi\\":12}"
                }
                """;

        mockMvc.perform(post("/api/dashboard/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value(14));
    }
}
