package com.claiminsight360.controller;

import com.claiminsight360.entity.AdjusterPerformance;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.AdjusterPerformanceRepository;
import com.claiminsight360.repository.SlaViolationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OperationsController.class)
@Import(GlobalExceptionHandler.class)
class OperationsControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdjusterPerformanceRepository performanceRepository;

    @MockBean
    private SlaViolationRepository violationRepository;

    @Test
    void createAdjusterPerformanceReturnsCreated() throws Exception {
        when(performanceRepository.save(any(AdjusterPerformance.class))).thenReturn(AdjusterPerformance.builder()
                .perfId(5L)
                .adjusterId("A-1")
                .claimsHandled(25)
                .avgTat(3.2)
                .qualityScore(91.3)
                .period("2026-Q1")
                .build());

        String payload = """
                {
                  "adjusterId":"A-1",
                  "claimsHandled":25,
                  "avgTat":3.2,
                  "qualityScore":91.3,
                  "period":"2026-Q1"
                }
                """;

        mockMvc.perform(post("/api/operations/adjuster-performance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfId").value(5));
    }
}
