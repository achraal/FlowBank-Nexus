package com.achraf.customerservice.service;

import com.achraf.customerservice.dto.CustomerRequestDTO;
import com.achraf.customerservice.dto.CustomerResponseDTO;
import com.achraf.customerservice.entities.Customer;
import com.achraf.customerservice.exceptions.CustomerNotFoundException;
import com.achraf.customerservice.exceptions.EmailAlreadyExistsException;
import com.achraf.customerservice.mapper.CustomerMapper;
import com.achraf.customerservice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    /**
     * Récupère tous les clients en lecture seule et les convertit en DTO.
     * Exposé également comme outil MCP ({@code getAllCustomers}).
     *
     * @return liste de tous les clients
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get all customers")
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(customerMapper::toResponseDTO)
                .toList();
    }

    /**
     * Récupère un client par son identifiant en lecture seule.
     * Exposé également comme outil MCP ({@code getCustomerById}).
     *
     * @param id identifiant du client recherché
     * @return DTO du client trouvé
     * @throws CustomerNotFoundException si aucun client ne correspond à l'identifiant
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Find a customer by id")
    public CustomerResponseDTO getCustomerById(
            @McpToolParam(description = "The customer id") Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));
        return customerMapper.toResponseDTO(customer);
    }

    /**
     * Enregistre un nouveau client après contrôle de l'unicité de l'email.
     * Exposé également comme outil MCP ({@code saveCustomer}).
     *
     * @param request données du client à sauvegarder (nom, email)
     * @return DTO du client persisté
     * @throws EmailAlreadyExistsException si l'email est déjà utilisé
     */
    @Override
    @McpTool(description = "Save a new customer")
    public CustomerResponseDTO saveCustomer(
            @McpToolParam(description = "The customer data (name, email)") CustomerRequestDTO request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already in use: " + request.email());
        }
        Customer saved = customerRepository.save(customerMapper.toEntity(request));
        return customerMapper.toResponseDTO(saved);
    }

    /**
     * Met à jour le nom et l'email d'un client existant en vérifiant l'unicité du nouvel email.
     *
     * @param id identifiant du client à mettre à jour
     * @param request nouvelles données validées
     * @return DTO du client après mise à jour
     * @throws CustomerNotFoundException si le client n'existe pas
     * @throws EmailAlreadyExistsException si le nouvel email appartient déjà à un autre client
     */
    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        if (!customer.getEmail().equals(request.email()) && customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already in use: " + request.email());
        }

        customer.setName(request.name());
        customer.setEmail(request.email());
        return customerMapper.toResponseDTO(customerRepository.save(customer));
    }

    /**
     * Supprime définitivement un client existant par son identifiant.
     *
     * @param id identifiant du client à supprimer
     * @throws CustomerNotFoundException si le client n'existe pas
     */
    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new CustomerNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    /**
     * Récupère le profil d'un client à partir de son email en lecture seule.
     *
     * @param email email extrait du JWT Keycloak
     * @return DTO du client trouvé
     * @throws CustomerNotFoundException si aucun client ne correspond à cet email
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get a customer's profile information by email")
    public CustomerResponseDTO getCustomerByEmail(
            @McpToolParam(description = "The customer email") String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + email));
        return customerMapper.toResponseDTO(customer);
    }

}
