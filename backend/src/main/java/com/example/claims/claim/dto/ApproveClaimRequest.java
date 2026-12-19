package com.example.claims.claim.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ApproveClaimRequest(

        @NotNull(message = "Approved amount is required")
        @Positive(message = "Approved amount must be greater than zero")
        @Digits(integer = 17, fraction = 2)
        BigDecimal approvedAmount

) {
}