package com.achraf.creditservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreditRequestCreateDTO(
        @NotNull(message = "Le montant est obligatoire")
        @Positive(message = "Le montant doit être positif")
        BigDecimal amount,

        @NotNull(message = "La durée est obligatoire")
        @Min(value = 1, message = "La durée minimale est de 1 mois")
        @Max(value = 360, message = "La durée maximale est de 360 mois")
        Integer durationMonths
) {}
