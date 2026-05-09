package com.app.bank.service;

import com.app.bank.domain.*; // for static metamodels
import com.app.bank.domain.BankCustomer;
import com.app.bank.repository.BankCustomerRepository;
import com.app.bank.service.criteria.BankCustomerCriteria;
import com.app.bank.service.dto.BankCustomerDTO;
import com.app.bank.service.mapper.BankCustomerMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link BankCustomer} entities in the database.
 * The main input is a {@link BankCustomerCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link BankCustomerDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class BankCustomerQueryService extends QueryService<BankCustomer> {

    private static final Logger LOG = LoggerFactory.getLogger(BankCustomerQueryService.class);

    private final BankCustomerRepository bankCustomerRepository;

    private final BankCustomerMapper bankCustomerMapper;

    public BankCustomerQueryService(BankCustomerRepository bankCustomerRepository, BankCustomerMapper bankCustomerMapper) {
        this.bankCustomerRepository = bankCustomerRepository;
        this.bankCustomerMapper = bankCustomerMapper;
    }

    /**
     * Return a {@link Page} of {@link BankCustomerDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<BankCustomerDTO> findByCriteria(BankCustomerCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<BankCustomer> specification = createSpecification(criteria);
        return bankCustomerRepository.findAll(specification, page).map(bankCustomerMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(BankCustomerCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<BankCustomer> specification = createSpecification(criteria);
        return bankCustomerRepository.count(specification);
    }

    /**
     * Function to convert {@link BankCustomerCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<BankCustomer> createSpecification(BankCustomerCriteria criteria) {
        Specification<BankCustomer> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), BankCustomer_.id),
                buildStringSpecification(criteria.getFirstName(), BankCustomer_.firstName),
                buildStringSpecification(criteria.getLastName(), BankCustomer_.lastName),
                buildStringSpecification(criteria.getEmail(), BankCustomer_.email),
                buildStringSpecification(criteria.getPhoneNumber(), BankCustomer_.phoneNumber),
                buildRangeSpecification(criteria.getDateOfBirth(), BankCustomer_.dateOfBirth),
                buildRangeSpecification(criteria.getCreatedAt(), BankCustomer_.createdAt),
                buildSpecification(criteria.getBankAccountId(), root ->
                    root.join(BankCustomer_.bankAccounts, JoinType.LEFT).get(BankAccount_.id)
                )
            );
        }
        return specification;
    }
}
