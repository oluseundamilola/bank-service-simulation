package com.app.bank.domain;

import static com.app.bank.domain.BankAccountTestSamples.*;
import static com.app.bank.domain.TransactionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.app.bank.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransactionTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Transaction.class);
        Transaction transaction1 = getTransactionSample1();
        Transaction transaction2 = new Transaction();
        assertThat(transaction1).isNotEqualTo(transaction2);

        transaction2.setId(transaction1.getId());
        assertThat(transaction1).isEqualTo(transaction2);

        transaction2 = getTransactionSample2();
        assertThat(transaction1).isNotEqualTo(transaction2);
    }

    @Test
    void fromAccountTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        BankAccount bankAccountBack = getBankAccountRandomSampleGenerator();

        transaction.setFromAccount(bankAccountBack);
        assertThat(transaction.getFromAccount()).isEqualTo(bankAccountBack);

        transaction.fromAccount(null);
        assertThat(transaction.getFromAccount()).isNull();
    }

    @Test
    void toAccountTest() {
        Transaction transaction = getTransactionRandomSampleGenerator();
        BankAccount bankAccountBack = getBankAccountRandomSampleGenerator();

        transaction.setToAccount(bankAccountBack);
        assertThat(transaction.getToAccount()).isEqualTo(bankAccountBack);

        transaction.toAccount(null);
        assertThat(transaction.getToAccount()).isNull();
    }
}
