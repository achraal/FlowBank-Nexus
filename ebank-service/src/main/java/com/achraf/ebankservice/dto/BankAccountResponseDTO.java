package com.achraf.ebankservice.dto;

import com.achraf.ebankservice.model.Customer;

import java.util.Date;

public record BankAccountResponseDTO(
        String id,
        Date createdAt,
        double balance,
        String type,
        Long customerId,
        Customer customer
) {}
