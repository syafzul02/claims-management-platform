package com.example.claims.claim.dto;

import com.example.claims.claim.entity.ClaimType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateClaimRequest(

        @NotNull(message = "Claim type is required")
        ClaimType type,

        @NotNull(message = "Incident date is required")
        @PastOrPresent(message = "Incident date cannot be in the future")
        LocalDate incidentDate,

        @NotBlank(message = "Description is required")
        @Size(max = 2000)
        String description,

        @NotBlank(message = "Market is required")
        @Pattern(regexp = "^[A-Z]{2}$")
        String market,

        @NotBlank(message = "Currency is required")
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @NotNull(message = "Claimed amount is required")
        @Positive(message = "Claimed amount must be greater than zero")
        @Digits(integer = 17, fraction = 2)
        BigDecimal claimedAmount

) {
}