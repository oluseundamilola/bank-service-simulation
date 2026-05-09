package com.app.bank.extended.service;

import com.app.bank.domain.BankAccount;
import com.app.bank.domain.BankCustomer;
import com.app.bank.extended.utils.BankAccountUtils;
import com.app.bank.repository.BankAccountRepository;
import com.app.bank.repository.BankCustomerRepository;
import com.app.bank.service.BankAccountService;
import com.app.bank.service.dto.BankAccountDTO;
import com.app.bank.service.mapper.BankAccountMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AccountExtendedService {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private  BankCustomerRepository bankCustomerRepository;
    @Autowired
    private  BankAccountMapper bankAccountMapper;
    @Autowired
    private  BankAccountUtils bankAccountUtils;
    @Autowired
    private  BankAccountService bankAccountService;


    public BankAccountDTO createAccount(Long bankCustomerId) {

        BankCustomer customer = bankCustomerRepository.findById(bankCustomerId)
            .orElseThrow(() -> new RuntimeException("Customer not found"));

        BankAccount account = new BankAccount();

        account.setBankCustomer(customer);
        account.setAccountNumber(generateAccountNumber());
        account.setCurrency("NGN");
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(com.app.bank.domain.enumeration.AccountStatus.ACTIVE);
        account.setCreatedAt(Instant.now());

        BankAccount saved = bankAccountRepository.save(account);

        return bankAccountMapper.toDto(saved);
    }


    public BankAccountDTO getAccount(String accountNumber) {

        return bankAccountUtils.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new RuntimeException("Account not found"));
    }


    public BankAccountDTO fundAccount(String accountNumber, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid amount");
        }


        Optional<BankAccountDTO> byAccountNumber = bankAccountUtils.findByAccountNumber(accountNumber);
        if(byAccountNumber.isEmpty()){
            throw new RuntimeException("Account not found");
        }

        BankAccountDTO account = byAccountNumber.get();

        if (account.getStatus() != com.app.bank.domain.enumeration.AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active");
        }

        BigDecimal newBalance = account.getBalance().add(amount);

        account.setBalance(newBalance);

        return bankAccountService.save(account);

    }


    private String generateAccountNumber() {


        return "10" + UUID.randomUUID()
            .toString()
            .replaceAll("[^0-9]", "")
            .substring(0, 8);
    }
}
