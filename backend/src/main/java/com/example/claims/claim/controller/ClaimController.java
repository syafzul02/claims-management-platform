package com.example.claims.claim.controller;

import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.CreateClaimRequest;
import com.example.claims.claim.service.ClaimService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    // Temporary server-side identity for local testing.
    // Replace this with authenticated user identity later.
    private static final String DEMO_CLAIMANT =
            "claimant@example.com";

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // POST: Submit a new claim.
    @PostMapping
    public ResponseEntity<ClaimResponse> submitClaim(
            @Valid @RequestBody CreateClaimRequest request
    ) {

        ClaimResponse response = claimService.submitClaim(
                request,
                DEMO_CLAIMANT
        );

        return ResponseEntity
                .created(URI.create("/api/claims/" + response.id()))
                .body(response);
    }

    // GET: Retrieve the claimant's submitted claims.
    @GetMapping("/my")
    public List<ClaimResponse> getMyClaims() {
        return claimService.getMyClaims(DEMO_CLAIMANT);
    }

    // GET: Retrieve an individual claim.
    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable UUID id) {
        return claimService.getClaim(id, DEMO_CLAIMANT);
    }
}