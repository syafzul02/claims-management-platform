package com.example.claims.claim.repository;

import com.example.claims.claim.entity.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClaimHistoryRepository
        extends JpaRepository<ClaimHistory, UUID> {

    List<ClaimHistory> findByClaim_IdOrderByChangedAtAsc(
            UUID claimId
    );
}