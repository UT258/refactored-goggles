package com.claiminsight360.controller;

import com.claiminsight360.entity.AdjusterPerformance;
import com.claiminsight360.entity.SlaViolation;
import com.claiminsight360.repository.AdjusterPerformanceRepository;
import com.claiminsight360.repository.SlaViolationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/operations")
@CrossOrigin(origins = "*")
public class OperationsController {
    private final AdjusterPerformanceRepository performanceRepository;
    private final SlaViolationRepository violationRepository;

    public OperationsController(AdjusterPerformanceRepository performanceRepository, SlaViolationRepository violationRepository) {
        this.performanceRepository = performanceRepository;
        this.violationRepository = violationRepository;
    }

    @PostMapping("/adjuster-performance")
    @ResponseStatus(HttpStatus.CREATED)
    public AdjusterPerformanceResponse createPerformance(@Valid @RequestBody AdjusterPerformanceRequest request) {
        AdjusterPerformance performance = performanceRepository.save(AdjusterPerformance.builder()
                .adjusterId(request.adjusterId())
                .claimsHandled(request.claimsHandled())
                .avgTat(request.avgTat())
                .qualityScore(request.qualityScore())
                .period(request.period())
                .build());
        return toPerformanceResponse(performance);
    }

    @GetMapping("/adjuster-performance")
    public List<AdjusterPerformanceResponse> adjusterPerformance() {
        return performanceRepository.findAll().stream().map(this::toPerformanceResponse).toList();
    }

    @PostMapping("/sla-violations")
    @ResponseStatus(HttpStatus.CREATED)
    public SlaViolationResponse createViolation(@Valid @RequestBody SlaViolationRequest request) {
        SlaViolation violation = violationRepository.save(SlaViolation.builder()
                .claimId(request.claimId())
                .violationType(request.violationType())
                .violationDate(request.violationDate() == null ? LocalDate.now() : request.violationDate())
                .build());
        return toViolationResponse(violation);
    }

    @GetMapping("/sla-violations")
    public List<SlaViolationResponse> violations() {
        return violationRepository.findAll().stream().map(this::toViolationResponse).toList();
    }

    private AdjusterPerformanceResponse toPerformanceResponse(AdjusterPerformance performance) {
        return new AdjusterPerformanceResponse(
                performance.getPerfId(),
                performance.getAdjusterId(),
                performance.getClaimsHandled(),
                performance.getAvgTat(),
                performance.getQualityScore(),
                performance.getPeriod()
        );
    }

    private SlaViolationResponse toViolationResponse(SlaViolation violation) {
        return new SlaViolationResponse(
                violation.getViolationId(),
                violation.getClaimId(),
                violation.getViolationType(),
                violation.getViolationDate()
        );
    }

    public record AdjusterPerformanceRequest(@NotBlank String adjusterId, @NotNull Integer claimsHandled,
                                             @NotNull Double avgTat, @NotNull Double qualityScore,
                                             @NotBlank String period) {
    }

    public record AdjusterPerformanceResponse(Long perfId, String adjusterId, Integer claimsHandled, Double avgTat,
                                              Double qualityScore, String period) {
    }

    public record SlaViolationRequest(@NotBlank String claimId, @NotBlank String violationType, LocalDate violationDate) {
    }

    public record SlaViolationResponse(Long violationId, String claimId, String violationType, LocalDate violationDate) {
    }
}
