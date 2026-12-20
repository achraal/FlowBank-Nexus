package com.achraf.ebankservice.mapper;

import com.achraf.ebankservice.dto.BankAccountRequestDTO;
import com.achraf.ebankservice.dto.BankAccountResponseDTO;
import com.achraf.ebankservice.entities.BankAccount;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class BankAccountMapper {

    /**
     * Convertit un DTO de requête en entité BankAccount avec génération de l'UUID et de la date de création.
     *
     * @param dto données validées envoyées par le client
     * @return nouvelle entité BankAccount prête à être persistée
     */
    public BankAccount toEntity(BankAccountRequestDTO dto) {
        return BankAccount.builder()
                .id(UUID.randomUUID().toString())
                .createdAt(new Date())
                .balance(dto.balance())
                .type(dto.type())
                .customerId(dto.customerId())
                .build();
    }

    /**
     * Convertit une entité BankAccount en DTO de réponse exposé par l'API.
     *
     * @param account entité persistée en base de données
     * @return DTO contenant les informations du compte et du client associé
     */
    public BankAccountResponseDTO toResponseDTO(BankAccount account) {
        return new BankAccountResponseDTO(
                account.getId(),
                account.getCreatedAt(),
                account.getBalance(),
                account.getType(),
                account.getCustomerId(),
                account.getCustomer()
        );
    }
}
