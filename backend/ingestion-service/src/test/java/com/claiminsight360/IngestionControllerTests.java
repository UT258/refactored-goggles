package com.claiminsight360;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IngestionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ingestAndListClaimRawWorks() throws Exception {
        String payload = """
                {
                  "claimId":"CLM-1001",
                  "payloadJson":"{\\\"source\\\":\\\"core\\\"}"
                }
                """;

        mockMvc.perform(post("/api/ingestion/claims/raw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimId").value("CLM-1001"));

        mockMvc.perform(get("/api/ingestion/claims/raw").param("claimId", "CLM-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimId").value("CLM-1001"));
    }
}
