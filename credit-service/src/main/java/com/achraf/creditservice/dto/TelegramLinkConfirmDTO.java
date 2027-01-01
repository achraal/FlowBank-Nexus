package com.achraf.creditservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TelegramLinkConfirmDTO(
        @NotBlank(message = "Le code de liaison est obligatoire")
        String linkingCode,

        @NotNull(message = "Le chatId Telegram est obligatoire")
        Long telegramChatId
) {}
