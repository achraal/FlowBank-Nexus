package com.achraf.creditservice.dto;

import java.math.BigDecimal;

public record CreditDashboardDTO(
        long totalRequests,
        long pendingCount,
        long approvedCount,
        long rejectedCount,
        BigDecimal totalApprovedAmount,
        double averageDecisionHours
) {}
