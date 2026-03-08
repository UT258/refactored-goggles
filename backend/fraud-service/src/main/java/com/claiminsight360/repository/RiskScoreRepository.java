package com.claiminsight360.repository;

import com.claiminsight360.entity.RiskScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskScoreRepository extends JpaRepository<RiskScore, Long> {
    List<RiskScore> findByClaimId(String claimId);
}
