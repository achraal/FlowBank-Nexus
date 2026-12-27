package com.achraf.ebankservice.web;

import com.achraf.ebankservice.batch.StatementJobLauncherService;
import com.achraf.ebankservice.dto.BankAccountResponseDTO;
import com.achraf.ebankservice.entities.BankStatement;
import com.achraf.ebankservice.repository.BankStatementRepository;
import com.achraf.ebankservice.service.EbankService;
import com.achraf.ebankservice.service.StatementPdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementJobLauncherService launcherService;
    private final BankStatementRepository statementRepository;
    private final StatementPdfService statementPdfService;
    private final EbankService ebankService;

    @PostMapping("/generate")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity generate(@RequestParam String period) throws Exception {
        JobExecution execution = launcherService.runForPeriod(period);
        return ResponseEntity.ok(Map.of(
                "period", period,
                "status", execution.getStatus().name(),
                "jobExecutionId", execution.getId()
        ));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public List<BankStatement> myStatements() {
        List<String> myAccountIds = ebankService.getMyAccounts().stream()
                .map(BankAccountResponseDTO::id)
                .toList();

        if (myAccountIds.isEmpty()) {
            return List.of();
        }
        return statementRepository.findByAccountIdInOrderByPeriodDescGeneratedAtDesc(myAccountIds);
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('CLIENT','CONSEILLER','ADMIN')")
    public ResponseEntity<byte[]> download(
            @PathVariable Long id,
            Authentication authentication
    ) {
        BankStatement st = statementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Relevé introuvable : " + id));

        boolean isStaff = authentication.getAuthorities().stream()
                .anyMatch(a -> List.of("ADMIN", "CONSEILLER", "ROLE_ADMIN", "ROLE_CONSEILLER").contains(a.getAuthority()));
        if (!isStaff) {
            boolean ownsAccount = ebankService.getMyAccounts().stream()
                    .anyMatch(acc -> acc.id().equals(st.getAccountId()));
            if (!ownsAccount) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé à ce relevé.");
            }
        }

        byte[] pdfBytes = statementPdfService.generatePdf(st);
        String filename = "releve-" + st.getAccountId() + "-" + st.getPeriod() + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public List<BankStatement> allStatements() {
        return statementRepository.findAllByOrderByPeriodDescGeneratedAtDesc();
    }
}
