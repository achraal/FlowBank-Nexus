package com.achraf.creditservice.service;

import com.achraf.creditservice.dto.CreditDashboardDTO;
import com.achraf.creditservice.dto.CreditDecisionRequestDTO;
import com.achraf.creditservice.dto.CreditRequestCreateDTO;
import com.achraf.creditservice.dto.CreditRequestResponseDTO;
import com.achraf.creditservice.entities.CreditStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface CreditService {

    /**
     * Crée une demande de crédit depuis le portail Angular pour le client authentifié.
     *
     * @param dto     montant et durée demandés
     * @param userSub identifiant unique Keycloak du client ({@code sub})
     * @param email   email du client extrait du JWT
     * @return demande enregistrée avec sa référence et le statut {@code PENDING}
     */
    CreditRequestResponseDTO createFromAngular(CreditRequestCreateDTO dto, String userSub, String email);

    /**
     * Soumet une demande de crédit via l'outil MCP après confirmation explicite du client sur Telegram.
     *
     * @param telegramChatId identifiant de conversation Telegram vérifié
     * @param amount         montant demandé en MAD
     * @param durationMonths durée du crédit en mois (1 à 360)
     * @return demande enregistrée avec sa référence et le statut {@code PENDING}
     */
    CreditRequestResponseDTO submitCreditRequestViaTelegram(Long telegramChatId, BigDecimal amount, Integer durationMonths);

    /**
     * Retourne uniquement les demandes de crédit appartenant au client connecté.
     *
     * @param userSub identifiant unique Keycloak du client ({@code sub})
     * @return liste des demandes du client triées par date décroissante
     */
    List<CreditRequestResponseDTO> getMyRequests(String userSub);

    /**
     * Retourne toutes les demandes de crédit (optionnellement filtrées par statut) pour le conseiller.
     *
     * @param status filtre optionnel ({@code PENDING}, {@code APPROVED}, {@code REJECTED})
     * @return liste des demandes triées par date décroissante
     */
    List<CreditRequestResponseDTO> getAllRequests(CreditStatus status, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Enregistre la décision du conseiller (acceptation ou refus avec motif) sur une demande en attente.
     *
     * @param id              identifiant de la demande
     * @param dto             décision ({@code APPROVED}/{@code REJECTED}) et motif obligatoire
     * @param advisorUsername nom d'utilisateur du conseiller
     * @return demande mise à jour avec sa décision figée
     */
    CreditRequestResponseDTO decide(Long id, CreditDecisionRequestDTO dto, String advisorUsername);

    /**
     * Calcule les indicateurs agrégés du tableau de bord conseiller.
     *
     * @return statistiques globales et montant total approuvé
     */
    CreditDashboardDTO getDashboard(LocalDateTime startDate, LocalDateTime endDate);
    /**
     * Retourne les demandes de crédit du client associé au {@code telegramChatId} vérifié
     * (exposé comme outil MCP pour le suivi depuis Telegram).
     *
     * @param telegramChatId identifiant de conversation Telegram vérifié
     * @return liste des demandes du client triées par date décroissante
     */
    List<CreditRequestResponseDTO> getMyCreditRequestsViaTelegram(Long telegramChatId);

}
