package com.app.bank.web.rest;

import static com.app.bank.domain.BankCustomerAsserts.*;
import static com.app.bank.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.app.bank.IntegrationTest;
import com.app.bank.domain.BankCustomer;
import com.app.bank.repository.BankCustomerRepository;
import com.app.bank.service.dto.BankCustomerDTO;
import com.app.bank.service.mapper.BankCustomerMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link BankCustomerResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class BankCustomerResourceIT {

    private static final String DEFAULT_FIRST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FIRST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LAST_NAME = "AAAAAAAAAA";
    private static final String UPDATED_LAST_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_PHONE_NUMBER = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_OF_BIRTH = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_OF_BIRTH = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_OF_BIRTH = LocalDate.ofEpochDay(-1L);

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/bank-customers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BankCustomerRepository bankCustomerRepository;

    @Autowired
    private BankCustomerMapper bankCustomerMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBankCustomerMockMvc;

    private BankCustomer bankCustomer;

    private BankCustomer insertedBankCustomer;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BankCustomer createEntity() {
        return new BankCustomer()
            .firstName(DEFAULT_FIRST_NAME)
            .lastName(DEFAULT_LAST_NAME)
            .email(DEFAULT_EMAIL)
            .phoneNumber(DEFAULT_PHONE_NUMBER)
            .dateOfBirth(DEFAULT_DATE_OF_BIRTH)
            .createdAt(DEFAULT_CREATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BankCustomer createUpdatedEntity() {
        return new BankCustomer()
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .createdAt(UPDATED_CREATED_AT);
    }

    @BeforeEach
    void initTest() {
        bankCustomer = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedBankCustomer != null) {
            bankCustomerRepository.delete(insertedBankCustomer);
            insertedBankCustomer = null;
        }
    }

    @Test
    @Transactional
    void createBankCustomer() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);
        var returnedBankCustomerDTO = om.readValue(
            restBankCustomerMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BankCustomerDTO.class
        );

        // Validate the BankCustomer in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBankCustomer = bankCustomerMapper.toEntity(returnedBankCustomerDTO);
        assertBankCustomerUpdatableFieldsEquals(returnedBankCustomer, getPersistedBankCustomer(returnedBankCustomer));

        insertedBankCustomer = returnedBankCustomer;
    }

    @Test
    @Transactional
    void createBankCustomerWithExistingId() throws Exception {
        // Create the BankCustomer with an existing ID
        bankCustomer.setId(1L);
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFirstNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        bankCustomer.setFirstName(null);

        // Create the BankCustomer, which fails.
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLastNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        bankCustomer.setLastName(null);

        // Create the BankCustomer, which fails.
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        bankCustomer.setEmail(null);

        // Create the BankCustomer, which fails.
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPhoneNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        bankCustomer.setPhoneNumber(null);

        // Create the BankCustomer, which fails.
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        bankCustomer.setCreatedAt(null);

        // Create the BankCustomer, which fails.
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        restBankCustomerMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllBankCustomers() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bankCustomer.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].dateOfBirth").value(hasItem(DEFAULT_DATE_OF_BIRTH.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @Test
    @Transactional
    void getBankCustomer() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get the bankCustomer
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL_ID, bankCustomer.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(bankCustomer.getId().intValue()))
            .andExpect(jsonPath("$.firstName").value(DEFAULT_FIRST_NAME))
            .andExpect(jsonPath("$.lastName").value(DEFAULT_LAST_NAME))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.phoneNumber").value(DEFAULT_PHONE_NUMBER))
            .andExpect(jsonPath("$.dateOfBirth").value(DEFAULT_DATE_OF_BIRTH.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getBankCustomersByIdFiltering() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        Long id = bankCustomer.getId();

        defaultBankCustomerFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultBankCustomerFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultBankCustomerFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllBankCustomersByFirstNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where firstName equals to
        defaultBankCustomerFiltering("firstName.equals=" + DEFAULT_FIRST_NAME, "firstName.equals=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByFirstNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where firstName in
        defaultBankCustomerFiltering("firstName.in=" + DEFAULT_FIRST_NAME + "," + UPDATED_FIRST_NAME, "firstName.in=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByFirstNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where firstName is not null
        defaultBankCustomerFiltering("firstName.specified=true", "firstName.specified=false");
    }

    @Test
    @Transactional
    void getAllBankCustomersByFirstNameContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where firstName contains
        defaultBankCustomerFiltering("firstName.contains=" + DEFAULT_FIRST_NAME, "firstName.contains=" + UPDATED_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByFirstNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where firstName does not contain
        defaultBankCustomerFiltering("firstName.doesNotContain=" + UPDATED_FIRST_NAME, "firstName.doesNotContain=" + DEFAULT_FIRST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByLastNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where lastName equals to
        defaultBankCustomerFiltering("lastName.equals=" + DEFAULT_LAST_NAME, "lastName.equals=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByLastNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where lastName in
        defaultBankCustomerFiltering("lastName.in=" + DEFAULT_LAST_NAME + "," + UPDATED_LAST_NAME, "lastName.in=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByLastNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where lastName is not null
        defaultBankCustomerFiltering("lastName.specified=true", "lastName.specified=false");
    }

    @Test
    @Transactional
    void getAllBankCustomersByLastNameContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where lastName contains
        defaultBankCustomerFiltering("lastName.contains=" + DEFAULT_LAST_NAME, "lastName.contains=" + UPDATED_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByLastNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where lastName does not contain
        defaultBankCustomerFiltering("lastName.doesNotContain=" + UPDATED_LAST_NAME, "lastName.doesNotContain=" + DEFAULT_LAST_NAME);
    }

    @Test
    @Transactional
    void getAllBankCustomersByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where email equals to
        defaultBankCustomerFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllBankCustomersByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where email in
        defaultBankCustomerFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllBankCustomersByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where email is not null
        defaultBankCustomerFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllBankCustomersByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where email contains
        defaultBankCustomerFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllBankCustomersByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where email does not contain
        defaultBankCustomerFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllBankCustomersByPhoneNumberIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where phoneNumber equals to
        defaultBankCustomerFiltering("phoneNumber.equals=" + DEFAULT_PHONE_NUMBER, "phoneNumber.equals=" + UPDATED_PHONE_NUMBER);
    }

    @Test
    @Transactional
    void getAllBankCustomersByPhoneNumberIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where phoneNumber in
        defaultBankCustomerFiltering(
            "phoneNumber.in=" + DEFAULT_PHONE_NUMBER + "," + UPDATED_PHONE_NUMBER,
            "phoneNumber.in=" + UPDATED_PHONE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByPhoneNumberIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where phoneNumber is not null
        defaultBankCustomerFiltering("phoneNumber.specified=true", "phoneNumber.specified=false");
    }

    @Test
    @Transactional
    void getAllBankCustomersByPhoneNumberContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where phoneNumber contains
        defaultBankCustomerFiltering("phoneNumber.contains=" + DEFAULT_PHONE_NUMBER, "phoneNumber.contains=" + UPDATED_PHONE_NUMBER);
    }

    @Test
    @Transactional
    void getAllBankCustomersByPhoneNumberNotContainsSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where phoneNumber does not contain
        defaultBankCustomerFiltering(
            "phoneNumber.doesNotContain=" + UPDATED_PHONE_NUMBER,
            "phoneNumber.doesNotContain=" + DEFAULT_PHONE_NUMBER
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth equals to
        defaultBankCustomerFiltering("dateOfBirth.equals=" + DEFAULT_DATE_OF_BIRTH, "dateOfBirth.equals=" + UPDATED_DATE_OF_BIRTH);
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth in
        defaultBankCustomerFiltering(
            "dateOfBirth.in=" + DEFAULT_DATE_OF_BIRTH + "," + UPDATED_DATE_OF_BIRTH,
            "dateOfBirth.in=" + UPDATED_DATE_OF_BIRTH
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth is not null
        defaultBankCustomerFiltering("dateOfBirth.specified=true", "dateOfBirth.specified=false");
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth is greater than or equal to
        defaultBankCustomerFiltering(
            "dateOfBirth.greaterThanOrEqual=" + DEFAULT_DATE_OF_BIRTH,
            "dateOfBirth.greaterThanOrEqual=" + UPDATED_DATE_OF_BIRTH
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth is less than or equal to
        defaultBankCustomerFiltering(
            "dateOfBirth.lessThanOrEqual=" + DEFAULT_DATE_OF_BIRTH,
            "dateOfBirth.lessThanOrEqual=" + SMALLER_DATE_OF_BIRTH
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth is less than
        defaultBankCustomerFiltering("dateOfBirth.lessThan=" + UPDATED_DATE_OF_BIRTH, "dateOfBirth.lessThan=" + DEFAULT_DATE_OF_BIRTH);
    }

    @Test
    @Transactional
    void getAllBankCustomersByDateOfBirthIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where dateOfBirth is greater than
        defaultBankCustomerFiltering(
            "dateOfBirth.greaterThan=" + SMALLER_DATE_OF_BIRTH,
            "dateOfBirth.greaterThan=" + DEFAULT_DATE_OF_BIRTH
        );
    }

    @Test
    @Transactional
    void getAllBankCustomersByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where createdAt equals to
        defaultBankCustomerFiltering("createdAt.equals=" + DEFAULT_CREATED_AT, "createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllBankCustomersByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where createdAt in
        defaultBankCustomerFiltering("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT, "createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllBankCustomersByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        // Get all the bankCustomerList where createdAt is not null
        defaultBankCustomerFiltering("createdAt.specified=true", "createdAt.specified=false");
    }

    private void defaultBankCustomerFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultBankCustomerShouldBeFound(shouldBeFound);
        defaultBankCustomerShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultBankCustomerShouldBeFound(String filter) throws Exception {
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(bankCustomer.getId().intValue())))
            .andExpect(jsonPath("$.[*].firstName").value(hasItem(DEFAULT_FIRST_NAME)))
            .andExpect(jsonPath("$.[*].lastName").value(hasItem(DEFAULT_LAST_NAME)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].phoneNumber").value(hasItem(DEFAULT_PHONE_NUMBER)))
            .andExpect(jsonPath("$.[*].dateOfBirth").value(hasItem(DEFAULT_DATE_OF_BIRTH.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));

        // Check, that the count call also returns 1
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultBankCustomerShouldNotBeFound(String filter) throws Exception {
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restBankCustomerMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingBankCustomer() throws Exception {
        // Get the bankCustomer
        restBankCustomerMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBankCustomer() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bankCustomer
        BankCustomer updatedBankCustomer = bankCustomerRepository.findById(bankCustomer.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBankCustomer are not directly saved in db
        em.detach(updatedBankCustomer);
        updatedBankCustomer
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .createdAt(UPDATED_CREATED_AT);
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(updatedBankCustomer);

        restBankCustomerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bankCustomerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bankCustomerDTO))
            )
            .andExpect(status().isOk());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBankCustomerToMatchAllProperties(updatedBankCustomer);
    }

    @Test
    @Transactional
    void putNonExistingBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, bankCustomerDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bankCustomerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(bankCustomerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateBankCustomerWithPatch() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bankCustomer using partial update
        BankCustomer partialUpdatedBankCustomer = new BankCustomer();
        partialUpdatedBankCustomer.setId(bankCustomer.getId());

        partialUpdatedBankCustomer.lastName(UPDATED_LAST_NAME).phoneNumber(UPDATED_PHONE_NUMBER).createdAt(UPDATED_CREATED_AT);

        restBankCustomerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBankCustomer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBankCustomer))
            )
            .andExpect(status().isOk());

        // Validate the BankCustomer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBankCustomerUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedBankCustomer, bankCustomer),
            getPersistedBankCustomer(bankCustomer)
        );
    }

    @Test
    @Transactional
    void fullUpdateBankCustomerWithPatch() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the bankCustomer using partial update
        BankCustomer partialUpdatedBankCustomer = new BankCustomer();
        partialUpdatedBankCustomer.setId(bankCustomer.getId());

        partialUpdatedBankCustomer
            .firstName(UPDATED_FIRST_NAME)
            .lastName(UPDATED_LAST_NAME)
            .email(UPDATED_EMAIL)
            .phoneNumber(UPDATED_PHONE_NUMBER)
            .dateOfBirth(UPDATED_DATE_OF_BIRTH)
            .createdAt(UPDATED_CREATED_AT);

        restBankCustomerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBankCustomer.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBankCustomer))
            )
            .andExpect(status().isOk());

        // Validate the BankCustomer in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBankCustomerUpdatableFieldsEquals(partialUpdatedBankCustomer, getPersistedBankCustomer(partialUpdatedBankCustomer));
    }

    @Test
    @Transactional
    void patchNonExistingBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, bankCustomerDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bankCustomerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(bankCustomerDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBankCustomer() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        bankCustomer.setId(longCount.incrementAndGet());

        // Create the BankCustomer
        BankCustomerDTO bankCustomerDTO = bankCustomerMapper.toDto(bankCustomer);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBankCustomerMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(bankCustomerDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BankCustomer in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteBankCustomer() throws Exception {
        // Initialize the database
        insertedBankCustomer = bankCustomerRepository.saveAndFlush(bankCustomer);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the bankCustomer
        restBankCustomerMockMvc
            .perform(delete(ENTITY_API_URL_ID, bankCustomer.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return bankCustomerRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected BankCustomer getPersistedBankCustomer(BankCustomer bankCustomer) {
        return bankCustomerRepository.findById(bankCustomer.getId()).orElseThrow();
    }

    protected void assertPersistedBankCustomerToMatchAllProperties(BankCustomer expectedBankCustomer) {
        assertBankCustomerAllPropertiesEquals(expectedBankCustomer, getPersistedBankCustomer(expectedBankCustomer));
    }

    protected void assertPersistedBankCustomerToMatchUpdatableProperties(BankCustomer expectedBankCustomer) {
        assertBankCustomerAllUpdatablePropertiesEquals(expectedBankCustomer, getPersistedBankCustomer(expectedBankCustomer));
    }
}
