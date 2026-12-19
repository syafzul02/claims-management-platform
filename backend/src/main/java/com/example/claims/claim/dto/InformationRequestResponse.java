package com.example.claims.claim.dto;

import com.example.claims.claim.entity.InformationRequest;

import java.time.Instant;
import java.util.UUID;

public record InformationRequestResponse(

        UUID id,
        String question,
        String response,
        Instant createdAt,
        Instant respondedAt

) {

    public static InformationRequestResponse from(
            InformationRequest request
    ) {

        return new InformationRequestResponse(
                request.getId(),
                request.getQuestion(),
                request.getResponse(),
                request.getCreatedAt(),
                request.getRespondedAt()
        );
    }
}