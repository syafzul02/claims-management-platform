package com.example.claims.dashboard.dto;

import com.example.claims.claim.entity.ClaimStatus;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardResponse(

        long totalClaims,
        long outstandingClaims,
        long unassignedClaims,
        long settledThisMonth,

        Map<ClaimStatus, Long> statusCounts,

        Map<String, BigDecimal> outstandingLiabilityByCurrency,

        Map<String, Long> activeClaimsByOfficer,

        Map<String, Long> settledThisMonthByOfficer

) {
}