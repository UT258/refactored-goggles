package com.claiminsight360.controller;

import com.claiminsight360.entity.RiskIndicator;
import com.claiminsight360.entity.RiskScore;
import com.claiminsight360.repository.RiskIndicatorRepository;
import com.claiminsight360.repository.RiskScoreRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/fraud")
@CrossOrigin(origins = "*")
public class FraudController {
    private final RiskIndicatorRepository indicatorRepository;
    private final RiskScoreRepository scoreRepository;

    public FraudController(RiskIndicatorRepository indicatorRepository, RiskScoreRepository scoreRepository) {
        this.indicatorRepository = indicatorRepository;
        this.scoreRepository = scoreRepository;
    }

    @PostMapping("/indicators")
    @ResponseStatus(HttpStatus.CREATED)
    public RiskIndicatorResponse createIndicator(@Valid @RequestBody RiskIndicatorRequest request) {
        RiskIndicator indicator = indicatorRepository.save(RiskIndicator.builder()
                .claimId(request.claimId())
                .indicatorType(request.indicatorType())
                .severity(request.severity())
                .triggeredDate(request.triggeredDate() == null ? LocalDate.now() : request.triggeredDate())
                .build());
        return toIndicatorResponse(indicator);
    }

    @GetMapping("/indicators")
    public List<RiskIndicatorResponse> indicators() {
        return indicatorRepository.findAll().stream()
                .map(this::toIndicatorResponse)
                .toList();
    }

    @PostMapping("/scores")
    @ResponseStatus(HttpStatus.CREATED)
    public RiskScoreResponse createScore(@Valid @RequestBody RiskScoreRequest request) {
        RiskScore score = scoreRepository.save(RiskScore.builder()
                .claimId(request.claimId())
                .scoreValue(request.scoreValue())
                .computedDate(request.computedDate() == null ? LocalDate.now() : request.computedDate())
                .build());
        return toScoreResponse(score);
    }

    @GetMapping("/scores")
    public List<RiskScoreResponse> scores(@RequestParam(required = false) String claimId) {
        List<RiskScore> scores;
        if (claimId == null || claimId.isBlank()) {
            scores = scoreRepository.findAll();
        } else {
            scores = scoreRepository.findByClaimId(claimId);
        }
        return scores.stream().map(this::toScoreResponse).toList();
    }

    private RiskIndicatorResponse toIndicatorResponse(RiskIndicator indicator) {
        return new RiskIndicatorResponse(
                indicator.getIndicatorId(),
                indicator.getClaimId(),
                indicator.getIndicatorType(),
                indicator.getSeverity(),
                indicator.getTriggeredDate()
        );
    }

    private RiskScoreResponse toScoreResponse(RiskScore score) {
        return new RiskScoreResponse(
                score.getScoreId(),
                score.getClaimId(),
                score.getScoreValue(),
                score.getComputedDate()
        );
    }

    public record RiskIndicatorRequest(@NotBlank String claimId, @NotBlank String indicatorType, @NotBlank String severity,
                                       LocalDate triggeredDate) {
    }

    public record RiskIndicatorResponse(Long indicatorId, String claimId, String indicatorType, String severity,
                                        LocalDate triggeredDate) {
    }

    public record RiskScoreRequest(@NotBlank String claimId, @NotNull Double scoreValue, LocalDate computedDate) {
    }

    public record RiskScoreResponse(Long scoreId, String claimId, Double scoreValue, LocalDate computedDate) {
    }
}
