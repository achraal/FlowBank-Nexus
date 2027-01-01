package com.achraf.creditservice.repository;

import com.achraf.creditservice.entities.CreditRequest;
import com.achraf.creditservice.entities.CreditStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface CreditRequestRepository
        extends JpaRepository<CreditRequest, Long>, JpaSpecificationExecutor<CreditRequest> {

    List<CreditRequest> findByUserSubOrderByCreatedAtDesc(String userSub);
    List<CreditRequest> findByStatusOrderByCreatedAtDesc(CreditStatus status);
    List<CreditRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(CreditStatus status);

    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM CreditRequest c WHERE c.status = :status")
    BigDecimal sumAmountByStatus(CreditStatus status);
}
