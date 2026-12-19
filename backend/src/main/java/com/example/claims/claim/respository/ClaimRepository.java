package com.example.claims.claim.repository;

import com.example.claims.claim.entity.Claim;
import com.example.claims.claim.entity.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    // Retrieve all claims, newest first.
    List<Claim> findAllByOrderByCreatedAtDesc();

    // Retrieve claims belonging to a particular claimant.
    List<Claim> findByClaimantEmailOrderByCreatedAtDesc(
            String claimantEmail
    );

    // Retrieve claims assigned to a particular officer.
    List<Claim> findByAssignedOfficerEmailOrderByCreatedAtDesc(
            String assignedOfficerEmail
    );

    // Retrieve claims by their current status.
    List<Claim> findByStatusOrderByCreatedAtDesc(
            ClaimStatus status
    );
}