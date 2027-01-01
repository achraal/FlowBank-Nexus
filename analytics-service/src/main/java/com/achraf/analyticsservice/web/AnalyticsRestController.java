package com.achraf.analyticsservice.web;

import com.achraf.analyticsservice.dto.AccountAnalyticsDTO;
import com.achraf.analyticsservice.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsRestController {

    private final AnalyticsService analyticsService;

    @GetMapping("/accounts")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<List<AccountAnalyticsDTO>> getAllAccountAnalytics() {
        return ResponseEntity.ok(analyticsService.getAllAccountAnalytics());
    }

    @GetMapping("/accounts/{accountId}/window")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<AccountAnalyticsDTO> getAccountWindowAnalytics(@PathVariable String accountId) {
        return ResponseEntity.ok(analyticsService.getAccountWindowAnalytics(accountId));
    }
}
