package com.achraf.ebankservice.events;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountOperationEvent(
        Long operationId,
        String accountId,
        String type,
        BigDecimal amount,
        Instant occurredAt
) {}
