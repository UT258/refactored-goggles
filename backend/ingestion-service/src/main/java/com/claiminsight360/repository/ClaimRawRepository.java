package com.claiminsight360.repository;

import com.claiminsight360.entity.ClaimRaw;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRawRepository extends JpaRepository<ClaimRaw, Long> {
    List<ClaimRaw> findByClaimId(String claimId);
}
