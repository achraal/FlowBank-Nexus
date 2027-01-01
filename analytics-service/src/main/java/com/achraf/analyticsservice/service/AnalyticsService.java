package com.achraf.analyticsservice.service;

import com.achraf.analyticsservice.dto.AccountAnalyticsDTO;

import java.util.List;

public interface AnalyticsService {
    /**
     * Retourne les statistiques cumulées pour tous les comptes.
     *
     * @return liste des agrégats par compte
     */
    List<AccountAnalyticsDTO> getAllAccountAnalytics();

    /**
     * Retourne les statistiques sur la fenêtre glissante récente pour un compte.
     *
     * @param accountId identifiant du compte
     * @return agrégat fenêtré du compte
     */
    AccountAnalyticsDTO getAccountWindowAnalytics(String accountId);
}
