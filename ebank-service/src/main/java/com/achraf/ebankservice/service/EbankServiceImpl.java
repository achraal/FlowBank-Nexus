package com.achraf.ebankservice.service;

import com.achraf.ebankservice.dto.BankAccountRequestDTO;
import com.achraf.ebankservice.dto.BankAccountResponseDTO;
import com.achraf.ebankservice.entities.BankAccount;
import com.achraf.ebankservice.exceptions.BankAccountNotFoundException;
import com.achraf.ebankservice.exceptions.CustomerNotFoundException;
import com.achraf.ebankservice.feign.CustomerRestClient;
import com.achraf.ebankservice.mapper.BankAccountMapper;
import com.achraf.ebankservice.model.Customer;
import com.achraf.ebankservice.repository.BankAccountRepository;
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
public class EbankServiceImpl implements EbankService {

    private final BankAccountRepository accountRepository;
    private final CustomerRestClient customerRestClient;
    private final BankAccountMapper accountMapper;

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
        return accountRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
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
    public List<BankAccountResponseDTO> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId)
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
        return accountRepository.findByCustomerId(me.getId())
                .stream()
                .map(account -> {
                    account.setCustomer(me);
                    return accountMapper.toResponseDTO(account);
                })
                .toList();
    }

}
