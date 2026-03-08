package com.claiminsight360.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DenialPattern {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long patternId;

    private String claimId;
    private String denialCode;
    private String reason;
    private LocalDate occurrenceDate;
}
