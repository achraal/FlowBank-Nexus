package com.achraf.ebankservice.feign;

import com.achraf.ebankservice.exceptions.CustomerServiceUnavailableException;
import com.achraf.ebankservice.model.Customer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    /**
     * Appelle le microservice {@code customer-service} pour récupérer un client par son identifiant.
     * Protégé par un Circuit Breaker Resilience4j ({@code customerService}).
     *
     * @param id identifiant du client
     * @return client retourné par le service distant ou client par défaut en cas de panne
     */
    @GetMapping("/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
    Customer getCustomerById(@PathVariable Long id);

    /**
     * Appelle {@code GET /customers/me} sur {@code customer-service} avec le JWT propagé.
     *
     * @return profil du client connecté
     */
    @GetMapping("/customers/me")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getMyProfileFallback")
    Customer getMyProfile();

    default Customer getMyProfileFallback(Exception e) {
        throw new CustomerServiceUnavailableException("Service client temporairement indisponible.");
    }


    /**
     * Méthode de repli (fallback) exécutée lorsque {@code customer-service} est indisponible.
     *
     * @param id identifiant du client demandé
     * @param e exception ayant déclenché le fallback
     * @return client fictif indiquant l'indisponibilité du service
     */
    default Customer getDefaultCustomer(Long id, Exception e) {
        return new Customer(id, "Not Available", "Not Available");
    }
}
