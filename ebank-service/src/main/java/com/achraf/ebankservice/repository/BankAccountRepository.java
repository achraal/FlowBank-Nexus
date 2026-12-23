package com.achraf.ebankservice.repository;

import com.achraf.ebankservice.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
    /**
     * Recherche tous les comptes bancaires appartenant à un client donné.
     *
     * @param customerId identifiant du client
     * @return liste des comptes du client
     */
    List<BankAccount> findByCustomerId(Long customerId);
    List<BankAccount> findAllByOrderByCreatedAtAsc();
    List<BankAccount> findByCustomerIdOrderByCreatedAtAsc(Long customerId);
}
