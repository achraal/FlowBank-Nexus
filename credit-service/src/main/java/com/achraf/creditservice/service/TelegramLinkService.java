package com.achraf.creditservice.service;

import com.achraf.creditservice.dto.TelegramLinkCodeDTO;
import com.achraf.creditservice.dto.TelegramLinkConfirmDTO;

public interface TelegramLinkService {

    /**
     * Génère un code de liaison temporaire (valable 15 minutes) pour associer un compte Telegram au client authentifié.
     *
     * @param userSub identifiant unique Keycloak du client ({@code sub})
     * @param email   email du client extrait du JWT
     * @return code généré, date d'expiration et état de liaison actuel
     */
    TelegramLinkCodeDTO generateLinkCode(String userSub, String email);

    /**
     * Valide le code envoyé depuis Telegram et associe définitivement le {@code chatId} à l'identité E-Bank.
     *
     * @param dto code de liaison et identifiant Telegram à associer
     */
    void confirmLink(TelegramLinkConfirmDTO dto);
}
