package com.claiminsight360.controller;

import com.claiminsight360.entity.RiskScore;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.RiskIndicatorRepository;
import com.claiminsight360.repository.RiskScoreRepository;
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

@WebMvcTest(FraudController.class)
@Import(GlobalExceptionHandler.class)
class FraudControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RiskIndicatorRepository indicatorRepository;

    @MockBean
    private RiskScoreRepository scoreRepository;

    @Test
    void createScoreReturnsCreated() throws Exception {
        when(scoreRepository.save(any(RiskScore.class))).thenReturn(RiskScore.builder()
                .scoreId(9L)
                .claimId("CLM-9")
                .scoreValue(82.4)
                .computedDate(LocalDate.of(2026, 3, 7))
                .build());

        String payload = """
                {
                  "claimId":"CLM-9",
                  "scoreValue":82.4
                }
                """;

        mockMvc.perform(post("/api/fraud/scores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.scoreId").value(9));
    }
}
