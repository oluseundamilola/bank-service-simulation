package com.app.bank.service.mapper;

import static com.app.bank.domain.BankAccountAsserts.*;
import static com.app.bank.domain.BankAccountTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BankAccountMapperTest {

    private BankAccountMapper bankAccountMapper;

    @BeforeEach
    void setUp() {
        bankAccountMapper = new BankAccountMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBankAccountSample1();
        var actual = bankAccountMapper.toEntity(bankAccountMapper.toDto(expected));
        assertBankAccountAllPropertiesEquals(expected, actual);
    }
}
