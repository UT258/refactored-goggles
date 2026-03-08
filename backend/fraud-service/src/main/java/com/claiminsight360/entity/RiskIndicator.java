package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskIndicator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long indicatorId;

    private String claimId;
    private String indicatorType;
    private String severity;
    private LocalDate triggeredDate;
}
