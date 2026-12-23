package com.achraf.analyticsservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère le cas où le state store Kafka Streams n'est pas encore prêt (HTTP 503 Service Unavailable).
     *
     * @param ex exception levée lors d'un rebalance ou démarrage
     * @return réponse JSON structurée avec code 503
     */
    @ExceptionHandler(AnalyticsStoreNotReadyException.class)
    public ResponseEntity handleStoreNotReady(AnalyticsStoreNotReadyException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 503,
                "error", "Service Unavailable",
                "message", ex.getMessage()
        ));
    }
}
