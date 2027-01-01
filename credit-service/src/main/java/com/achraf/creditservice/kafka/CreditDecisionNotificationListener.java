package com.achraf.creditservice.kafka;

import com.achraf.creditservice.entities.Notification;
import com.achraf.creditservice.events.CreditDecisionEvent;
import com.achraf.creditservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreditDecisionNotificationListener {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@flowbank.ma}")
    private String mailFrom;

    @KafkaListener(topics = "${app.kafka.topic.decisions:credit-decisions-events}", groupId = "credit-notification-group")
    public void onCreditDecision(CreditDecisionEvent event) {
        // Déduplication : si le même événement est reçu plusieurs fois, on ignore
        if (notificationRepository.existsByEventId(event.eventId())) {
            log.info("Événement en doublon ignoré : {}", event.eventId());
            return;
        }

        String statusLabel = "APPROVED".equals(event.status()) ? "ACCEPTÉE" : "REFUSÉE";
        String title = "Demande " + event.reference() + " " + statusLabel;
        String body = String.format(
                "Votre demande de crédit %s d'un montant de %s MAD sur %d mois a été %s. Motif : %s",
                event.reference(), event.amount(), event.durationMonths(), statusLabel, event.decisionReason()
        );

        notificationRepository.save(Notification.builder()
                .eventId(event.eventId())
                .userSub(event.userSub())
                .customerEmail(event.customerEmail())
                .creditReference(event.reference())
                .title(title)
                .message(body)
                .read(false)
                .createdAt(LocalDateTime.now())
                .build());

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailFrom);
            mail.setTo(event.customerEmail());
            mail.setSubject("[FlowBank] " + title);
            mail.setText(body);
            mailSender.send(mail);
        } catch (Exception e) {
            log.warn("Échec de l'envoi de l'email à {} : {}", event.customerEmail(), e.getMessage());
        }
    }
}
