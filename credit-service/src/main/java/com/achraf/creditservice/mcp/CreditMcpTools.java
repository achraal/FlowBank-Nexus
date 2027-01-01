package com.achraf.creditservice.mcp;

import com.achraf.creditservice.dto.CreditRequestResponseDTO;
import com.achraf.creditservice.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Outils MCP exposés par {@code credit-service} pour l'assistant IA FlowBank-Nexus.
 */
@Component
@RequiredArgsConstructor
public class CreditMcpTools {

    private final CreditService creditService;

    /**
     * Soumet une nouvelle demande de crédit pour un utilisateur Telegram vérifié après confirmation explicite.
     *
     * @param telegramChatId identifiant Telegram du client
     * @param amount         montant du crédit demandé en MAD
     * @param durationMonths durée de remboursement en mois (entre 1 et 360)
     * @return DTO contenant la référence générée et le détail de la demande créée
     */
    @Tool(description = "Submit a new credit request for a verified Telegram user after explicit confirmation")
    public CreditRequestResponseDTO submitCreditRequestViaTelegram(
            @ToolParam(description = "The Telegram chatId of the user") Long telegramChatId,
            @ToolParam(description = "Requested credit amount in MAD") BigDecimal amount,
            @ToolParam(description = "Loan duration in months (1 to 360)") Integer durationMonths) {
        return creditService.submitCreditRequestViaTelegram(telegramChatId, amount, durationMonths);
    }

    /**
     * Récupère l'ensemble des demandes de crédit et leur statut pour un utilisateur Telegram donné.
     *
     * @param telegramChatId identifiant Telegram du client
     * @return liste des demandes de crédit associées à ce client
     */
    @Tool(description = "Get all credit requests and their current status for a verified Telegram user")
    public List<CreditRequestResponseDTO> getMyCreditRequestsViaTelegram(
            @ToolParam(description = "The Telegram chatId of the user") Long telegramChatId) {
        return creditService.getMyCreditRequestsViaTelegram(telegramChatId);
    }

    /**
     * Récupère l'ensemble des demandes de crédit de tous les clients.
     * <p>
     * Outil réservé au rôle {@code CONSEILLER} / {@code ADMIN}.
     *
     * @return liste complète des demandes de crédit enregistrées
     */
    @Tool(description = "Get all credit requests across all customers (CONSEILLER / ADMIN role only)")
    public List<CreditRequestResponseDTO> getAllCreditRequests() {
        return creditService.getAllRequests(null, null, null);
    }
}
