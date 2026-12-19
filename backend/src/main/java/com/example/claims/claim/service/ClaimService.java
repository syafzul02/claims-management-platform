package com.example.claims.claim.service;

import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.CreateClaimRequest;
import com.example.claims.claim.entity.Claim;
import com.example.claims.claim.repository.ClaimRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.util.function.Consumer;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;

    // Constructor dependency injection.
    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    // Submit a new claim.
    @Transactional
    public ClaimResponse submitClaim(
            CreateClaimRequest request,
            String claimantEmail
    ) {

        // Validate the ISO currency code.
        try {
            Currency.getInstance(request.currency());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid currency code"
            );
        }

        // Create a claim with the initial SUBMITTED status.
        Claim claim = new Claim(
                claimantEmail,
                request.type(),
                request.incidentDate(),
                request.description(),
                request.market(),
                request.currency(),
                request.claimedAmount()
        );

        Claim savedClaim = claimRepository.save(claim);

        return ClaimResponse.from(savedClaim);
    }

    // Retrieve claims belonging to the claimant.
    @Transactional(readOnly = true)
    public List<ClaimResponse> getMyClaims(
            String claimantEmail
    ) {

        return claimRepository
                .findByClaimantEmailOrderByCreatedAtDesc(claimantEmail)
                .stream()
                .map(ClaimResponse::from)
                .toList();
    }

    // Retrieve an individual claim with ownership validation.
    @Transactional(readOnly = true)
    public ClaimResponse getClaim(
            UUID id,
            String claimantEmail
    ) {

        Claim claim = claimRepository.findById(id)
                .filter(item ->
                        item.getClaimantEmail().equals(claimantEmail)
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        return ClaimResponse.from(claim);
    }

    // Retrieve all claims for the staff dashboard.
        @Transactional(readOnly = true)
        public List<ClaimResponse> getAllClaims() {

        return claimRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ClaimResponse::from)
                .toList();
        }

        // Retrieve a specific claim for staff review.
        @Transactional(readOnly = true)
        public ClaimResponse getStaffClaim(UUID id) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        return ClaimResponse.from(claim);
        }

        // Assign a claim to a claims officer.
        @Transactional
        public ClaimResponse assignClaim(
                UUID id,
                String officerEmail
        ) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        try {

                claim.assignTo(officerEmail);

                Claim updatedClaim =
                        claimRepository.saveAndFlush(claim);

                return ClaimResponse.from(updatedClaim);

        } catch (IllegalStateException |
                OptimisticLockingFailureException exception) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Claim is no longer available for assignment"
                );
        }
    }

    // Approve an assigned claim.
        @Transactional
        public ClaimResponse approveClaim(
                UUID id,
                String officerEmail,
                BigDecimal approvedAmount
        ) {

        return updateAssignedClaim(
                id,
                officerEmail,
                claim -> claim.approve(approvedAmount)
        );
        }

        // Reject an assigned claim.
        @Transactional
        public ClaimResponse rejectClaim(
                UUID id,
                String officerEmail,
                String reason
        ) {

        return updateAssignedClaim(
                id,
                officerEmail,
                claim -> claim.reject(reason)
        );
        }

        // Settle an approved claim.
        @Transactional
        public ClaimResponse settleClaim(
                UUID id,
                String officerEmail
        ) {

        return updateAssignedClaim(
                id,
                officerEmail,
                Claim::settle
        );
        }

        // Shared validation and database update logic.
        private ClaimResponse updateAssignedClaim(
                UUID id,
                String officerEmail,
                Consumer<Claim> action
        ) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        // Only the assigned officer can process this claim.
        if (!officerEmail.equals(
                claim.getAssignedOfficerEmail()
        )) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Claim is not assigned to this officer"
                );
        }

        try {

                action.accept(claim);

                Claim updatedClaim =
                        claimRepository.saveAndFlush(claim);

                return ClaimResponse.from(updatedClaim);

        } catch (IllegalArgumentException exception) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        exception.getMessage()
                );

        } catch (IllegalStateException exception) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        exception.getMessage()
                );

        } catch (OptimisticLockingFailureException exception) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Claim was modified by another user"
                );
        }
     }
}
