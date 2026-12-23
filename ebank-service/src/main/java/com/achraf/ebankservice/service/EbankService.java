package com.achraf.ebankservice.service;

import com.achraf.ebankservice.dto.*;

import java.util.List;

public interface EbankService {
    /**
     * Récupère la liste complète des comptes bancaires.
     *
     * @return liste des comptes au format {@link BankAccountResponseDTO}
     */
    List<BankAccountResponseDTO> getAllBankAccounts();

    /**
     * Recherche un compte bancaire par son identifiant unique et enrichit les données client via Feign.
     *
     * @param id identifiant UUID du compte
     * @return compte correspondant au format {@link BankAccountResponseDTO}
     */
    BankAccountResponseDTO getAccountById(String id);

    /**
     * Récupère tous les comptes bancaires rattachés à un client.
     *
     * @param customerId identifiant du client
     * @return liste des comptes du client
     */
    List<BankAccountResponseDTO> getAccountsByCustomerId(Long customerId);

    /**
     * Crée et enregistre un nouveau compte bancaire après vérification de l'existence du client.
     *
     * @param request données validées du compte à créer
     * @return compte créé avec son identifiant UUID et sa date de création
     */
    BankAccountResponseDTO save(BankAccountRequestDTO request);

    /**
     * Supprime un compte bancaire par son identifiant.
     *
     * @param id identifiant UUID du compte à supprimer
     */
    void deleteAccount(String id);

    /**
     * Met à jour les informations d'un compte bancaire existant.
     *
     * @param id      identifiant UUID du compte à modifier
     * @param request nouvelles données validées du compte
     * @return compte mis à jour
     */
    BankAccountResponseDTO updateAccount(String id, BankAccountRequestDTO request);

    /**
     * Récupère tous les comptes bancaires appartenant au client connecté.
     *
     * @return liste des comptes du client connecté
     */
    List<BankAccountResponseDTO> getMyAccounts();
    OperationResponseDTO recordOperation(String accountId, OperationRequestDTO request);
    List<OperationResponseDTO> getOperationsByAccountId(String accountId);
    /**
     * Retourne l'historique des opérations d'un compte appartenant au client connecté.
     *
     * @param accountId identifiant du compte
     * @return liste des opérations du compte
     */
    List<OperationResponseDTO> getMyAccountOperations(String accountId);
    /**
     * Effectue un virement entre le compte source du client connecté et un compte destinataire.
     * Génère un DEBIT sur la source et un CREDIT sur la destination, puis publie les 2 événements Kafka.
     */
    void transfer(TransferRequestDTO request);

}
