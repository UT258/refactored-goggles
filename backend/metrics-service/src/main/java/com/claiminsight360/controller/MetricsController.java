package com.claiminsight360.controller;

import com.claiminsight360.entity.ClaimKpi;
import com.claiminsight360.repository.ClaimKpiRepository;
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
@RequestMapping("/api/metrics")
@CrossOrigin(origins = "*")
public class MetricsController {
    private final ClaimKpiRepository claimKpiRepository;

    public MetricsController(ClaimKpiRepository claimKpiRepository) {
        this.claimKpiRepository = claimKpiRepository;
    }

    @PostMapping("/kpis")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimKpiResponse createKpi(@Valid @RequestBody ClaimKpiRequest request) {
        ClaimKpi kpi = claimKpiRepository.save(ClaimKpi.builder()
                .claimId(request.claimId())
                .metricName(request.metricName())
                .metricValue(request.metricValue())
                .metricDate(request.metricDate() == null ? LocalDate.now() : request.metricDate())
                .build());
        return toResponse(kpi);
    }

    @GetMapping("/kpis")
    public List<ClaimKpiResponse> kpis(@RequestParam(required = false) String claimId) {
        List<ClaimKpi> kpis;
        if (claimId == null || claimId.isBlank()) {
            kpis = claimKpiRepository.findAll();
        } else {
            kpis = claimKpiRepository.findByClaimId(claimId);
        }
        return kpis.stream().map(this::toResponse).toList();
    }

    private ClaimKpiResponse toResponse(ClaimKpi kpi) {
        return new ClaimKpiResponse(
                kpi.getKpiId(),
                kpi.getClaimId(),
                kpi.getMetricName(),
                kpi.getMetricValue(),
                kpi.getMetricDate()
        );
    }

    public record ClaimKpiRequest(@NotBlank String claimId, @NotBlank String metricName, @NotNull Double metricValue,
                                  LocalDate metricDate) {
    }

    public record ClaimKpiResponse(Long kpiId, String claimId, String metricName, Double metricValue,
                                   LocalDate metricDate) {
    }
}
