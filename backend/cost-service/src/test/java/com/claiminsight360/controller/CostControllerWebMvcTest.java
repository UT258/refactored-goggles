package com.claiminsight360.controller;

import com.claiminsight360.entity.ClaimCost;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.AgingRecordRepository;
import com.claiminsight360.repository.ClaimCostRepository;
import com.claiminsight360.repository.ClaimReserveRepository;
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

@WebMvcTest(CostController.class)
@Import(GlobalExceptionHandler.class)
class CostControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClaimCostRepository costRepository;

    @MockBean
    private ClaimReserveRepository reserveRepository;

    @MockBean
    private AgingRecordRepository agingRepository;

    @Test
    void createClaimCostReturnsCreated() throws Exception {
        when(costRepository.save(any(ClaimCost.class))).thenReturn(ClaimCost.builder()
                .costId(7L)
                .claimId("CLM-7")
                .costType("LEGAL")
                .amount(1200.0)
                .costDate(LocalDate.of(2026, 3, 7))
                .build());

        String payload = """
                {
                  "claimId":"CLM-7",
                  "costType":"LEGAL",
                  "amount":1200.0
                }
                """;

        mockMvc.perform(post("/api/costs/claim-costs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.costId").value(7));
    }
}
