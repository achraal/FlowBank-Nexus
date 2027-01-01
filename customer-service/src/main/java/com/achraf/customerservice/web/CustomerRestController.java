package com.achraf.customerservice.web;

import com.achraf.customerservice.dto.CustomerRequestDTO;
import com.achraf.customerservice.dto.CustomerResponseDTO;
import com.achraf.customerservice.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerRestController {

    private final CustomerService customerService;

    /**
     * Retourne la liste de tous les clients (HTTP 200 OK).
     *
     * @return liste des clients
     */
    @GetMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    /**
     * Retourne un client par son identifiant (HTTP 200 OK ou 404 Not Found).
     *
     * @param id identifiant du client
     * @return données du client trouvé
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    /**
     * Crée un nouveau client après validation du corps de la requête (HTTP 201 Created).
     *
     * @param request données du client à créer
     * @return client créé
     */
    @PostMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<CustomerResponseDTO> saveCustomer(@Valid @RequestBody CustomerRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.saveCustomer(request));
    }

    /**
     * Met à jour un client existant (HTTP 200 OK, 404 Not Found ou 409 Conflict).
     *
     * @param id identifiant du client à modifier
     * @param request nouvelles données validées
     * @return client mis à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    /**
     * Supprime un client par son identifiant (HTTP 204 No Content ou 404 Not Found).
     *
     * @param id identifiant du client à supprimer
     * @return réponse vide en cas de succès
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CONSEILLER')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
    /**
     * Retourne le profil du client actuellement authentifié à partir de son JWT Keycloak.
     *
     * @param jwt token JWT de l'utilisateur connecté
     * @return données du client connecté
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CustomerResponseDTO> getMyProfile(
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        return ResponseEntity.ok(customerService.getCustomerByEmail(email));
    }

}
