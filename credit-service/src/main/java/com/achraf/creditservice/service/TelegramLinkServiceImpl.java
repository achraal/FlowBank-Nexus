package com.achraf.creditservice.service;

import com.achraf.creditservice.dto.TelegramLinkCodeDTO;
import com.achraf.creditservice.dto.TelegramLinkConfirmDTO;
import com.achraf.creditservice.entities.TelegramLink;
import com.achraf.creditservice.exceptions.TelegramLinkException;
import com.achraf.creditservice.repository.TelegramLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TelegramLinkServiceImpl implements TelegramLinkService {

    private final TelegramLinkRepository telegramLinkRepository;

    /**
     * Génère un code de liaison temporaire valable 15 minutes pour associer le compte Telegram
     * du client authentifié à son identité E-Bank.
     *
     * @param userSub identifiant unique Keycloak ({@code sub}) du client
     * @param email   adresse email du client
     * @return code généré, date d'expiration et état actuel de l'association
     */
    @Override
    public TelegramLinkCodeDTO generateLinkCode(String userSub, String email) {
        String code = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(15);

        TelegramLink link = telegramLinkRepository.findByUserSub(userSub)
                .orElseGet(() -> TelegramLink.builder().userSub(userSub).customerEmail(email).build());
        link.setCustomerEmail(email);
        link.setLinkingCode(code);
        link.setCodeExpiresAt(expiresAt);
        telegramLinkRepository.save(link);

        return new TelegramLinkCodeDTO(code, expiresAt, link.getTelegramChatId() != null, link.getTelegramChatId());
    }

    /**
     * Valide le code de liaison envoyé depuis Telegram et associe le {@code chatId}
     * au compte E-Bank correspondant.
     *
     * @param dto code de liaison saisi et identifiant du chat Telegram
     * @throws TelegramLinkException si le code est invalide ou expiré
     */
    @Override
    public void confirmLink(TelegramLinkConfirmDTO dto) {
        TelegramLink link = telegramLinkRepository.findByLinkingCode(dto.linkingCode().trim().toUpperCase())
                .orElseThrow(() -> new TelegramLinkException("Code de liaison invalide."));

        if (link.getCodeExpiresAt() == null || link.getCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TelegramLinkException("Ce code de liaison a expiré.");
        }
        link.setTelegramChatId(dto.telegramChatId());
        link.setLinkingCode(null);
        link.setCodeExpiresAt(null);
        link.setVerifiedAt(LocalDateTime.now());
        telegramLinkRepository.save(link);
    }
}
