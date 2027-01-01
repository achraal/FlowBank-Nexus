package com.achraf.ebankservice.mapper;

import com.achraf.ebankservice.dto.BankAccountRequestDTO;
import com.achraf.ebankservice.dto.BankAccountResponseDTO;
import com.achraf.ebankservice.dto.OperationResponseDTO;
import com.achraf.ebankservice.entities.AccountOperation;
import com.achraf.ebankservice.entities.BankAccount;
import com.achraf.ebankservice.events.AccountOperationEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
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
    /**
     * Convertit une entité {@link AccountOperation} en DTO de réponse.
     *
     * @param operation entité persistée en base de données
     * @return DTO exposé par l'API
     */
    public OperationResponseDTO toOperationResponseDTO(AccountOperation operation) {
        return new OperationResponseDTO(
                operation.getId(),
                operation.getBankAccount().getId(),
                operation.getType(),
                operation.getAmount(),
                operation.getDescription(),
                operation.getOperationDate()
        );
    }

    /**
     * Convertit une opération persistée en événement Kafka {@link AccountOperationEvent}.
     *
     * @param operation entité persistée
     * @return événement prêt à être publié sur le topic Kafka
     */
    public AccountOperationEvent toOperationEvent(AccountOperation operation) {
        return new AccountOperationEvent(
                operation.getId(),
                operation.getBankAccount().getId(),
                operation.getType().name(),
                operation.getAmount(),
                Instant.now()
        );
    }

}
