package com.claiminsight360.controller;

import com.claiminsight360.entity.DenialPattern;
import com.claiminsight360.exception.GlobalExceptionHandler;
import com.claiminsight360.repository.DenialPatternRepository;
import com.claiminsight360.repository.LeakageFlagRepository;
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

@WebMvcTest(DenialController.class)
@Import(GlobalExceptionHandler.class)
class DenialControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DenialPatternRepository denialPatternRepository;

    @MockBean
    private LeakageFlagRepository leakageFlagRepository;

    @Test
    void createPatternReturnsCreated() throws Exception {
        when(denialPatternRepository.save(any(DenialPattern.class))).thenReturn(DenialPattern.builder()
                .patternId(3L)
                .claimId("CLM-3")
                .denialCode("D001")
                .reason("Missing docs")
                .occurrenceDate(LocalDate.of(2026, 3, 7))
                .build());

        String payload = """
                {
                  "claimId":"CLM-3",
                  "denialCode":"D001",
                  "reason":"Missing docs"
                }
                """;

        mockMvc.perform(post("/api/denials/patterns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patternId").value(3));
    }
}
