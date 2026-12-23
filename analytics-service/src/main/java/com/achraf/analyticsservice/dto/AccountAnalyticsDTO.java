package com.achraf.analyticsservice.dto;

import java.math.BigDecimal;

public record AccountAnalyticsDTO(
        String accountId,
        long operationCount,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        BigDecimal netFlow
) {}
