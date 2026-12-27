package com.achraf.creditservice.mcp;

import com.achraf.creditservice.dto.CreditRequestResponseDTO;
import com.achraf.creditservice.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CreditMcpTools {

    private final CreditService creditService;

    @Tool(description = "Submit a new credit request for a verified Telegram user after explicit confirmation")
    public CreditRequestResponseDTO submitCreditRequestViaTelegram(
            @ToolParam(description = "The Telegram chatId of the user") Long telegramChatId,
            @ToolParam(description = "Requested credit amount in MAD") BigDecimal amount,
            @ToolParam(description = "Loan duration in months (1 to 360)") Integer durationMonths) {
        return creditService.submitCreditRequestViaTelegram(telegramChatId, amount, durationMonths);
    }

    @Tool(description = "Get all credit requests and their current status for a verified Telegram user")
    public List<CreditRequestResponseDTO> getMyCreditRequestsViaTelegram(
            @ToolParam(description = "The Telegram chatId of the user") Long telegramChatId) {
        return creditService.getMyCreditRequestsViaTelegram(telegramChatId);
    }
}
