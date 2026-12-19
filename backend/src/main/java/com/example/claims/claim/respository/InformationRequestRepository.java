package com.example.claims.claim.repository;

import com.example.claims.claim.entity.InformationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InformationRequestRepository
        extends JpaRepository<InformationRequest, UUID> {

    List<InformationRequest> findByClaim_IdOrderByCreatedAtAsc(
            UUID claimId
    );

    Optional<InformationRequest> findByIdAndClaim_Id(
            UUID id,
            UUID claimId
    );
}