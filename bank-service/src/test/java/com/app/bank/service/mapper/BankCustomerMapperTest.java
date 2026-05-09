package com.app.bank.service.mapper;

import static com.app.bank.domain.BankCustomerAsserts.*;
import static com.app.bank.domain.BankCustomerTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BankCustomerMapperTest {

    private BankCustomerMapper bankCustomerMapper;

    @BeforeEach
    void setUp() {
        bankCustomerMapper = new BankCustomerMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBankCustomerSample1();
        var actual = bankCustomerMapper.toEntity(bankCustomerMapper.toDto(expected));
        assertBankCustomerAllPropertiesEquals(expected, actual);
    }
}
