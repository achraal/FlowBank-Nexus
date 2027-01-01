package com.achraf.creditservice.web;

import com.achraf.creditservice.dto.*;
import com.achraf.creditservice.entities.CreditStatus;
import com.achraf.creditservice.service.CreditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/credits")
@RequiredArgsConstructor
public class CreditRestController {

    private final CreditService creditService;

    /**
     * Dépose une nouvelle demande de crédit pour le client connecté (HTTP 201 Created).
     *
     * @param dto données validées de la demande
     * @param jwt jeton JWT du client authentifié
     * @return demande créée avec sa référence
     */
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CreditRequestResponseDTO> create(
            @Valid @RequestBody CreditRequestCreateDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(creditService.createFromAngular(dto, jwt.getSubject(), jwt.getClaimAsString("email")));
    }

    /**
     * Retourne uniquement les demandes de crédit du client connecté (HTTP 200 OK).
     *
     * @param jwt jeton JWT du client authentifié
     * @return liste de ses demandes
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<CreditRequestResponseDTO>> getMyRequests(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(creditService.getMyRequests(jwt.getSubject()));
    }

    /**
     * Retourne toutes les demandes de crédit pour le conseiller (HTTP 200 OK).
     *
     * @param status filtre optionnel sur le statut
     * @return liste des demandes
     */
    @GetMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<List<CreditRequestResponseDTO>> getAllRequests(
            @RequestParam(required = false) CreditStatus status,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate endDate) {
        java.time.LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        java.time.LocalDateTime end = endDate != null ? endDate.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(creditService.getAllRequests(status, start, end));
    }

    /**
     * Permet au conseiller d'accepter ou de refuser une demande en attente (HTTP 200 OK).
     *
     * @param id  identifiant de la demande
     * @param dto décision et motif obligatoire
     * @param jwt jeton JWT du conseiller authentifié
     * @return demande mise à jour
     */
    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<CreditRequestResponseDTO> decide(
            @PathVariable Long id,
            @Valid @RequestBody CreditDecisionRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {
        String advisor = jwt.getClaimAsString("preferred_username");
        return ResponseEntity.ok(creditService.decide(id, dto, advisor != null ? advisor : jwt.getSubject()));
    }

    /**
     * Retourne les statistiques du tableau de bord conseiller (HTTP 200 OK).
     *
     * @return indicateurs agrégés des demandes de crédit
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<CreditDashboardDTO> getDashboard(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate endDate) {
        java.time.LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        java.time.LocalDateTime end = endDate != null ? endDate.atTime(23, 59, 59) : null;
        return ResponseEntity.ok(creditService.getDashboard(start, end));
    }
}
