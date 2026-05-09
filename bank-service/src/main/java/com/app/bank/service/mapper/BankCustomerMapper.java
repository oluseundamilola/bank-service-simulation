package com.app.bank.service.mapper;

import com.app.bank.domain.BankCustomer;
import com.app.bank.service.dto.BankCustomerDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link BankCustomer} and its DTO {@link BankCustomerDTO}.
 */
@Mapper(componentModel = "spring")
public interface BankCustomerMapper extends EntityMapper<BankCustomerDTO, BankCustomer> {}
