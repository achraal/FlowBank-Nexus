package com.achraf.customerservice.mapper;

import com.achraf.customerservice.dto.CustomerRequestDTO;
import com.achraf.customerservice.dto.CustomerResponseDTO;
import com.achraf.customerservice.entities.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    /**
     * Convertit un DTO de requête en entité Customer pour la persistance.
     *
     * @param dto données validées envoyées par le client
     * @return nouvelle entité Customer non persistée
     */
    public Customer toEntity(CustomerRequestDTO dto) {
        return Customer.builder()
                .name(dto.name())
                .email(dto.email())
                .build();
    }

    /**
     * Convertit une entité Customer en DTO de réponse exposé par l'API.
     *
     * @param customer entité persistée en base de données
     * @return DTO contenant uniquement les données publiques du client
     */
    public CustomerResponseDTO toResponseDTO(Customer customer) {
        return new CustomerResponseDTO(
                customer.getId(),
                customer.getName(),
                customer.getEmail()
        );
    }
}
