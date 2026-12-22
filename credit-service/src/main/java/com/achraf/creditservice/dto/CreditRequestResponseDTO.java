package com.achraf.creditservice.dto;

import com.achraf.creditservice.entities.CreditChannel;
import com.achraf.creditservice.entities.CreditStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreditRequestResponseDTO(
        Long id,
        String reference,
        BigDecimal amount,
        Integer durationMonths,
        CreditStatus status,
        String decisionReason,
        String userSub,
        String customerEmail,
        CreditChannel channel,
        LocalDateTime createdAt,
        LocalDateTime decidedAt,
        String decidedBy
) {}
