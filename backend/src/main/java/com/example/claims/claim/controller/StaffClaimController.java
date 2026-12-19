package com.example.claims.claim.controller;

import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.service.ClaimService;
import com.example.claims.claim.dto.ApproveClaimRequest;
import com.example.claims.claim.dto.RejectClaimRequest;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/staff/claims")
public class StaffClaimController {

    private final ClaimService claimService;

    // Temporary officer identity for local testing.
    private static final String DEMO_OFFICER =
            "officer@example.com";

    public StaffClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Retrieve all claims.
    @GetMapping
    public List<ClaimResponse> getAllClaims() {
        return claimService.getAllClaims();
    }

    // Retrieve an individual claim for review.
    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable UUID id) {
        return claimService.getStaffClaim(id);
    }

    // Pick up a submitted claim.
    @PostMapping("/{id}/assign")
    public ClaimResponse assignClaim(@PathVariable UUID id) {

        return claimService.assignClaim(
                id,
                DEMO_OFFICER
        );
    }

    // Approve a claim.
    @PostMapping("/{id}/approve")
    public ClaimResponse approveClaim(
            @PathVariable UUID id,
            @Valid @RequestBody ApproveClaimRequest request
    ) {

        return claimService.approveClaim(
                id,
                DEMO_OFFICER,
                request.approvedAmount()
        );
    }

    // Reject a claim.
    @PostMapping("/{id}/reject")
    public ClaimResponse rejectClaim(
            @PathVariable UUID id,
            @Valid @RequestBody RejectClaimRequest request
    ) {

        return claimService.rejectClaim(
                id,
                DEMO_OFFICER,
                request.reason()
        );
    }

    // Settle an approved claim.
    @PostMapping("/{id}/settle")
    public ClaimResponse settleClaim(
            @PathVariable UUID id
    ) {

        return claimService.settleClaim(
                id,
                DEMO_OFFICER
        );
    }
}