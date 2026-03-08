package com.claiminsight360.repository;

import com.claiminsight360.entity.ClaimKpi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimKpiRepository extends JpaRepository<ClaimKpi, Long> {
    List<ClaimKpi> findByClaimId(String claimId);
}
