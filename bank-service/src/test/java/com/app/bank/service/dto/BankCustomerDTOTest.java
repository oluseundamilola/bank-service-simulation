package com.app.bank.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.app.bank.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BankCustomerDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BankCustomerDTO.class);
        BankCustomerDTO bankCustomerDTO1 = new BankCustomerDTO();
        bankCustomerDTO1.setId(1L);
        BankCustomerDTO bankCustomerDTO2 = new BankCustomerDTO();
        assertThat(bankCustomerDTO1).isNotEqualTo(bankCustomerDTO2);
        bankCustomerDTO2.setId(bankCustomerDTO1.getId());
        assertThat(bankCustomerDTO1).isEqualTo(bankCustomerDTO2);
        bankCustomerDTO2.setId(2L);
        assertThat(bankCustomerDTO1).isNotEqualTo(bankCustomerDTO2);
        bankCustomerDTO1.setId(null);
        assertThat(bankCustomerDTO1).isNotEqualTo(bankCustomerDTO2);
    }
}
