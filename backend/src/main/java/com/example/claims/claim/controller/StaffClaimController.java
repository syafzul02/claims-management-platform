package com.example.claims.claim.controller;

import com.example.claims.claim.dto.*;
import com.example.claims.claim.service.ClaimService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff/claims")
public class StaffClaimController {

    private final ClaimService claimService;

    public StaffClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public List<ClaimResponse> getAllClaims() {
        return claimService.getAllClaims();
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(
            @PathVariable UUID id
    ) {

        return claimService.getStaffClaim(id);
    }

    @PostMapping("/{id}/assign")
    public ClaimResponse assignClaim(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return claimService.assignClaim(
                id,
                authentication.getName()
        );
    }

    @PostMapping("/{id}/approve")
    public ClaimResponse approveClaim(
            @PathVariable UUID id,
            @Valid @RequestBody ApproveClaimRequest request,
            Authentication authentication
    ) {

        return claimService.approveClaim(
                id,
                authentication.getName(),
                request.approvedAmount()
        );
    }

    @PostMapping("/{id}/reject")
    public ClaimResponse rejectClaim(
            @PathVariable UUID id,
            @Valid @RequestBody RejectClaimRequest request,
            Authentication authentication
    ) {

        return claimService.rejectClaim(
                id,
                authentication.getName(),
                request.reason()
        );
    }

    @PostMapping("/{id}/settle")
    public ClaimResponse settleClaim(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return claimService.settleClaim(
                id,
                authentication.getName()
        );
    }

    @PostMapping("/{id}/information-requests")
    public InformationRequestResponse requestInformation(
            @PathVariable UUID id,
            @Valid @RequestBody InformationTextRequest request,
            Authentication authentication
    ) {

        return claimService.requestInformation(
                id,
                authentication.getName(),
                request.text()
        );
    }

    @GetMapping("/{id}/information-requests")
    public List<InformationRequestResponse> getInformationRequests(
            @PathVariable UUID id
    ) {

        return claimService.getStaffInformationRequests(id);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getClaimHistory(
            @PathVariable UUID id
    ) {

        return claimService.getStaffClaimHistory(id);
    }
}