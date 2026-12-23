package com.achraf.ebankservice.dto;

import com.achraf.ebankservice.entities.OperationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OperationResponseDTO(
        Long id,
        String accountId,
        OperationType type,
        BigDecimal amount,
        String description,
        LocalDateTime operationDate
) {}
