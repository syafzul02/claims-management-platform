package com.example.claims.claim.controller;

import com.example.claims.claim.dto.*;
import com.example.claims.claim.service.ClaimService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(
            @Valid @RequestBody CreateClaimRequest request,
            Authentication authentication
    ) {

        ClaimResponse response = claimService.submitClaim(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .created(URI.create("/api/claims/" + response.id()))
                .body(response);
    }

    @GetMapping("/my")
    public List<ClaimResponse> getMyClaims(
            Authentication authentication
    ) {

        return claimService.getMyClaims(
                authentication.getName()
        );
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return claimService.getClaim(
                id,
                authentication.getName()
        );
    }

    @GetMapping("/{id}/information-requests")
    public List<InformationRequestResponse> getInformationRequests(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return claimService.getMyInformationRequests(
                id,
                authentication.getName()
        );
    }

    @PostMapping("/{id}/information-requests/{requestId}/respond")
    public InformationRequestResponse respondToInformation(
            @PathVariable UUID id,
            @PathVariable UUID requestId,
            @Valid @RequestBody InformationTextRequest request,
            Authentication authentication
    ) {

        return claimService.respondToInformation(
                id,
                requestId,
                authentication.getName(),
                request.text()
        );
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getClaimHistory(
            @PathVariable UUID id,
            Authentication authentication
    ) {

        return claimService.getMyClaimHistory(
                id,
                authentication.getName()
        );
    }
}