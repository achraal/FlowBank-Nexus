package com.achraf.ebankservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequestDTO(
        @NotBlank(message = "Le compte source est obligatoire")
        String sourceAccountId,

        @NotBlank(message = "Le compte destinataire est obligatoire")
        String destinationAccountId,

        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être strictement positif")
        BigDecimal amount,

        String description
) {}
