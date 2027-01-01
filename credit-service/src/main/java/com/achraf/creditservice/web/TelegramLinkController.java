package com.achraf.creditservice.web;

import com.achraf.creditservice.dto.TelegramLinkCodeDTO;
import com.achraf.creditservice.dto.TelegramLinkConfirmDTO;
import com.achraf.creditservice.service.TelegramLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telegram")
@RequiredArgsConstructor
public class TelegramLinkController {

    private final TelegramLinkService telegramLinkService;

    /**
     * Génère un code temporaire permettant au client connecté d'associer son compte Telegram (HTTP 200 OK).
     *
     * @param jwt jeton JWT du client authentifié
     * @return code de liaison et date d'expiration
     */
    @PostMapping("/link-code")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<TelegramLinkCodeDTO> generateLinkCode(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                telegramLinkService.generateLinkCode(jwt.getSubject(), jwt.getClaimAsString("email"))
        );
    }

    /**
     * Confirme l'association entre un code de liaison et un identifiant de chat Telegram (HTTP 200 OK).
     * Appelé par {@code ebank-bot} lorsqu'un utilisateur exécute la commande {@code /link <CODE>}.
     *
     * @param dto code de liaison et {@code chatId} Telegram
     * @return réponse vide en cas de succès
     */
    @PostMapping("/confirm-link")
    public ResponseEntity<Void> confirmLink(@Valid @RequestBody TelegramLinkConfirmDTO dto) {
        telegramLinkService.confirmLink(dto);
        return ResponseEntity.ok().build();
    }
}
