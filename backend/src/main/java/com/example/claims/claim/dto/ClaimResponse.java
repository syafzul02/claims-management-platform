package com.example.claims.claim.dto;

import com.example.claims.claim.entity.Claim;
import com.example.claims.claim.entity.ClaimStatus;
import com.example.claims.claim.entity.ClaimType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClaimResponse(

        UUID id,
        String claimNumber,
        String claimantEmail,
        String assignedOfficerEmail,
        ClaimType type,
        ClaimStatus status,
        LocalDate incidentDate,
        String description,
        String market,
        String currency,
        BigDecimal claimedAmount,
        BigDecimal estimatedLiability,
        BigDecimal approvedAmount,
        BigDecimal settledAmount,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt

) {

    // Convert a database entity into an API response.
    public static ClaimResponse from(Claim claim) {

        return new ClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getClaimantEmail(),
                claim.getAssignedOfficerEmail(),
                claim.getType(),
                claim.getStatus(),
                claim.getIncidentDate(),
                claim.getDescription(),
                claim.getMarket(),
                claim.getCurrency(),
                claim.getClaimedAmount(),
                claim.getEstimatedLiability(),
                claim.getApprovedAmount(),
                claim.getSettledAmount(),
                claim.getRejectionReason(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}