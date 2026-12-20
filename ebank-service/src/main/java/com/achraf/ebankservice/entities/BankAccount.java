package com.achraf.ebankservice.entities;

import com.achraf.ebankservice.model.Customer;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "bank_account")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {
    @Id
    private String id;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(nullable = false)
    private double balance;

    @Column(length = 50)
    private String type;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Transient
    private Customer customer;
}
