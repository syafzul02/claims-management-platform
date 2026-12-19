package com.example.claims.messaging;

import com.example.claims.claim.entity.ClaimStatus;

import java.time.Instant;
import java.util.UUID;

public record ClaimStatusEvent(

        UUID eventId,
        String eventType,
        UUID claimId,
        ClaimStatus previousStatus,
        ClaimStatus newStatus,
        Instant occurredAt

) {
}