package com.achraf.analyticsservice.streams;

import com.achraf.analyticsservice.dto.AccountAnalyticsDTO;
import com.achraf.analyticsservice.dto.AccountOperationEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableKafkaStreams
@RequiredArgsConstructor
public class OperationAnalyticsTopology {

    public static final String ACCOUNT_TOTALS_STORE = "account-totals-store";
    public static final String ACCOUNT_WINDOW_STORE = "account-window-store";

    @Value("${app.kafka.topic.operations:bank-operations-events}")
    private String operationsTopic;

    private final StreamsBuilderFactoryBean streamsBuilderFactoryBean;

    @Bean
    public NewTopic operationsTopic() {
        return TopicBuilder.name(operationsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Définit la topologie Kafka Streams consommant les événements d'opérations bancaires
     * pour calculer les agrégats cumulés par compte et par fenêtre de 5 minutes.
     *
     * @param builder builder Kafka Streams injecté par Spring
     * @return flux d'événements consommés
     */
    @Bean
    public KStream<String, AccountOperationEvent> kStream(StreamsBuilder builder) {
        JacksonJsonSerde<AccountOperationEvent> eventSerde = new JacksonJsonSerde<>(AccountOperationEvent.class);
        eventSerde.ignoreTypeHeaders();
        JacksonJsonSerde<AccountAnalyticsDTO> analyticsSerde = new JacksonJsonSerde<>(AccountAnalyticsDTO.class);

        KStream<String, AccountOperationEvent> stream = builder.stream(
                operationsTopic,
                Consumed.with(Serdes.String(), eventSerde)
        );

        // 1. Agrégation cumulée par compte
        stream.groupByKey(Grouped.with(Serdes.String(), eventSerde))
                .aggregate(
                        () -> new AccountAnalyticsDTO("", 0L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                        (key, event, acc) -> accumulate(key, event, acc),
                        Materialized.<String, AccountAnalyticsDTO, org.apache.kafka.streams.state.KeyValueStore<org.apache.kafka.common.utils.Bytes, byte[]>>as(ACCOUNT_TOTALS_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(analyticsSerde)
                );

        // 2. Agrégation par compte et par fenêtre glissante de 5 minutes
        stream.groupByKey(Grouped.with(Serdes.String(), eventSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMinutes(5)))
                .aggregate(
                        () -> new AccountAnalyticsDTO("", 0L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                        (key, event, acc) -> accumulate(key, event, acc),
                        Materialized.<String, AccountAnalyticsDTO, org.apache.kafka.streams.state.WindowStore<org.apache.kafka.common.utils.Bytes, byte[]>>as(ACCOUNT_WINDOW_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(analyticsSerde)
                );

        return stream;
    }

    /**
     * Retourne les statistiques cumulées pour l'ensemble des comptes depuis le state store Kafka Streams.
     *
     * @return liste des agrégats par compte
     */
    public List<AccountAnalyticsDTO> getAllAccountTotals() {
        List<AccountAnalyticsDTO> results = new ArrayList<>();
        var kafkaStreams = streamsBuilderFactoryBean.getKafkaStreams();
        if (kafkaStreams == null || kafkaStreams.state() != KafkaStreams.State.RUNNING) {
            return results; // (ou l'objet vide dans getRecentWindowStats)
        }


        ReadOnlyKeyValueStore<String, AccountAnalyticsDTO> store = kafkaStreams.store(
                org.apache.kafka.streams.StoreQueryParameters.fromNameAndType(
                        ACCOUNT_TOTALS_STORE,
                        QueryableStoreTypes.keyValueStore()
                )
        );
        try (var iterator = store.all()) {
            iterator.forEachRemaining(entry -> results.add(entry.value));
        }
        return results;
    }

    /**
     * Retourne les agrégats sur la fenêtre récente (dernière heure par tranches de 5 min) pour un compte.
     *
     * @param accountId identifiant du compte
     * @return dernier agrégat fenêtré disponible ou agrégat vide
     */
    public AccountAnalyticsDTO getRecentWindowStats(String accountId) {
        var kafkaStreams = streamsBuilderFactoryBean.getKafkaStreams();
        if (kafkaStreams == null || kafkaStreams.state() != KafkaStreams.State.RUNNING) {
            return new AccountAnalyticsDTO(accountId, 0L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
        ReadOnlyWindowStore<String, AccountAnalyticsDTO> store = kafkaStreams.store(
                org.apache.kafka.streams.StoreQueryParameters.fromNameAndType(
                        ACCOUNT_WINDOW_STORE,
                        QueryableStoreTypes.windowStore()
                )
        );
        Instant now = Instant.now();
        try (WindowStoreIterator<AccountAnalyticsDTO> it = store.fetch(accountId, now.minus(Duration.ofHours(1)), now)) {
            AccountAnalyticsDTO latest = null;
            while (it.hasNext()) {
                latest = it.next().value;
            }
            return latest != null ? latest : new AccountAnalyticsDTO(accountId, 0L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
    }

    private AccountAnalyticsDTO accumulate(String accountId, AccountOperationEvent event, AccountAnalyticsDTO acc) {
        BigDecimal debit = acc.totalDebit();
        BigDecimal credit = acc.totalCredit();
        if ("DEBIT".equalsIgnoreCase(event.type())) {
            debit = debit.add(event.amount());
        } else {
            credit = credit.add(event.amount());
        }
        return new AccountAnalyticsDTO(
                accountId,
                acc.operationCount() + 1,
                debit,
                credit,
                credit.subtract(debit)
        );
    }
}
