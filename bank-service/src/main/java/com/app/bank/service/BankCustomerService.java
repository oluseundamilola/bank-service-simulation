package com.app.bank.service;

import com.app.bank.domain.BankCustomer;
import com.app.bank.repository.BankCustomerRepository;
import com.app.bank.service.dto.BankCustomerDTO;
import com.app.bank.service.mapper.BankCustomerMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.app.bank.domain.BankCustomer}.
 */
@Service
@Transactional
public class BankCustomerService {

    private static final Logger LOG = LoggerFactory.getLogger(BankCustomerService.class);

    private final BankCustomerRepository bankCustomerRepository;

    private final BankCustomerMapper bankCustomerMapper;

    public BankCustomerService(BankCustomerRepository bankCustomerRepository, BankCustomerMapper bankCustomerMapper) {
        this.bankCustomerRepository = bankCustomerRepository;
        this.bankCustomerMapper = bankCustomerMapper;
    }

    /**
     * Save a bankCustomer.
     *
     * @param bankCustomerDTO the entity to save.
     * @return the persisted entity.
     */
    public BankCustomerDTO save(BankCustomerDTO bankCustomerDTO) {
        LOG.debug("Request to save BankCustomer : {}", bankCustomerDTO);
        BankCustomer bankCustomer = bankCustomerMapper.toEntity(bankCustomerDTO);
        bankCustomer = bankCustomerRepository.save(bankCustomer);
        return bankCustomerMapper.toDto(bankCustomer);
    }

    /**
     * Update a bankCustomer.
     *
     * @param bankCustomerDTO the entity to save.
     * @return the persisted entity.
     */
    public BankCustomerDTO update(BankCustomerDTO bankCustomerDTO) {
        LOG.debug("Request to update BankCustomer : {}", bankCustomerDTO);
        BankCustomer bankCustomer = bankCustomerMapper.toEntity(bankCustomerDTO);
        bankCustomer = bankCustomerRepository.save(bankCustomer);
        return bankCustomerMapper.toDto(bankCustomer);
    }

    /**
     * Partially update a bankCustomer.
     *
     * @param bankCustomerDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BankCustomerDTO> partialUpdate(BankCustomerDTO bankCustomerDTO) {
        LOG.debug("Request to partially update BankCustomer : {}", bankCustomerDTO);

        return bankCustomerRepository
            .findById(bankCustomerDTO.getId())
            .map(existingBankCustomer -> {
                bankCustomerMapper.partialUpdate(existingBankCustomer, bankCustomerDTO);

                return existingBankCustomer;
            })
            .map(bankCustomerRepository::save)
            .map(bankCustomerMapper::toDto);
    }

    /**
     * Get one bankCustomer by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BankCustomerDTO> findOne(Long id) {
        LOG.debug("Request to get BankCustomer : {}", id);
        return bankCustomerRepository.findById(id).map(bankCustomerMapper::toDto);
    }

    /**
     * Delete the bankCustomer by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete BankCustomer : {}", id);
        bankCustomerRepository.deleteById(id);
    }
}
