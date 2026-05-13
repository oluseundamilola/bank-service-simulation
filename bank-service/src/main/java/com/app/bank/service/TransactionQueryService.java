package com.app.bank.service;

import com.app.bank.domain.*; // for static metamodels
import com.app.bank.domain.Transaction;
import com.app.bank.repository.TransactionRepository;
import com.app.bank.service.criteria.TransactionCriteria;
import com.app.bank.service.dto.TransactionDTO;
import com.app.bank.service.mapper.TransactionMapper;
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
 * Service for executing complex queries for {@link Transaction} entities in the database.
 * The main input is a {@link TransactionCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransactionDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransactionQueryService extends QueryService<Transaction> {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionQueryService.class);

    private final TransactionRepository transactionRepository;

    private final TransactionMapper transactionMapper;

    public TransactionQueryService(TransactionRepository transactionRepository, TransactionMapper transactionMapper) {
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    /**
     * Return a {@link Page} of {@link TransactionDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransactionDTO> findByCriteria(TransactionCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Transaction> specification = createSpecification(criteria);
        return transactionRepository.findAll(specification, page).map(transactionMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransactionCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Transaction> specification = createSpecification(criteria);
        return transactionRepository.count(specification);
    }

    /**
     * Function to convert {@link TransactionCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Transaction> createSpecification(TransactionCriteria criteria) {
        Specification<Transaction> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Transaction_.id),
                buildStringSpecification(criteria.getTransactionReference(), Transaction_.transactionReference),
                buildRangeSpecification(criteria.getAmount(), Transaction_.amount),
                buildSpecification(criteria.getTransactionType(), Transaction_.transactionType),
                buildSpecification(criteria.getStatus(), Transaction_.status),
                buildStringSpecification(criteria.getDeviceId(), Transaction_.deviceId),
                buildStringSpecification(criteria.getIpAddress(), Transaction_.ipAddress),
                buildStringSpecification(criteria.getLocation(), Transaction_.location),
                buildStringSpecification(criteria.getNarration(), Transaction_.narration),
                buildRangeSpecification(criteria.getCreatedAt(), Transaction_.createdAt),
                buildRangeSpecification(criteria.getCompletedAt(), Transaction_.completedAt),
                buildSpecification(criteria.getIsBlocked(), Transaction_.isBlocked),
                buildSpecification(criteria.getFromAccountId(), root ->
                    root.join(Transaction_.fromAccount, JoinType.LEFT).get(BankAccount_.id)
                ),
                buildSpecification(criteria.getToAccountId(), root -> root.join(Transaction_.toAccount, JoinType.LEFT).get(BankAccount_.id))
            );
        }
        return specification;
    }
}
