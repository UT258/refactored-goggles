package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agingId;

    private String claimId;
    private Integer agingDays;
    private String agingBucket;
}
