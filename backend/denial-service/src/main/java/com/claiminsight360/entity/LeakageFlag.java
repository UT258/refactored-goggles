package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeakageFlag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long leakageId;

    private String claimId;
    private String leakageType;
    private Double estimatedLoss;
    private LocalDate identifiedDate;
}
