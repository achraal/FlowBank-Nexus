package com.achraf.analyticsservice.service;

import com.achraf.analyticsservice.dto.AccountAnalyticsDTO;
import com.achraf.analyticsservice.exceptions.AnalyticsStoreNotReadyException;
import com.achraf.analyticsservice.streams.OperationAnalyticsTopology;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.streams.errors.InvalidStateStoreException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final OperationAnalyticsTopology analyticsTopology;

    @Override
    public List<AccountAnalyticsDTO> getAllAccountAnalytics() {
        try {
            return analyticsTopology.getAllAccountTotals();
        } catch (InvalidStateStoreException e) {
            throw new AnalyticsStoreNotReadyException("Le store Kafka Streams est en cours d'initialisation, réessayez dans quelques secondes.");
        }
    }

    @Override
    public AccountAnalyticsDTO getAccountWindowAnalytics(String accountId) {
        try {
            return analyticsTopology.getRecentWindowStats(accountId);
        } catch (InvalidStateStoreException e) {
            throw new AnalyticsStoreNotReadyException("Le store Kafka Streams est en cours d'initialisation, réessayez dans quelques secondes.");
        }
    }
}
