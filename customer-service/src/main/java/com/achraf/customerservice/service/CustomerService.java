package com.achraf.customerservice.service;

import com.achraf.customerservice.dto.CustomerRequestDTO;
import com.achraf.customerservice.dto.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {
    /**
     * Récupère la liste complète des clients.
     *
     * @return liste des clients au format {@link CustomerResponseDTO}
     */
    List<CustomerResponseDTO> getAllCustomers();
    /**
     * Recherche un client par son identifiant unique.
     *
     * @param id identifiant du client
     * @return client correspondant au format {@link CustomerResponseDTO}
     */
    CustomerResponseDTO getCustomerById(Long id);
    /**
     * Crée et enregistre un nouveau client après vérification de l'unicité de l'email.
     *
     * @param request données validées du client à créer
     * @return client créé avec son identifiant généré
     */
    CustomerResponseDTO saveCustomer(CustomerRequestDTO request);
    /**
     * Met à jour les informations d'un client existant.
     *
     * @param id identifiant du client à modifier
     * @param request nouvelles données validées du client
     * @return client mis à jour
     */
    CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request);
    /**
     * Supprime un client à partir de son identifiant.
     *
     * @param id identifiant du client à supprimer
     */
    void deleteCustomer(Long id);

    /**
     * Récupère un client par son adresse email.
     *
     * @param email email du client authentifié
     * @return client correspondant au format {@link CustomerResponseDTO}
     */
    CustomerResponseDTO getCustomerByEmail(String email);

}
