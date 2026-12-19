package com.example.claims.claim.service;

import com.example.claims.claim.dto.*;
import com.example.claims.claim.entity.*;
import com.example.claims.claim.repository.*;
import com.example.claims.messaging.ClaimStatusEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final InformationRequestRepository informationRequestRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ClaimService(
            ClaimRepository claimRepository,
            InformationRequestRepository informationRequestRepository,
            ClaimHistoryRepository claimHistoryRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.claimRepository = claimRepository;
        this.informationRequestRepository = informationRequestRepository;
        this.claimHistoryRepository = claimHistoryRepository;
        this.eventPublisher = eventPublisher;
    }

    // ==================================================
    // CLAIM SUBMISSION AND RETRIEVAL
    // ==================================================

    @Transactional
    public ClaimResponse submitClaim(
            CreateClaimRequest request,
            String claimantEmail
    ) {

        try {
            Currency.getInstance(request.currency());
        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid currency code"
            );
        }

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

        recordHistory(savedClaim, null, claimantEmail);

        return ClaimResponse.from(savedClaim);
    }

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

    // ==================================================
    // STAFF CLAIM MANAGEMENT
    // ==================================================

    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {

        return claimRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ClaimResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse getStaffClaim(UUID id) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        return ClaimResponse.from(claim);
    }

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

            ClaimStatus previousStatus = claim.getStatus();

            claim.assignTo(officerEmail);

            Claim updatedClaim =
                    claimRepository.saveAndFlush(claim);

            recordHistory(
                    updatedClaim,
                    previousStatus,
                    officerEmail
            );

            return ClaimResponse.from(updatedClaim);

        } catch (IllegalStateException |
                 OptimisticLockingFailureException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Claim is no longer available for assignment"
            );
        }
    }

    // ==================================================
    // CLAIM ASSESSMENT
    // ==================================================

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

    // Shared logic for updating an assigned claim.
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

        // Verify that the officer owns the assigned claim.
        if (!officerEmail.equals(
                claim.getAssignedOfficerEmail()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Claim is not assigned to this officer"
            );
        }

        try {

            ClaimStatus previousStatus = claim.getStatus();

            action.accept(claim);

            Claim updatedClaim =
                    claimRepository.saveAndFlush(claim);

            recordHistory(
                    updatedClaim,
                    previousStatus,
                    officerEmail
            );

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

    // ==================================================
    // ADDITIONAL INFORMATION REQUESTS
    // ==================================================

    @Transactional
    public InformationRequestResponse requestInformation(
            UUID claimId,
            String officerEmail,
            String question
    ) {

        updateAssignedClaim(
                claimId,
                officerEmail,
                Claim::requestInformation
        );

        Claim claim =
                claimRepository.getReferenceById(claimId);

        InformationRequest request =
                new InformationRequest(claim, question);

        return InformationRequestResponse.from(
                informationRequestRepository.save(request)
        );
    }

    @Transactional
    public InformationRequestResponse respondToInformation(
            UUID claimId,
            UUID requestId,
            String claimantEmail,
            String response
    ) {

        Claim claim = claimRepository.findById(claimId)
                .filter(item ->
                        item.getClaimantEmail().equals(claimantEmail)
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Claim not found"
                ));

        InformationRequest request =
                informationRequestRepository
                        .findByIdAndClaim_Id(requestId, claimId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Information request not found"
                        ));

        try {

            ClaimStatus previousStatus = claim.getStatus();

            request.answer(response);

            claim.receiveInformation();

            claimRepository.saveAndFlush(claim);

            recordHistory(
                    claim,
                    previousStatus,
                    claimantEmail
            );

            return InformationRequestResponse.from(
                    informationRequestRepository.save(request)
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

    @Transactional(readOnly = true)
    public List<InformationRequestResponse> getMyInformationRequests(
            UUID claimId,
            String claimantEmail
    ) {

        getClaim(claimId, claimantEmail);

        return findInformationRequests(claimId);
    }

    @Transactional(readOnly = true)
    public List<InformationRequestResponse> getStaffInformationRequests(
            UUID claimId
    ) {

        getStaffClaim(claimId);

        return findInformationRequests(claimId);
    }

    private List<InformationRequestResponse> findInformationRequests(
            UUID claimId
    ) {

        return informationRequestRepository
                .findByClaim_IdOrderByCreatedAtAsc(claimId)
                .stream()
                .map(InformationRequestResponse::from)
                .toList();
    }

    // ==================================================
    // CLAIM HISTORY AND KAFKA EVENTS
    // ==================================================

    private void recordHistory(
            Claim claim,
            ClaimStatus previousStatus,
            String changedBy
    ) {

        ClaimHistory history = new ClaimHistory(
                claim,
                previousStatus,
                claim.getStatus(),
                changedBy
        );

        // Save the audit record in the current transaction.
        claimHistoryRepository.save(history);

        // Create the corresponding business event.
        ClaimStatusEvent event = new ClaimStatusEvent(
                UUID.randomUUID(),

                previousStatus == null
                        ? "CLAIM_SUBMITTED"
                        : "CLAIM_STATUS_CHANGED",

                claim.getId(),
                previousStatus,
                claim.getStatus(),
                history.getChangedAt()
        );

        // The Kafka listener publishes after transaction commit.
        eventPublisher.publishEvent(event);
    }

    @Transactional(readOnly = true)
    public List<ClaimHistoryResponse> getMyClaimHistory(
            UUID claimId,
            String claimantEmail
    ) {

        getClaim(claimId, claimantEmail);

        return findClaimHistory(claimId);
    }

    @Transactional(readOnly = true)
    public List<ClaimHistoryResponse> getStaffClaimHistory(
            UUID claimId
    ) {

        getStaffClaim(claimId);

        return findClaimHistory(claimId);
    }

    private List<ClaimHistoryResponse> findClaimHistory(
            UUID claimId
    ) {

        return claimHistoryRepository
                .findByClaim_IdOrderByChangedAtAsc(claimId)
                .stream()
                .map(ClaimHistoryResponse::from)
                .toList();
    }
}