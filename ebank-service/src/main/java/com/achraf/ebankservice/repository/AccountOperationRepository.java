package com.achraf.ebankservice.repository;

import com.achraf.ebankservice.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {
    /**
     * Retourne l'historique des opérations d'un compte trié de la plus récente à la plus ancienne.
     *
     * @param accountId identifiant du compte
     * @return liste des opérations
     */
    List<AccountOperation> findByBankAccountIdOrderByOperationDateDesc(String accountId);
}
