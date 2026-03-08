package com.claiminsight360.controller;

import com.claiminsight360.entity.ClaimRaw;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.ClaimRawRepository;
import com.claiminsight360.repository.DataFeedRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngestionController.class)
@Import(GlobalExceptionHandler.class)
class IngestionControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataFeedRepository dataFeedRepository;

    @MockBean
    private ClaimRawRepository claimRawRepository;

    @Test
    void ingestClaimReturnsCreated() throws Exception {
        when(claimRawRepository.save(any(ClaimRaw.class))).thenReturn(ClaimRaw.builder()
                .rawId(22L)
                .claimId("CLM-22")
                .payloadJson("{\"source\":\"core\"}")
                .ingestedDate(Instant.parse("2026-03-07T00:00:00Z"))
                .build());

        String payload = """
                {
                  "claimId":"CLM-22",
                  "payloadJson":"{\\"source\\":\\"core\\"}"
                }
                """;

        mockMvc.perform(post("/api/ingestion/claims/raw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimId").value("CLM-22"));
    }

    @Test
    void ingestClaimValidationFailureReturnsBadRequest() throws Exception {
        String payload = """
                {
                  "claimId":"",
                  "payloadJson":"x"
                }
                """;

        mockMvc.perform(post("/api/ingestion/claims/raw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
