package com.achraf.ebankservice.service;

import com.achraf.ebankservice.dto.*;
import com.achraf.ebankservice.entities.AccountOperation;
import com.achraf.ebankservice.entities.BankAccount;
import com.achraf.ebankservice.entities.OperationType;
import com.achraf.ebankservice.exceptions.BankAccountNotFoundException;
import com.achraf.ebankservice.exceptions.CustomerNotFoundException;
import com.achraf.ebankservice.feign.CustomerRestClient;
import com.achraf.ebankservice.kafka.OperationEventProducer;
import com.achraf.ebankservice.mapper.BankAccountMapper;
import com.achraf.ebankservice.model.Customer;
import com.achraf.ebankservice.repository.AccountOperationRepository;
import com.achraf.ebankservice.repository.BankAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.achraf.ebankservice.exceptions.InsufficientBalanceException;


import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class EbankServiceImpl implements EbankService {

    private final BankAccountRepository accountRepository;
    private final CustomerRestClient customerRestClient;
    private final BankAccountMapper accountMapper;
    private final AccountOperationRepository accountOperationRepository;
    private final OperationEventProducer operationEventProducer;

    /**
     * Récupère tous les comptes bancaires en lecture seule et les convertit en DTO.
     * Exposé également comme outil MCP ({@code getAllBankAccounts}).
     *
     * @return liste de tous les comptes bancaires
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get all bank accounts")
    public List<BankAccountResponseDTO> getAllBankAccounts() {
        return accountRepository.findAllByOrderByCreatedAtAsc()
                .stream()
                .map(accountMapper::toResponseDTO)
                .toList();
    }

    /**
     * Récupère un compte bancaire par son identifiant en lecture seule et charge son client via OpenFeign.
     * Exposé également comme outil MCP ({@code getAccountById}).
     *
     * @param id identifiant UUID du compte recherché
     * @return DTO du compte trouvé avec les informations client
     * @throws BankAccountNotFoundException si aucun compte ne correspond à l'identifiant
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get a bank account by id")
    public BankAccountResponseDTO getAccountById(
            @McpToolParam(description = "The bank account id") String id) {
        BankAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with id: " + id));
        account.setCustomer(customerRestClient.getCustomerById(account.getCustomerId()));
        return accountMapper.toResponseDTO(account);
    }

    /**
     * Récupère tous les comptes bancaires associés à un client donné en lecture seule.
     *
     * @param customerId identifiant du client
     * @return liste des comptes appartenant à ce client
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get all bank accounts belonging to a specific customerId")
    public List<BankAccountResponseDTO> getAccountsByCustomerId(
            @McpToolParam(description = "The customer id") Long customerId) {
        return accountRepository.findByCustomerIdOrderByCreatedAtAsc(customerId)
                .stream()
                .map(accountMapper::toResponseDTO)
                .toList();
    }

    /**
     * Enregistre un nouveau compte bancaire après vérification de la disponibilité du client via OpenFeign.
     * Exposé également comme outil MCP ({@code save}).
     *
     * @param request données du compte à sauvegarder (balance, type, customerId)
     * @return DTO du compte persisté
     * @throws CustomerNotFoundException si le client n'existe pas
     */
    @Override
    @McpTool(description = "Save a new bank account")
    public BankAccountResponseDTO save(
            @McpToolParam(description = "The bank account to save (balance, type, customerId)") BankAccountRequestDTO request) {
        Customer customer = customerRestClient.getCustomerById(request.customerId());
        if (customer == null) {
            throw new CustomerNotFoundException("Customer not found with id: " + request.customerId());
        }
        BankAccount account = accountMapper.toEntity(request);
        account.setCustomer(customer);
        BankAccount saved = accountRepository.save(account);
        saved.setCustomer(customer);
        return accountMapper.toResponseDTO(saved);
    }

    /**
     * Supprime définitivement un compte bancaire par son identifiant.
     *
     * @param id identifiant UUID du compte à supprimer
     * @throws BankAccountNotFoundException si le compte n'existe pas
     */
    @Override
    public void deleteAccount(String id) {
        if (!accountRepository.existsById(id)) {
            throw new BankAccountNotFoundException("BankAccount not found with id: " + id);
        }
        accountRepository.deleteById(id);
    }

    /**
     * Met à jour le solde, le type et le client d'un compte bancaire existant.
     *
     * @param id      identifiant UUID du compte à modifier
     * @param request nouvelles données validées
     * @return DTO du compte après mise à jour
     * @throws BankAccountNotFoundException si le compte n'existe pas
     * @throws CustomerNotFoundException    si le nouveau client n'existe pas
     */
    @Override
    public BankAccountResponseDTO updateAccount(String id, BankAccountRequestDTO request) {
        BankAccount account = accountRepository.findById(id)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with id: " + id));
        Customer customer = customerRestClient.getCustomerById(request.customerId());
        if (customer == null) {
            throw new CustomerNotFoundException("Customer not found with id: " + request.customerId());
        }
        account.setBalance(request.balance());
        account.setType(request.type());
        account.setCustomerId(request.customerId());
        account.setCustomer(customer);
        BankAccount updated = accountRepository.save(account);
        updated.setCustomer(customer);
        return accountMapper.toResponseDTO(updated);
    }
    /**
     * Récupère l'identité du client connecté via {@code customer-service /customers/me}
     * puis retourne uniquement ses propres comptes bancaires.
     *
     * @return liste des comptes appartenant au client connecté
     */
    @Override
    @Transactional(readOnly = true)
    public List<BankAccountResponseDTO> getMyAccounts() {
        Customer me = customerRestClient.getMyProfile();
        return accountRepository.findByCustomerIdOrderByCreatedAtAsc(me.getId())
                .stream()
                .map(account -> {
                    account.setCustomer(me);
                    return accountMapper.toResponseDTO(account);
                })
                .toList();
    }
    /**
     * Enregistre une opération de débit ou de crédit sur un compte, met à jour son solde,
     * puis publie un événement dans Apache Kafka pour l'analyse en temps réel.
     *
     * @param accountId identifiant du compte cible
     * @param request   données validées de l'opération
     * @return DTO de l'opération enregistrée
     */
    @Override
    public OperationResponseDTO recordOperation(String accountId, OperationRequestDTO request) {
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with id: " + accountId));

        double amount = request.amount().doubleValue();
        if (request.type() == OperationType.DEBIT) {
            if (account.getBalance() < amount) {
                throw new InsufficientBalanceException("Solde insuffisant pour effectuer ce débit.");
            }
            account.setBalance(account.getBalance() - amount);
        } else {
            account.setBalance(account.getBalance() + amount);
        }
        accountRepository.save(account);

        AccountOperation op = AccountOperation.builder()
                .bankAccount(account)
                .type(request.type())
                .amount(request.amount())
                .description(request.description())
                .operationDate(LocalDateTime.now())
                .build();
        AccountOperation saved = accountOperationRepository.save(op);

        operationEventProducer.publish(accountMapper.toOperationEvent(saved));

        return accountMapper.toOperationResponseDTO(saved);
    }

    /**
     * Retourne l'historique des opérations d'un compte bancaire.
     *
     * @param accountId identifiant du compte
     * @return liste des opérations triées par date décroissante
     */
    @Override
    @Transactional(readOnly = true)
    @McpTool(description = "Get the operation history of a bank account by accountId")
    public List<OperationResponseDTO> getOperationsByAccountId(
            @McpToolParam(description = "The bank account id") String accountId) {
        return accountOperationRepository.findByBankAccountIdOrderByOperationDateDesc(accountId)
                .stream()
                .map(accountMapper::toOperationResponseDTO)
                .toList();
    }

    /**
     * Vérifie que le compte appartient bien au client authentifié (via /customers/me)
     * avant de retourner son historique d'opérations.
     *
     * @param accountId identifiant du compte demandé
     * @return liste des opérations triées par date décroissante
     */
    @Override
    @Transactional(readOnly = true)
    public List<OperationResponseDTO> getMyAccountOperations(String accountId) {
        Customer me = customerRestClient.getMyProfile();
        BankAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found with id: " + accountId));
        if (!account.getCustomerId().equals(me.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous n'êtes pas autorisé à consulter les opérations de ce compte.");
        }
        return accountOperationRepository.findByBankAccountIdOrderByOperationDateDesc(accountId)
                .stream()
                .map(accountMapper::toOperationResponseDTO)
                .toList();
    }
    @Override
    public void transfer(TransferRequestDTO request) {
        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new IllegalArgumentException("Le compte source et le compte destinataire doivent être différents.");
        }

        // 1. Vérifier que le compte source appartient bien au client connecté
        Customer me = customerRestClient.getMyProfile();
        BankAccount source = accountRepository.findById(request.sourceAccountId())
                .orElseThrow(() -> new BankAccountNotFoundException("Compte source introuvable : " + request.sourceAccountId()));
        if (!source.getCustomerId().equals(me.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Ce compte source ne vous appartient pas.");
        }

        // 2. Récupérer le compte destinataire et son propriétaire
        BankAccount destination = accountRepository.findById(request.destinationAccountId())
                .orElseThrow(() -> new BankAccountNotFoundException("Compte destinataire introuvable : " + request.destinationAccountId()));

        Customer destOwner = customerRestClient.getCustomerById(destination.getCustomerId());
        String sourceOwnerName = me.getName() != null ? me.getName() : request.sourceAccountId();
        String destOwnerName = (destOwner != null && destOwner.getName() != null)
                ? destOwner.getName()
                : request.destinationAccountId();

        String motif = (request.description() != null && !request.description().isBlank())
                ? request.description()
                : "Virement";

        // 3. Débiter le compte source (publie l'événement DEBIT dans Kafka)
        recordOperation(
                request.sourceAccountId(),
                new OperationRequestDTO(
                        OperationType.DEBIT,
                        request.amount(),
                        motif + " vers " + destOwnerName + " (" + request.destinationAccountId() + ")"
                )
        );

        // 4. Créditer le compte destinataire (publie l'événement CREDIT dans Kafka)
        recordOperation(
                request.destinationAccountId(),
                new OperationRequestDTO(
                        OperationType.CREDIT,
                        request.amount(),
                        motif + " de " + sourceOwnerName + " (" + request.sourceAccountId() + ")"
                )
        );
    }

}
