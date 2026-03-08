package com.claiminsight360.controller;

import com.claiminsight360.entity.DenialPattern;
import com.claiminsight360.entity.LeakageFlag;
import com.claiminsight360.repository.DenialPatternRepository;
import com.claiminsight360.repository.LeakageFlagRepository;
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
@RequestMapping("/api/denials")
@CrossOrigin(origins = "*")
public class DenialController {
    private final DenialPatternRepository denialPatternRepository;
    private final LeakageFlagRepository leakageFlagRepository;

    public DenialController(DenialPatternRepository denialPatternRepository, LeakageFlagRepository leakageFlagRepository) {
        this.denialPatternRepository = denialPatternRepository;
        this.leakageFlagRepository = leakageFlagRepository;
    }

    @PostMapping("/patterns")
    @ResponseStatus(HttpStatus.CREATED)
    public DenialPatternResponse createPattern(@Valid @RequestBody DenialPatternRequest request) {
        DenialPattern pattern = denialPatternRepository.save(DenialPattern.builder()
                .claimId(request.claimId())
                .denialCode(request.denialCode())
                .reason(request.reason())
                .occurrenceDate(request.occurrenceDate() == null ? LocalDate.now() : request.occurrenceDate())
                .build());
        return toPatternResponse(pattern);
    }

    @GetMapping("/patterns")
    public List<DenialPatternResponse> patterns() {
        return denialPatternRepository.findAll().stream().map(this::toPatternResponse).toList();
    }

    @PostMapping("/leakage")
    @ResponseStatus(HttpStatus.CREATED)
    public LeakageFlagResponse createLeakage(@Valid @RequestBody LeakageFlagRequest request) {
        LeakageFlag leakageFlag = leakageFlagRepository.save(LeakageFlag.builder()
                .claimId(request.claimId())
                .leakageType(request.leakageType())
                .estimatedLoss(request.estimatedLoss())
                .identifiedDate(request.identifiedDate() == null ? LocalDate.now() : request.identifiedDate())
                .build());
        return toLeakageResponse(leakageFlag);
    }

    @GetMapping("/leakage")
    public List<LeakageFlagResponse> leakage() {
        return leakageFlagRepository.findAll().stream().map(this::toLeakageResponse).toList();
    }

    private DenialPatternResponse toPatternResponse(DenialPattern pattern) {
        return new DenialPatternResponse(
                pattern.getPatternId(),
                pattern.getClaimId(),
                pattern.getDenialCode(),
                pattern.getReason(),
                pattern.getOccurrenceDate()
        );
    }

    private LeakageFlagResponse toLeakageResponse(LeakageFlag leakageFlag) {
        return new LeakageFlagResponse(
                leakageFlag.getLeakageId(),
                leakageFlag.getClaimId(),
                leakageFlag.getLeakageType(),
                leakageFlag.getEstimatedLoss(),
                leakageFlag.getIdentifiedDate()
        );
    }

    public record DenialPatternRequest(@NotBlank String claimId, @NotBlank String denialCode, @NotBlank String reason,
                                       LocalDate occurrenceDate) {
    }

    public record DenialPatternResponse(Long patternId, String claimId, String denialCode, String reason,
                                        LocalDate occurrenceDate) {
    }

    public record LeakageFlagRequest(@NotBlank String claimId, @NotBlank String leakageType, @NotNull Double estimatedLoss,
                                     LocalDate identifiedDate) {
    }

    public record LeakageFlagResponse(Long leakageId, String claimId, String leakageType, Double estimatedLoss,
                                      LocalDate identifiedDate) {
    }
}
