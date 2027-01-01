package com.achraf.ebankbot.kafka;

import com.achraf.ebankbot.events.CreditDecisionEvent;
import com.achraf.ebankbot.telegram.TelegramBot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramNotificationListener {

    private final TelegramBot telegramBot;
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    @KafkaListener(topics = "${app.kafka.topic.decisions}", groupId = "ebank-bot-telegram-group")
    public void onCreditDecision(CreditDecisionEvent event) {
        if (event.telegramChatId() == null) {
            return;
        }
        if (!processedEventIds.add(event.eventId())) {
            log.info("Notification Telegram en doublon ignorée : {}", event.eventId());
            return;
        }

        String statusLabel = "APPROVED".equals(event.status()) ? "ACCEPTÉE" : "REFUSÉE";
        String text = String.format(
                "Notification FlowBank\n" +
                        "Votre demande %s (%s MAD / %d mois) a été %s.\n" +
                        "Motif : %s",
                event.reference(), event.amount(), event.durationMonths(), statusLabel, event.decisionReason()
        );

        try {
            telegramBot.sendTextMessage(event.telegramChatId(), text);
        } catch (Exception e) {
            log.warn("Échec de l'envoi Telegram au chat {} : {}", event.telegramChatId(), e.getMessage());
        }
    }
}
