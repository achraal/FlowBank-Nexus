package com.achraf.ebankservice.kafka;

import com.achraf.ebankservice.events.AccountOperationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OperationEventProducer {

    private final KafkaTemplate<String, AccountOperationEvent> kafkaTemplate;

    @Value("${app.kafka.topic.operations:bank-operations-events}")
    private String topic;

    /**
     * Publie un événement d'opération bancaire dans le topic Apache Kafka en utilisant {@code accountId} comme clé.
     *
     * @param event événement à publier
     */
    public void publish(AccountOperationEvent event) {
        kafkaTemplate.send(topic, event.accountId(), event);
        log.info("Événement Kafka publié sur {} pour le compte {} ({} {} MAD)",
                topic, event.accountId(), event.type(), event.amount());
    }
}
