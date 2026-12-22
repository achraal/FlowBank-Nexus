package com.achraf.creditservice.mapper;

import com.achraf.creditservice.dto.CreditRequestResponseDTO;
import com.achraf.creditservice.entities.CreditRequest;
import org.springframework.stereotype.Component;

@Component
public class CreditMapper {

    /**
     * Convertit une entité {@link CreditRequest} en DTO de réponse.
     *
     * @param entity demande persistée
     * @return DTO exposé par l'API REST ou MCP
     */
    public CreditRequestResponseDTO toResponseDTO(CreditRequest entity) {
        return new CreditRequestResponseDTO(
                entity.getId(),
                entity.getReference(),
                entity.getAmount(),
                entity.getDurationMonths(),
                entity.getStatus(),
                entity.getDecisionReason(),
                entity.getUserSub(),
                entity.getCustomerEmail(),
                entity.getChannel(),
                entity.getCreatedAt(),
                entity.getDecidedAt(),
                entity.getDecidedBy()
        );
    }
}
