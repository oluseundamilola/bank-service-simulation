package com.app.bank.service.mapper;

import com.app.bank.domain.BankAccount;
import com.app.bank.domain.Transaction;
import com.app.bank.service.dto.BankAccountDTO;
import com.app.bank.service.dto.TransactionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Transaction} and its DTO {@link TransactionDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper extends EntityMapper<TransactionDTO, Transaction> {
    @Mapping(target = "fromAccount", source = "fromAccount", qualifiedByName = "bankAccountAccountNumber")
    @Mapping(target = "toAccount", source = "toAccount", qualifiedByName = "bankAccountAccountNumber")
    TransactionDTO toDto(Transaction s);

    @Named("bankAccountAccountNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "accountNumber", source = "accountNumber")
    BankAccountDTO toDtoBankAccountAccountNumber(BankAccount bankAccount);
}
