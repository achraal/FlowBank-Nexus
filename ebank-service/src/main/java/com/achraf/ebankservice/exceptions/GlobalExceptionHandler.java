package com.achraf.ebankservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère le cas où un compte bancaire demandé n'existe pas (HTTP 404 Not Found).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec horodatage, code 404 et message
     */
    @ExceptionHandler(BankAccountNotFoundException.class)
    public ResponseEntity handleAccountNotFound(BankAccountNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()
        ));
    }

    /**
     * Gère le cas où le client associé à un compte est introuvable (HTTP 404 Not Found).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec horodatage, code 404 et message
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity handleCustomerNotFound(CustomerNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()
        ));
    }

    /**
     * Gère les erreurs de validation Bean Validation sur les DTO d'entrée (HTTP 400 Bad Request).
     *
     * @param ex exception déclenchée par {@code @Valid}
     * @return réponse JSON listant chaque champ invalide et son message d'erreur
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "Validation Failed",
                "details", errors
        ));
    }
    /**
     * Gère le cas où le microservice {@code customer-service} est indisponible (HTTP 503 Service Unavailable).
     *
     * @param ex exception métier levée par le fallback Resilience4j
     * @return réponse JSON structurée avec horodatage, code 503 et message
     */
    @ExceptionHandler(CustomerServiceUnavailableException.class)
    public ResponseEntity handleServiceUnavailable(CustomerServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 503,
                "error", "Service Unavailable",
                "message", ex.getMessage()
        ));
    }
    /**
     * Gère le cas où le solde du compte est insuffisant pour un débit (HTTP 400 Bad Request).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec code 400 et message
     */
    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity handleInsufficientBalance(InsufficientBalanceException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "Insufficient Balance",
                "message", ex.getMessage()
        ));
    }
    /**
     * Gère les arguments métier invalides (ex: compte source identique au compte destinataire).
     *
     * @param ex exception levée par le service
     * @return réponse JSON structurée avec code 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "Bad Request",
                "message", ex.getMessage()
        ));
    }

    /**
     * Gère le cas où un client tente d'accéder à un compte qui ne lui appartient pas.
     *
     * @param ex exception Spring Security levée par le service
     * @return réponse JSON structurée avec code 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 403,
                "error", "Forbidden",
                "message", ex.getMessage()
        ));
    }

}
