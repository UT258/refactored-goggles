package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimKpi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long kpiId;

    private String claimId;
    private String metricName;
    private Double metricValue;
    private LocalDate metricDate;
}
