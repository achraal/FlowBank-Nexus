package com.achraf.ebankservice.dto;

import com.achraf.ebankservice.entities.OperationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OperationRequestDTO(
        @NotNull(message = "Le type d'opération est obligatoire (DEBIT ou CREDIT)")
        OperationType type,

        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être strictement positif")
        BigDecimal amount,

        String description
) {}
