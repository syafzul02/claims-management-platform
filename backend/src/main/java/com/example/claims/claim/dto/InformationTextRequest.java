package com.example.claims.claim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InformationTextRequest(

        @NotBlank(message = "Information is required")
        @Size(max = 2000)
        String text

) {
}