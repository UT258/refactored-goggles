package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimRaw {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rawId;

    private String claimId;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String payloadJson;

    private Instant ingestedDate;
}
