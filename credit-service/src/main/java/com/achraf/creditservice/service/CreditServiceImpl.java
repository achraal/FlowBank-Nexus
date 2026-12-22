package com.achraf.creditservice.service;

import com.achraf.creditservice.dto.*;
import com.achraf.creditservice.entities.*;
import com.achraf.creditservice.exceptions.CreditAlreadyDecidedException;
import com.achraf.creditservice.exceptions.CreditNotFoundException;
import com.achraf.creditservice.exceptions.TelegramLinkException;
import com.achraf.creditservice.mapper.CreditMapper;
import com.achraf.creditservice.repository.CreditRequestRepository;
import com.achraf.creditservice.repository.TelegramLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

    private final CreditRequestRepository creditRequestRepository;
    private final TelegramLinkRepository telegramLinkRepository;
    private final CreditMapper creditMapper;

    /**
     * Crée une demande de crédit depuis le portail Angular pour le client authentifié.
     *
     * @param dto     données validées (montant, durée en mois)
     * @param userSub identifiant unique Keycloak ({@code sub}) du client
     * @param email   adresse email du client extraite du JWT
     * @return DTO de la demande créée avec sa référence et le statut {@code PENDING}
     */
    @Override
    public CreditRequestResponseDTO createFromAngular(CreditRequestCreateDTO dto, String userSub, String email) {
        return createCreditRequest(dto.amount(), dto.durationMonths(), userSub, email, CreditChannel.ANGULAR);
    }

    /**
     * Soumet une nouvelle demande de crédit via le chatbot Telegram après confirmation explicite.
     * Exposé comme outil MCP ({@code submitCreditRequestViaTelegram}).
     *
     * @param telegramChatId identifiant du chat Telegram vérifié
     * @param amount         montant demandé en MAD
     * @param durationMonths durée souhaitée en mois (entre 1 et 360)
     * @return DTO de la demande créée avec sa référence
     * @throws TelegramLinkException    si le compte Telegram n'est pas associé à un client E-Bank
     * @throws IllegalArgumentException si le montant ou la durée sont invalides
     */
    @Override
    @McpTool(description = "Submit a new credit request for a verified Telegram user after explicit confirmation")
    public CreditRequestResponseDTO submitCreditRequestViaTelegram(
            @McpToolParam(description = "The Telegram chatId of the user") Long telegramChatId,
            @McpToolParam(description = "Requested credit amount in MAD") BigDecimal amount,
            @McpToolParam(description = "Loan duration in months (1 to 360)") Integer durationMonths) {
        TelegramLink link = telegramLinkRepository.findByTelegramChatId(telegramChatId)
                .orElseThrow(() -> new TelegramLinkException(
                        "Ce compte Telegram n'est pas encore associé à un compte E-Bank. Veuillez utiliser /link <CODE> depuis votre espace Angular."));

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif.");
        }
        if (durationMonths == null || durationMonths < 1 || durationMonths > 360) {
            throw new IllegalArgumentException("La durée doit être comprise entre 1 et 360 mois.");
        }
        return createCreditRequest(amount, durationMonths, link.getUserSub(), link.getCustomerEmail(), CreditChannel.TELEGRAM);
    }

    /**
     * Récupère uniquement les demandes de crédit du client connecté, triées par date décroissante.
     *
     * @param userSub identifiant unique Keycloak ({@code sub}) du client
     * @return liste des demandes appartenant à ce client
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditRequestResponseDTO> getMyRequests(String userSub) {
        return creditRequestRepository.findByUserSubOrderByCreatedAtDesc(userSub)
                .stream()
                .map(creditMapper::toResponseDTO)
                .toList();
    }

    /**
     * Récupère l'ensemble des demandes de crédit pour le conseiller, avec filtrage optionnel par statut.
     *
     * @param status statut à filtrer ({@code PENDING}, {@code APPROVED}, {@code REJECTED}) ou {@code null} pour tout
     * @return liste des demandes correspondantes triées par date décroissante
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditRequestResponseDTO> getAllRequests(CreditStatus status) {
        List<CreditRequest> list = status == null
                ? creditRequestRepository.findAllByOrderByCreatedAtDesc()
                : creditRequestRepository.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(creditMapper::toResponseDTO).toList();
    }

    /**
     * Enregistre la décision du conseiller (acceptation ou refus avec motif) sur une demande en attente.
     * Une demande déjà traitée conserve sa décision initiale et ne peut plus être modifiée.
     *
     * @param id              identifiant de la demande de crédit
     * @param dto             décision ({@code APPROVED} ou {@code REJECTED}) et motif obligatoire
     * @param advisorUsername nom d'utilisateur du conseiller ayant pris la décision
     * @return DTO de la demande mise à jour
     * @throws IllegalArgumentException      si la décision vaut {@code PENDING}
     * @throws CreditNotFoundException       si la demande n'existe pas
     * @throws CreditAlreadyDecidedException si la demande a déjà été traitée
     */
    @Override
    public CreditRequestResponseDTO decide(Long id, CreditDecisionRequestDTO dto, String advisorUsername) {
        if (dto.status() == CreditStatus.PENDING) {
            throw new IllegalArgumentException("La décision doit être APPROVED ou REJECTED.");
        }
        CreditRequest request = creditRequestRepository.findById(id)
                .orElseThrow(() -> new CreditNotFoundException("Demande introuvable avec l'id : " + id));
        if (request.getStatus() != CreditStatus.PENDING) {
            throw new CreditAlreadyDecidedException(
                    "Cette demande a déjà été traitée (" + request.getStatus() + ") et ne peut plus être modifiée.");
        }
        request.setStatus(dto.status());
        request.setDecisionReason(dto.decisionReason());
        request.setDecidedAt(LocalDateTime.now());
        request.setDecidedBy(advisorUsername);
        return creditMapper.toResponseDTO(creditRequestRepository.save(request));
    }

    /**
     * Calcule les indicateurs agrégés du tableau de bord conseiller.
     *
     * @return statistiques globales (total, en attente, acceptées, refusées, montant total approuvé)
     */
    @Override
    @Transactional(readOnly = true)
    public CreditDashboardDTO getDashboard() {
        return new CreditDashboardDTO(
                creditRequestRepository.count(),
                creditRequestRepository.countByStatus(CreditStatus.PENDING),
                creditRequestRepository.countByStatus(CreditStatus.APPROVED),
                creditRequestRepository.countByStatus(CreditStatus.REJECTED),
                creditRequestRepository.sumAmountByStatus(CreditStatus.APPROVED)
        );
    }

    /**
     * Méthode interne factorisant la création et la persistance d'une demande de crédit
     * quel que soit le canal d'origine (Angular ou Telegram).
     *
     * @param amount         montant demandé
     * @param durationMonths durée en mois
     * @param userSub        identifiant Keycloak du client
     * @param email          email du client
     * @param channel        canal de dépôt ({@code ANGULAR} ou {@code TELEGRAM})
     * @return DTO de la demande persistée avec référence générée
     */
    private CreditRequestResponseDTO createCreditRequest(
            BigDecimal amount, Integer durationMonths, String userSub, String email, CreditChannel channel) {
        String ref = "CRD-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        CreditRequest entity = CreditRequest.builder()
                .reference(ref)
                .amount(amount)
                .durationMonths(durationMonths)
                .status(CreditStatus.PENDING)
                .userSub(userSub)
                .customerEmail(email)
                .channel(channel)
                .createdAt(LocalDateTime.now())
                .build();
        return creditMapper.toResponseDTO(creditRequestRepository.save(entity));
    }
}
