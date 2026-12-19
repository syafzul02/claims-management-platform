package com.example.claims.dashboard.service;

import com.example.claims.claim.entity.Claim;
import com.example.claims.claim.entity.ClaimStatus;
import com.example.claims.claim.repository.ClaimRepository;
import com.example.claims.dashboard.dto.DashboardResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final ClaimRepository claimRepository;

    public DashboardService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getSummary() {

        List<Claim> claims = claimRepository.findAll();

        long outstandingClaims = 0;
        long unassignedClaims = 0;
        long settledThisMonth = 0;

        Map<ClaimStatus, Long> statusCounts =
                new EnumMap<>(ClaimStatus.class);

        Map<String, BigDecimal> liabilityByCurrency =
                new HashMap<>();

        Map<String, Long> activeClaimsByOfficer =
                new HashMap<>();

        Map<String, Long> settledClaimsByOfficer =
                new HashMap<>();

        // Initialise all statuses with zero.
        for (ClaimStatus status : ClaimStatus.values()) {
            statusCounts.put(status, 0L);
        }

        // Use UTC as the reporting timezone for the MVP.
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);

        Instant monthStart = currentMonth
                .atDay(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant monthEnd = currentMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        for (Claim claim : claims) {

            ClaimStatus status = claim.getStatus();

            statusCounts.merge(status, 1L, Long::sum);

            // Outstanding means not rejected or fully settled.
            boolean outstanding =
                    status != ClaimStatus.SETTLED &&
                    status != ClaimStatus.REJECTED;

            if (outstanding) {

                outstandingClaims++;

                if (claim.getAssignedOfficerEmail() == null) {

                    unassignedClaims++;

                } else {

                    activeClaimsByOfficer.merge(
                            claim.getAssignedOfficerEmail(),
                            1L,
                            Long::sum
                    );
                }

                // Group liabilities by currency.
                BigDecimal paidAmount =
                        claim.getSettledAmount() == null
                                ? BigDecimal.ZERO
                                : claim.getSettledAmount();

                BigDecimal remainingLiability =
                        claim.getEstimatedLiability()
                                .subtract(paidAmount)
                                .max(BigDecimal.ZERO);

                liabilityByCurrency.merge(
                        claim.getCurrency(),
                        remainingLiability,
                        BigDecimal::add
                );
            }

            // Count claims settled during the current month.
            if (status == ClaimStatus.SETTLED &&
                    !claim.getUpdatedAt().isBefore(monthStart) &&
                    claim.getUpdatedAt().isBefore(monthEnd)) {

                settledThisMonth++;

                if (claim.getAssignedOfficerEmail() != null) {

                    settledClaimsByOfficer.merge(
                            claim.getAssignedOfficerEmail(),
                            1L,
                            Long::sum
                    );
                }
            }
        }

        return new DashboardResponse(
                claims.size(),
                outstandingClaims,
                unassignedClaims,
                settledThisMonth,
                statusCounts,
                liabilityByCurrency,
                activeClaimsByOfficer,
                settledClaimsByOfficer
        );
    }
}