package com.achraf.creditservice.service;

import com.achraf.creditservice.dto.*;
import com.achraf.creditservice.entities.*;
import com.achraf.creditservice.events.CreditDecisionEvent;
import com.achraf.creditservice.exceptions.CreditAlreadyDecidedException;
import com.achraf.creditservice.exceptions.CreditNotFoundException;
import com.achraf.creditservice.exceptions.TelegramLinkException;
import com.achraf.creditservice.mapper.CreditMapper;
import com.achraf.creditservice.repository.CreditRequestRepository;
import com.achraf.creditservice.repository.TelegramLinkRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.kafka.core.KafkaTemplate;
import lombok.RequiredArgsConstructor;
//import org.springaicommunity.mcp.annotation.McpTool;
//import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

    private final CreditRequestRepository creditRequestRepository;
    private final TelegramLinkRepository telegramLinkRepository;
    private final CreditMapper creditMapper;
    private final KafkaTemplate<String, CreditDecisionEvent> kafkaTemplate;

    @Value("${app.kafka.topic.decisions:credit-decisions-events}")
    private String decisionsTopic;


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
    //@McpTool(description = "Submit a new credit request for a verified Telegram user after explicit confirmation")
    public CreditRequestResponseDTO submitCreditRequestViaTelegram(
            /*@McpToolParam(description = "The Telegram chatId of the user")*/ Long telegramChatId,
            /*@McpToolParam(description = "Requested credit amount in MAD"*/ BigDecimal amount,
            /*@McpToolParam(description = "Loan duration in months (1 to 360)")*/ Integer durationMonths) {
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
     * Retourne toutes les demandes de crédit filtrées dynamiquement par statut et/ou période de dépôt.
     *
     * @param status    statut optionnel
     * @param startDate date de début de dépôt (incluse)
     * @param endDate   date de fin de dépôt (incluse)
     * @return liste des demandes correspondantes (ANGULAR + TELEGRAM)
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditRequestResponseDTO> getAllRequests(
            CreditStatus status, LocalDateTime startDate, LocalDateTime endDate) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        return creditRequestRepository.findAll(buildSpec(status, startDate, endDate), sort)
                .stream()
                .map(creditMapper::toResponseDTO)
                .toList();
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

        CreditRequest saved = creditRequestRepository.save(request);

        Long chatId = telegramLinkRepository.findByUserSub(saved.getUserSub())
                .map(TelegramLink::getTelegramChatId)
                .orElse(null);

        String eventId = "DECISION-" + saved.getId() + "-" + saved.getStatus().name();
        CreditDecisionEvent event = new CreditDecisionEvent(
                eventId,
                saved.getId(),
                saved.getReference(),
                saved.getStatus().name(),
                saved.getDecisionReason(),
                saved.getAmount(),
                saved.getDurationMonths(),
                saved.getUserSub(),
                saved.getCustomerEmail(),
                chatId,
                saved.getDecidedAt()
        );
        kafkaTemplate.send(decisionsTopic, saved.getUserSub(), event);

        return creditMapper.toResponseDTO(saved);
    }

    /**
     * Calcule les indicateurs du tableau de bord conseiller sur une période donnée
     * (incluant le délai moyen entre createdAt et decidedAt pour les demandes traitées).
     *
     * @param startDate date de début de dépôt (incluse)
     * @param endDate   date de fin de dépôt (incluse)
     * @return indicateurs agrégés pour les deux canaux
     */
    @Override
    @Transactional(readOnly = true)
    public CreditDashboardDTO getDashboard(LocalDateTime startDate, LocalDateTime endDate) {
        List<CreditRequest> requests = creditRequestRepository.findAll(buildSpec(null, startDate, endDate));

        long total = requests.size();
        long pending = requests.stream().filter(r -> r.getStatus() == CreditStatus.PENDING).count();
        long approved = requests.stream().filter(r -> r.getStatus() == CreditStatus.APPROVED).count();
        long rejected = requests.stream().filter(r -> r.getStatus() == CreditStatus.REJECTED).count();

        BigDecimal totalApprovedAmount = requests.stream()
                .filter(r -> r.getStatus() == CreditStatus.APPROVED)
                .map(CreditRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double avgDecisionHours = requests.stream()
                .filter(r -> r.getStatus() != CreditStatus.PENDING && r.getDecidedAt() != null)
                .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getDecidedAt()).toMinutes())
                .average()
                .orElse(0.0) / 60.0;

        double roundedAvg = Math.round(avgDecisionHours * 100.0) / 100.0;

        return new CreditDashboardDTO(total, pending, approved, rejected, totalApprovedAmount, roundedAvg);
    }

    /**
     * Construit dynamiquement la spécification JPA selon les filtres non nuls fournis.
     *
     * @param status statut optionnel
     * @param start  date de début optionnelle (incluse)
     * @param end    date de fin optionnelle (incluse)
     * @return spécification JPA sans paramètre null envoyé à PostgreSQL
     */
    private Specification<CreditRequest> buildSpec(CreditStatus status, LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (start != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            }
            if (end != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), end));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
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
    /**
     * Permet au client authentifié via Telegram de consulter le statut de ses propres
     * demandes de crédit. Exposé comme outil MCP ({@code getMyCreditRequestsViaTelegram}).
     *
     * @param telegramChatId identifiant du chat Telegram vérifié
     * @return liste des demandes appartenant à ce client (référence, montant, durée, statut, motif)
     * @throws TelegramLinkException si le compte Telegram n'est pas associé à un client E-Bank
     */
    @Override
    //@McpTool(description = "Get all credit requests and their current status for a verified Telegram user")
    @Transactional(readOnly = true)
    public List<CreditRequestResponseDTO> getMyCreditRequestsViaTelegram(
            /*@McpToolParam(description = "The Telegram chatId of the user")*/ Long telegramChatId) {
        TelegramLink link = telegramLinkRepository.findByTelegramChatId(telegramChatId)
                .orElseThrow(() -> new TelegramLinkException(
                        "Ce compte Telegram n'est pas encore associé à un compte E-Bank. Veuillez utiliser /link <CODE> depuis votre espace Angular."));

        return creditRequestRepository.findByUserSubOrderByCreatedAtDesc(link.getUserSub())
                .stream()
                .map(creditMapper::toResponseDTO)
                .toList();
    }

}
