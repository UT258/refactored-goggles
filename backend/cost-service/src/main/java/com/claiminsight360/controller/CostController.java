package com.claiminsight360.controller;

import com.claiminsight360.entity.AgingRecord;
import com.claiminsight360.entity.ClaimCost;
import com.claiminsight360.entity.ClaimReserve;
import com.claiminsight360.repository.AgingRecordRepository;
import com.claiminsight360.repository.ClaimCostRepository;
import com.claiminsight360.repository.ClaimReserveRepository;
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
@RequestMapping("/api/costs")
@CrossOrigin(origins = "*")
public class CostController {
    private final ClaimCostRepository costRepository;
    private final ClaimReserveRepository reserveRepository;
    private final AgingRecordRepository agingRepository;

    public CostController(ClaimCostRepository costRepository, ClaimReserveRepository reserveRepository, AgingRecordRepository agingRepository) {
        this.costRepository = costRepository;
        this.reserveRepository = reserveRepository;
        this.agingRepository = agingRepository;
    }

    @PostMapping("/claim-costs")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimCostResponse createCost(@Valid @RequestBody ClaimCostRequest request) {
        ClaimCost cost = costRepository.save(ClaimCost.builder()
                .claimId(request.claimId())
                .costType(request.costType())
                .amount(request.amount())
                .costDate(request.costDate() == null ? LocalDate.now() : request.costDate())
                .build());
        return toCostResponse(cost);
    }

    @GetMapping("/claim-costs")
    public List<ClaimCostResponse> claimCosts() {
        return costRepository.findAll().stream().map(this::toCostResponse).toList();
    }

    @PostMapping("/claim-reserves")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimReserveResponse createReserve(@Valid @RequestBody ClaimReserveRequest request) {
        ClaimReserve reserve = reserveRepository.save(ClaimReserve.builder()
                .claimId(request.claimId())
                .reserveAmount(request.reserveAmount())
                .updatedDate(request.updatedDate() == null ? LocalDate.now() : request.updatedDate())
                .build());
        return toReserveResponse(reserve);
    }

    @GetMapping("/claim-reserves")
    public List<ClaimReserveResponse> reserves() {
        return reserveRepository.findAll().stream().map(this::toReserveResponse).toList();
    }

    @PostMapping("/aging-records")
    @ResponseStatus(HttpStatus.CREATED)
    public AgingRecordResponse createAging(@Valid @RequestBody AgingRecordRequest request) {
        AgingRecord record = agingRepository.save(AgingRecord.builder()
                .claimId(request.claimId())
                .agingDays(request.agingDays())
                .agingBucket(request.agingBucket())
                .build());
        return toAgingResponse(record);
    }

    @GetMapping("/aging-records")
    public List<AgingRecordResponse> agingRecords() {
        return agingRepository.findAll().stream().map(this::toAgingResponse).toList();
    }

    private ClaimCostResponse toCostResponse(ClaimCost cost) {
        return new ClaimCostResponse(
                cost.getCostId(),
                cost.getClaimId(),
                cost.getCostType(),
                cost.getAmount(),
                cost.getCostDate()
        );
    }

    private ClaimReserveResponse toReserveResponse(ClaimReserve reserve) {
        return new ClaimReserveResponse(
                reserve.getReserveId(),
                reserve.getClaimId(),
                reserve.getReserveAmount(),
                reserve.getUpdatedDate()
        );
    }

    private AgingRecordResponse toAgingResponse(AgingRecord record) {
        return new AgingRecordResponse(
                record.getAgingId(),
                record.getClaimId(),
                record.getAgingDays(),
                record.getAgingBucket()
        );
    }

    public record ClaimCostRequest(@NotBlank String claimId, @NotBlank String costType, @NotNull Double amount,
                                   LocalDate costDate) {
    }

    public record ClaimCostResponse(Long costId, String claimId, String costType, Double amount, LocalDate costDate) {
    }

    public record ClaimReserveRequest(@NotBlank String claimId, @NotNull Double reserveAmount, LocalDate updatedDate) {
    }

    public record ClaimReserveResponse(Long reserveId, String claimId, Double reserveAmount, LocalDate updatedDate) {
    }

    public record AgingRecordRequest(@NotBlank String claimId, @NotNull Integer agingDays, @NotBlank String agingBucket) {
    }

    public record AgingRecordResponse(Long agingId, String claimId, Integer agingDays, String agingBucket) {
    }
}
