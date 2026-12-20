package com.achraf.customerservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère le cas où un client demandé n'existe pas (HTTP 404 Not Found).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec horodatage, code 404 et message
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity handleNotFound(CustomerNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()
        ));
    }

    /**
     * Gère le conflit lorsqu'un email existe déjà en base (HTTP 409 Conflict).
     *
     * @param ex exception métier levée lors d'une création ou mise à jour
     * @return réponse JSON structurée avec horodatage, code 409 et message
     */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity handleConflict(EmailAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 409,
                "error", "Conflict",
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
}
