package com.app.bank.extended.utils;

import com.app.bank.domain.enumeration.AccountStatus;
import com.app.bank.service.BankAccountQueryService;
import com.app.bank.service.TransactionQueryService;
import com.app.bank.service.criteria.BankAccountCriteria;
import com.app.bank.service.criteria.TransactionCriteria;
import com.app.bank.service.dto.BankAccountDTO;
import com.app.bank.service.dto.TransactionDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import tech.jhipster.service.filter.LongFilter;
import tech.jhipster.service.filter.StringFilter;

import java.util.List;
import java.util.Optional;

@Component
public class BankAccountUtils {

    @Autowired
    private BankAccountQueryService bankAccountQueryService;

    @Autowired
    private TransactionQueryService transactionQueryService;


    public Optional<BankAccountDTO> findByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        BankAccountCriteria criteria = new BankAccountCriteria();
        StringFilter accountNumberFilter = new StringFilter();
        accountNumberFilter.setEquals(accountNumber.trim());
        criteria.setAccountNumber(accountNumberFilter);

        Pageable pageable = PageRequest.of(0, 1);
        List<BankAccountDTO> results = bankAccountQueryService.findByCriteria(criteria, pageable).getContent();

        return results.stream().findFirst();
    }

    public TransactionDTO findTransactionByRef(String ref) {


        TransactionCriteria criteria = new TransactionCriteria();
        StringFilter refFilter = new StringFilter();
        refFilter.setEquals(ref.trim());
        criteria.setTransactionReference(refFilter);

        Pageable pageable = PageRequest.of(0, 1);
        TransactionDTO transactionDTO = transactionQueryService.findByCriteria(criteria, pageable).stream().findFirst().orElseThrow();

        return transactionDTO;
    }


    public Optional<BankAccountDTO> findCustomerBankAccount(Long customerId) {
        if (customerId == null) {
            return Optional.empty();
        }

        BankAccountCriteria criteria = new BankAccountCriteria();
        LongFilter customerIdFilter = new LongFilter();
        customerIdFilter.setEquals(customerId);
        criteria.setBankCustomerId(customerIdFilter);
        Pageable pageable = PageRequest.of(0, 1);
        return bankAccountQueryService.findByCriteria(criteria, pageable).getContent().stream().findFirst();
    }


    public List<BankAccountDTO> getActiveAccounts() {

        BankAccountCriteria criteria = new BankAccountCriteria();
        BankAccountCriteria.AccountStatusFilter statusFilter = new BankAccountCriteria.AccountStatusFilter();
        statusFilter.setEquals(AccountStatus.ACTIVE);
        criteria.setStatus(statusFilter);

        Pageable pageable = PageRequest.of(0, 1000);
        return bankAccountQueryService.findByCriteria(criteria, pageable).getContent();
    }


    public List<BankAccountDTO> findActiveAccountsByCustomerId(Long bankCustomerId, Pageable pageable) {
        if (bankCustomerId == null) {
            return List.of();
        }

        BankAccountCriteria criteria = new BankAccountCriteria();

        LongFilter bankCustomerIdFilter = new LongFilter();
        bankCustomerIdFilter.setEquals(bankCustomerId);
        criteria.setBankCustomerId(bankCustomerIdFilter);

        BankAccountCriteria.AccountStatusFilter statusFilter = new BankAccountCriteria.AccountStatusFilter();
        statusFilter.setEquals(AccountStatus.ACTIVE);
        criteria.setStatus(statusFilter);

        return bankAccountQueryService.findByCriteria(criteria, pageable).getContent();
    }


    public Optional<BankAccountDTO> findFirstAccountByBankCustomerId(Long bankCustomerId) {
        if (bankCustomerId == null) {
            return Optional.empty();
        }

        BankAccountCriteria criteria = new BankAccountCriteria();
        LongFilter bankCustomerIdFilter = new LongFilter();
        bankCustomerIdFilter.setEquals(bankCustomerId);
        criteria.setBankCustomerId(bankCustomerIdFilter);

        Pageable pageable = PageRequest.of(0, 1);
        List<BankAccountDTO> results = bankAccountQueryService.findByCriteria(criteria, pageable).getContent();

        return results.stream().findFirst();
    }


    public boolean existsByAccountNumber(String accountNumber) {
        return findByAccountNumber(accountNumber).isPresent();
    }

    /**
     * Check if a customer has any accounts
     */
    public boolean hasAccounts(Long bankCustomerId) {
        if (bankCustomerId == null) {
            return false;
        }

        BankAccountCriteria criteria = new BankAccountCriteria();
        LongFilter bankCustomerIdFilter = new LongFilter();
        bankCustomerIdFilter.setEquals(bankCustomerId);
        criteria.setBankCustomerId(bankCustomerIdFilter);

        Pageable pageable = PageRequest.of(0, 1);
        List<BankAccountDTO> results = bankAccountQueryService.findByCriteria(criteria, pageable).getContent();

        return !results.isEmpty();
    }
}
