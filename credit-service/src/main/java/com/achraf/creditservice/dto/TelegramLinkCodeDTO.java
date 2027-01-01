package com.achraf.creditservice.dto;

import java.time.LocalDateTime;

public record TelegramLinkCodeDTO(
        String linkingCode,
        LocalDateTime expiresAt,
        boolean alreadyLinked,
        Long telegramChatId
) {}
