package com.achraf.ebankservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bank_statement_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankStatementLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statement_id", nullable = false)
    @JsonIgnore
    private BankStatement statement;

    private Instant operationDate;
    private String type; // DEBIT ou CREDIT
    private BigDecimal amount;
    private String description;
}
