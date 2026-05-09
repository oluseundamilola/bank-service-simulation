package com.app.bank.service.mapper;

import com.app.bank.domain.BankAccount;
import com.app.bank.domain.BankCustomer;
import com.app.bank.service.dto.BankAccountDTO;
import com.app.bank.service.dto.BankCustomerDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link BankAccount} and its DTO {@link BankAccountDTO}.
 */
@Mapper(componentModel = "spring")
public interface BankAccountMapper extends EntityMapper<BankAccountDTO, BankAccount> {
    @Mapping(target = "bankCustomer", source = "bankCustomer", qualifiedByName = "bankCustomerId")
    BankAccountDTO toDto(BankAccount s);

    @Named("bankCustomerId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BankCustomerDTO toDtoBankCustomerId(BankCustomer bankCustomer);
}
