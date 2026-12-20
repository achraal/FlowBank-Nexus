package com.achraf.ebankservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record BankAccountRequestDTO(
        @PositiveOrZero(message = "Le solde initial doit être positif ou nul")
        double balance,

        @NotBlank(message = "Le type de compte est obligatoire")
        String type,

        @NotNull(message = "L'identifiant du client est obligatoire")
        Long customerId
) {}
