package com.claiminsight360.controller;

import com.claiminsight360.entity.AnalyticsReport;
import com.claiminsight360.repository.AnalyticsReportRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {
    private final AnalyticsReportRepository reportRepository;

    public DashboardController(AnalyticsReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public AnalyticsReportResponse createReport(@Valid @RequestBody AnalyticsReportRequest request) {
        AnalyticsReport report = reportRepository.save(AnalyticsReport.builder()
                .scope(request.scope())
                .metrics(request.metrics())
                .generatedDate(request.generatedDate() == null ? LocalDate.now() : request.generatedDate())
                .build());
        return toResponse(report);
    }

    @GetMapping("/reports")
    public List<AnalyticsReportResponse> reports() {
        return reportRepository.findAll().stream().map(this::toResponse).toList();
    }

    private AnalyticsReportResponse toResponse(AnalyticsReport report) {
        return new AnalyticsReportResponse(
                report.getReportId(),
                report.getScope(),
                report.getMetrics(),
                report.getGeneratedDate()
        );
    }

    public record AnalyticsReportRequest(@NotBlank String scope, @NotBlank String metrics, LocalDate generatedDate) {
    }

    public record AnalyticsReportResponse(Long reportId, String scope, String metrics, LocalDate generatedDate) {
    }
}
