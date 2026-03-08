package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjusterPerformance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long perfId;

    private String adjusterId;
    private Integer claimsHandled;
    private Double avgTat;
    private Double qualityScore;
    private String period;
}
