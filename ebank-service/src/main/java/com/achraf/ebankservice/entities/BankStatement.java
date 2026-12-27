package com.achraf.ebankservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "bank_statements",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_statement_account_period",
                columnNames = {"account_id", "period"}
        )
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankStatement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(nullable = false)
    private Long customerId;

    /** Format : YYYY-MM (ex: 2026-12) */
    @Column(nullable = false, length = 7)
    private String period;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal openingBalance;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal closingBalance;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalDebit;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalCredit;

    @Column(nullable = false)
    private int operationCount;

    @Column(nullable = false)
    private Instant generatedAt;

    @OneToMany(mappedBy = "statement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<BankStatementLine> lines = new ArrayList<>();
}
