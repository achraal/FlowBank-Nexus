package com.achraf.creditservice.dto;

import com.achraf.creditservice.entities.CreditStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreditDecisionRequestDTO(
        @NotNull(message = "La décision est obligatoire (APPROVED ou REJECTED)")
        CreditStatus status,

        @NotBlank(message = "Le motif de la décision est obligatoire")
        String decisionReason
) {}
