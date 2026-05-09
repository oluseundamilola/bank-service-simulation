package com.app.bank.domain;

import static com.app.bank.domain.BankAccountTestSamples.*;
import static com.app.bank.domain.BankCustomerTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.bank.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BankAccountTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BankAccount.class);
        BankAccount bankAccount1 = getBankAccountSample1();
        BankAccount bankAccount2 = new BankAccount();
        assertThat(bankAccount1).isNotEqualTo(bankAccount2);

        bankAccount2.setId(bankAccount1.getId());
        assertThat(bankAccount1).isEqualTo(bankAccount2);

        bankAccount2 = getBankAccountSample2();
        assertThat(bankAccount1).isNotEqualTo(bankAccount2);
    }

    @Test
    void bankCustomerTest() {
        BankAccount bankAccount = getBankAccountRandomSampleGenerator();
        BankCustomer bankCustomerBack = getBankCustomerRandomSampleGenerator();

        bankAccount.setBankCustomer(bankCustomerBack);
        assertThat(bankAccount.getBankCustomer()).isEqualTo(bankCustomerBack);

        bankAccount.bankCustomer(null);
        assertThat(bankAccount.getBankCustomer()).isNull();
    }
}
