package com.claiminsight360.controller;

import com.claiminsight360.entity.ClaimKpi;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.ClaimKpiRepository;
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

@WebMvcTest(MetricsController.class)
@Import(GlobalExceptionHandler.class)
class MetricsControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClaimKpiRepository claimKpiRepository;

    @Test
    void createKpiReturnsCreated() throws Exception {
        when(claimKpiRepository.save(any(ClaimKpi.class))).thenReturn(ClaimKpi.builder()
                .kpiId(11L)
                .claimId("C-11")
                .metricName("cycle_time")
                .metricValue(4.5)
                .metricDate(LocalDate.of(2026, 3, 7))
                .build());

        String payload = """
                {
                  "claimId":"C-11",
                  "metricName":"cycle_time",
                  "metricValue":4.5
                }
                """;

        mockMvc.perform(post("/api/metrics/kpis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kpiId").value(11));
    }
}
