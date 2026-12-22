package com.achraf.creditservice.exceptions;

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
     * Gère le cas où une demande de crédit est introuvable (HTTP 404 Not Found).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec horodatage, code 404 et message
     */
    @ExceptionHandler(CreditNotFoundException.class)
    public ResponseEntity handleNotFound(CreditNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 404,
                "error", "Not Found",
                "message", ex.getMessage()
        ));
    }

    /**
     * Gère les erreurs métier liées à une décision déjà prise, à un lien Telegram invalide
     * ou à un argument illégal (HTTP 400 Bad Request).
     *
     * @param ex exception métier levée par le service
     * @return réponse JSON structurée avec horodatage, code 400 et message
     */
    @ExceptionHandler({CreditAlreadyDecidedException.class, TelegramLinkException.class, IllegalArgumentException.class})
    public ResponseEntity handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "timestamp", LocalDateTime.now(),
                "status", 400,
                "error", "Bad Request",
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
