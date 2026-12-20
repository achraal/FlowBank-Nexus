package com.achraf.ebankservice.web;

import com.achraf.ebankservice.dto.BankAccountRequestDTO;
import com.achraf.ebankservice.dto.BankAccountResponseDTO;
import com.achraf.ebankservice.service.EbankService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class EbankRestController {

    private final EbankService ebankService;

    /**
     * Retourne la liste de tous les comptes bancaires (HTTP 200 OK).
     *
     * @return liste des comptes
     */
    @GetMapping
    public ResponseEntity<List<BankAccountResponseDTO>> getAllBankAccounts() {
        return ResponseEntity.ok(ebankService.getAllBankAccounts());
    }

    /**
     * Retourne un compte bancaire par son identifiant (HTTP 200 OK ou 404 Not Found).
     *
     * @param id identifiant UUID du compte
     * @return données du compte trouvé avec son client
     */
    @GetMapping("/{id}")
    public ResponseEntity<BankAccountResponseDTO> getBankAccountById(@PathVariable String id) {
        return ResponseEntity.ok(ebankService.getAccountById(id));
    }

    /**
     * Retourne tous les comptes bancaires d'un client donné (HTTP 200 OK).
     *
     * @param customerId identifiant du client
     * @return liste des comptes associés au client
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BankAccountResponseDTO>> getAccountsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(ebankService.getAccountsByCustomerId(customerId));
    }

    /**
     * Crée un nouveau compte bancaire après validation du corps de la requête (HTTP 201 Created).
     *
     * @param request données du compte à créer
     * @return compte créé
     */
    @PostMapping
    public ResponseEntity<BankAccountResponseDTO> saveBankAccount(@Valid @RequestBody BankAccountRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ebankService.save(request));
    }

    /**
     * Supprime un compte bancaire par son identifiant (HTTP 204 No Content ou 404 Not Found).
     *
     * @param id identifiant UUID du compte à supprimer
     * @return réponse vide en cas de succès
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBankAccount(@PathVariable String id) {
        ebankService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
