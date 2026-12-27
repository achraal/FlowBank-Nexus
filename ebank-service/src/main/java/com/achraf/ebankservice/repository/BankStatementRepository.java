package com.achraf.ebankservice.repository;

import com.achraf.ebankservice.entities.BankStatement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankStatementRepository extends JpaRepository<BankStatement, Long> {
    Optional<BankStatement> findByAccountIdAndPeriod(String accountId, String period);
    List<BankStatement> findAllByOrderByPeriodDescGeneratedAtDesc();
    List<BankStatement> findByAccountIdInOrderByPeriodDescGeneratedAtDesc(List<String> accountIds);

}
