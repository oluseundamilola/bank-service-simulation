package com.app.bank.extended.controllers;

import com.app.bank.extended.service.BankCustomerExtendedService;
import com.app.bank.service.dto.BankCustomerDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private BankCustomerExtendedService bankCustomerExtendedService;

    /**
     * Onboard a new customer
     */
    @PostMapping("/onboard")
    public ResponseEntity<BankCustomerDTO> onboardCustomer(
        @RequestBody BankCustomerDTO request
    ) {
        BankCustomerDTO response =
            bankCustomerExtendedService.onboardCustomer(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get customer by email
     */
    @GetMapping("/email")
    public ResponseEntity<BankCustomerDTO> getByEmail(
        @RequestParam String email
    ) {
        BankCustomerDTO response =
            bankCustomerExtendedService.getCustomerByEmail(email);

        return ResponseEntity.ok(response);
    }

    /**
     * Get customer by phone number
     */
    @GetMapping("/phone")
    public ResponseEntity<BankCustomerDTO> getByPhoneNumber(
        @RequestParam String phoneNumber
    ) {
        BankCustomerDTO response =
            bankCustomerExtendedService.getCustomerByPhoneNumber(phoneNumber);

        return ResponseEntity.ok(response);
    }
}
