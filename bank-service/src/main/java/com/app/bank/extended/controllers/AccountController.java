package com.app.bank.extended.controllers;

import com.app.bank.extended.service.AccountExtendedService;
import com.app.bank.service.dto.BankAccountDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountExtendedService accountExtendedService;


    @PostMapping("/create/{customerId}")
    public ResponseEntity<BankAccountDTO> createAccount(
        @PathVariable Long customerId
    ) {
        BankAccountDTO response = accountExtendedService.createAccount(customerId);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{accountNumber}")
    public ResponseEntity<BankAccountDTO> getAccount(
        @PathVariable String accountNumber
    ) {
        BankAccountDTO response = accountExtendedService.getAccount(accountNumber);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fund")
    public ResponseEntity<BankAccountDTO> fundAccount(
        @RequestParam String accountNumber,
        @RequestParam BigDecimal amount
    ) {
        BankAccountDTO response =
            accountExtendedService.fundAccount(accountNumber, amount);

        return ResponseEntity.ok(response);
    }
}
