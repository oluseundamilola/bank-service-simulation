package com.app.bank.domain;

import static com.app.bank.domain.BankAccountTestSamples.*;
import static com.app.bank.domain.BankCustomerTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.bank.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BankCustomerTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BankCustomer.class);
        BankCustomer bankCustomer1 = getBankCustomerSample1();
        BankCustomer bankCustomer2 = new BankCustomer();
        assertThat(bankCustomer1).isNotEqualTo(bankCustomer2);

        bankCustomer2.setId(bankCustomer1.getId());
        assertThat(bankCustomer1).isEqualTo(bankCustomer2);

        bankCustomer2 = getBankCustomerSample2();
        assertThat(bankCustomer1).isNotEqualTo(bankCustomer2);
    }

    @Test
    void bankAccountTest() {
        BankCustomer bankCustomer = getBankCustomerRandomSampleGenerator();
        BankAccount bankAccountBack = getBankAccountRandomSampleGenerator();

        bankCustomer.addBankAccount(bankAccountBack);
        assertThat(bankCustomer.getBankAccounts()).containsOnly(bankAccountBack);
        assertThat(bankAccountBack.getBankCustomer()).isEqualTo(bankCustomer);

        bankCustomer.removeBankAccount(bankAccountBack);
        assertThat(bankCustomer.getBankAccounts()).doesNotContain(bankAccountBack);
        assertThat(bankAccountBack.getBankCustomer()).isNull();

        bankCustomer.bankAccounts(new HashSet<>(Set.of(bankAccountBack)));
        assertThat(bankCustomer.getBankAccounts()).containsOnly(bankAccountBack);
        assertThat(bankAccountBack.getBankCustomer()).isEqualTo(bankCustomer);

        bankCustomer.setBankAccounts(new HashSet<>());
        assertThat(bankCustomer.getBankAccounts()).doesNotContain(bankAccountBack);
        assertThat(bankAccountBack.getBankCustomer()).isNull();
    }
}
