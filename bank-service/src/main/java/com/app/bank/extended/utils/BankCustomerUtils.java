package com.app.bank.extended.utils;

import com.app.bank.domain.BankCustomer;
import com.app.bank.service.BankCustomerQueryService;
import com.app.bank.service.criteria.BankCustomerCriteria;
import com.app.bank.service.dto.BankCustomerDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import tech.jhipster.service.filter.StringFilter;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

@Component
public class BankCustomerUtils {

    private final BankCustomerQueryService bankCustomerQueryService;

    public BankCustomerUtils(BankCustomerQueryService bankCustomerQueryService) {
        this.bankCustomerQueryService = bankCustomerQueryService;
    }

    /**
     * Find a BankCustomer by email.
     */
    public Optional<BankCustomerDTO> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }

        BankCustomerCriteria criteria = new BankCustomerCriteria();
        StringFilter emailFilter = new StringFilter();
        emailFilter.setEquals(email.trim().toLowerCase());   // usually emails are stored in lowercase

        criteria.setEmail(emailFilter);

        Pageable pageable = PageRequest.of(0, 1);
        Page<BankCustomerDTO> page = bankCustomerQueryService.findByCriteria(criteria, pageable);

        return page.getContent().stream().findFirst();
    }

    public Optional<BankCustomerDTO> findByPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return Optional.empty();
        }

        BankCustomerCriteria criteria = new BankCustomerCriteria();
        StringFilter phoneNumberFilter = new StringFilter();
        phoneNumberFilter.setEquals(phoneNumber.trim());

        criteria.setPhoneNumber(phoneNumberFilter);

        Pageable pageable = PageRequest.of(0, 1);
        Page<BankCustomerDTO> page = bankCustomerQueryService.findByCriteria(criteria, pageable);

        return page.getContent().stream().findFirst();
    }


}
