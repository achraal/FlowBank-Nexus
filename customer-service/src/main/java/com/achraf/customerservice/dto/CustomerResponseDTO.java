package com.achraf.customerservice.dto;

public record CustomerResponseDTO(
        Long id,
        String name,
        String email
) {}
