package com.example.claims.claim.dto;

import com.example.claims.claim.entity.ClaimHistory;
import com.example.claims.claim.entity.ClaimStatus;

import java.time.Instant;
import java.util.UUID;

public record ClaimHistoryResponse(

        UUID id,
        ClaimStatus previousStatus,
        ClaimStatus newStatus,
        String changedBy,
        Instant changedAt

) {

    public static ClaimHistoryResponse from(
            ClaimHistory history
    ) {

        return new ClaimHistoryResponse(
                history.getId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getChangedBy(),
                history.getChangedAt()
        );
    }
}