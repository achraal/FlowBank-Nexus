package com.achraf.creditservice.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreditDecisionEvent(
        String eventId,
        Long creditId,
        String reference,
        String status,
        String decisionReason,
        BigDecimal amount,
        Integer durationMonths,
        String userSub,
        String customerEmail,
        Long telegramChatId,
        LocalDateTime decidedAt
) {}
