package com.app.bank.repository;

import com.app.bank.domain.BankCustomer;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the BankCustomer entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BankCustomerRepository extends JpaRepository<BankCustomer, Long>, JpaSpecificationExecutor<BankCustomer> {}
