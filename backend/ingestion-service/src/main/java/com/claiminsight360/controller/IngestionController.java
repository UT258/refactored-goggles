package com.claiminsight360.controller;

import com.claiminsight360.entity.ClaimRaw;
import com.claiminsight360.entity.DataFeed;
import com.claiminsight360.repository.ClaimRawRepository;
import com.claiminsight360.repository.DataFeedRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/ingestion")
@CrossOrigin(origins = "*")
public class IngestionController {
    private final DataFeedRepository dataFeedRepository;
    private final ClaimRawRepository claimRawRepository;

    public IngestionController(DataFeedRepository dataFeedRepository, ClaimRawRepository claimRawRepository) {
        this.dataFeedRepository = dataFeedRepository;
        this.claimRawRepository = claimRawRepository;
    }

    @PostMapping("/feeds")
    @ResponseStatus(HttpStatus.CREATED)
    public DataFeedResponse createFeed(@Valid @RequestBody DataFeedRequest request) {
        DataFeed feed = dataFeedRepository.save(DataFeed.builder()
                .feedType(request.feedType())
                .sourceSystem(request.sourceSystem())
                .status(request.status())
                .lastSyncDate(Instant.now())
                .build());
        return toFeedResponse(feed);
    }

    @GetMapping("/feeds")
    public List<DataFeedResponse> feeds() {
        return dataFeedRepository.findAll().stream()
                .map(this::toFeedResponse)
                .toList();
    }

    @PostMapping("/claims/raw")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimRawResponse ingest(@Valid @RequestBody ClaimRawRequest request) {
        ClaimRaw claimRaw = claimRawRepository.save(ClaimRaw.builder()
                .claimId(request.claimId())
                .payloadJson(request.payloadJson())
                .ingestedDate(Instant.now())
                .build());
        return toClaimRawResponse(claimRaw);
    }

    @GetMapping("/claims/raw")
    public List<ClaimRawResponse> rawClaims(@RequestParam(required = false) String claimId) {
        List<ClaimRaw> claims;
        if (claimId == null || claimId.isBlank()) {
            claims = claimRawRepository.findAll();
        } else {
            claims = claimRawRepository.findByClaimId(claimId);
        }
        return claims.stream().map(this::toClaimRawResponse).toList();
    }

    private DataFeedResponse toFeedResponse(DataFeed feed) {
        return new DataFeedResponse(
                feed.getFeedId(),
                feed.getFeedType(),
                feed.getSourceSystem(),
                feed.getLastSyncDate(),
                feed.getStatus()
        );
    }

    private ClaimRawResponse toClaimRawResponse(ClaimRaw claimRaw) {
        return new ClaimRawResponse(
                claimRaw.getRawId(),
                claimRaw.getClaimId(),
                claimRaw.getPayloadJson(),
                claimRaw.getIngestedDate()
        );
    }

    public record DataFeedRequest(@NotBlank String feedType, @NotBlank String sourceSystem, @NotBlank String status) {
    }

    public record DataFeedResponse(Long feedId, String feedType, String sourceSystem, Instant lastSyncDate,
                                   String status) {
    }

    public record ClaimRawRequest(@NotBlank String claimId, @NotBlank String payloadJson) {
    }

    public record ClaimRawResponse(Long rawId, String claimId, String payloadJson, Instant ingestedDate) {
    }
}
