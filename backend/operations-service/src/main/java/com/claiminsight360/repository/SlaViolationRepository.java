package com.claiminsight360.repository;

import com.claiminsight360.entity.SlaViolation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaViolationRepository extends JpaRepository<SlaViolation, Long> {
}
