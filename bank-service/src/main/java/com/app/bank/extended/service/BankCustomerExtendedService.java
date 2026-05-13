package com.app.bank.extended.service;

import com.app.bank.domain.BankCustomer;
import com.app.bank.extended.DTOs.DefaultResponse;
import com.app.bank.repository.BankCustomerRepository;
import com.app.bank.service.dto.BankCustomerDTO;
import com.app.bank.service.mapper.BankCustomerMapper;
import com.app.bank.extended.utils.BankCustomerUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class BankCustomerExtendedService {

    @Autowired
    private  BankCustomerRepository bankCustomerRepository;
    @Autowired
    private  BankCustomerMapper bankCustomerMapper;
    @Autowired
    private  BankCustomerUtils bankCustomerUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public BankCustomerDTO onboardCustomer(BankCustomerDTO request) {

        validateCustomerRequest(request);

        // Check email uniqueness
        Optional<BankCustomerDTO> existingEmail =
            bankCustomerUtils.findByEmail(request.getEmail());

        if (existingEmail.isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Check phone uniqueness
        Optional<BankCustomerDTO> existingPhone =
            bankCustomerUtils.findByPhoneNumber(request.getPhoneNumber());

        if (existingPhone.isPresent()) {
            throw new RuntimeException("Phone number already exists");
        }

        // Create customer entity
        BankCustomer customer = bankCustomerMapper.toEntity(request);

        customer.setCreatedAt(Instant.now());


        BankCustomer savedCustomer =
            bankCustomerRepository.save(customer);

        return bankCustomerMapper.toDto(savedCustomer);
    }

    /**
     * Find customer by email.
     */
    public BankCustomerDTO getCustomerByEmail(String email) {

        return bankCustomerUtils.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("Customer not found with email: " + email)
            );
    }

    /**
     * Find customer by phone number.
     */
    public BankCustomerDTO getCustomerByPhoneNumber(String phoneNumber) {

        return bankCustomerUtils.findByPhoneNumber(phoneNumber)
            .orElseThrow(() ->
                new RuntimeException("Customer not found with phone number: " + phoneNumber)
            );
    }

    /**
     * Validate onboarding request.
     */
    private void validateCustomerRequest(BankCustomerDTO request) {

        if (request == null) {
            throw new RuntimeException("Request cannot be null");
        }

        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new RuntimeException("First name is required");
        }

        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new RuntimeException("Last name is required");
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new RuntimeException("Email is required");
        }

        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            throw new RuntimeException("Phone number is required");
        }
    }


}
