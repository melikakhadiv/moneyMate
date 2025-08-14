package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.TransactionEntityAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.domain.TransactionEntity;
import com.mycompany.myapp.domain.enumeration.TransactionType;
import com.mycompany.myapp.repository.TransactionEntityRepository;
import com.mycompany.myapp.service.TransactionEntityService;
import com.mycompany.myapp.service.dto.TransactionEntityDTO;
import com.mycompany.myapp.service.mapper.TransactionEntityMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TransactionEntityResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TransactionEntityResourceIT {

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);
    private static final BigDecimal SMALLER_AMOUNT = new BigDecimal(1 - 1);

    private static final Instant DEFAULT_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TransactionType DEFAULT_TYPE = TransactionType.INCOME;
    private static final TransactionType UPDATED_TYPE = TransactionType.EXPENSE;

    private static final String ENTITY_API_URL = "/api/transaction-entities";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TransactionEntityRepository transactionEntityRepository;

    @Mock
    private TransactionEntityRepository transactionEntityRepositoryMock;

    @Autowired
    private TransactionEntityMapper transactionEntityMapper;

    @Mock
    private TransactionEntityService transactionEntityServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTransactionEntityMockMvc;

    private TransactionEntity transactionEntity;

    private TransactionEntity insertedTransactionEntity;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransactionEntity createEntity() {
        return new TransactionEntity().amount(DEFAULT_AMOUNT).date(DEFAULT_DATE).description(DEFAULT_DESCRIPTION).type(DEFAULT_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransactionEntity createUpdatedEntity() {
        return new TransactionEntity().amount(UPDATED_AMOUNT).date(UPDATED_DATE).description(UPDATED_DESCRIPTION).type(UPDATED_TYPE);
    }

    @BeforeEach
    void initTest() {
        transactionEntity = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTransactionEntity != null) {
            transactionEntityRepository.delete(insertedTransactionEntity);
            insertedTransactionEntity = null;
        }
    }

    @Test
    @Transactional
    void createTransactionEntity() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);
        var returnedTransactionEntityDTO = om.readValue(
            restTransactionEntityMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TransactionEntityDTO.class
        );

        // Validate the TransactionEntity in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTransactionEntity = transactionEntityMapper.toEntity(returnedTransactionEntityDTO);
        assertTransactionEntityUpdatableFieldsEquals(returnedTransactionEntity, getPersistedTransactionEntity(returnedTransactionEntity));

        insertedTransactionEntity = returnedTransactionEntity;
    }

    @Test
    @Transactional
    void createTransactionEntityWithExistingId() throws Exception {
        // Create the TransactionEntity with an existing ID
        transactionEntity.setId(1L);
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTransactionEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionEntity.setAmount(null);

        // Create the TransactionEntity, which fails.
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        restTransactionEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionEntity.setDate(null);

        // Create the TransactionEntity, which fails.
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        restTransactionEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionEntity.setType(null);

        // Create the TransactionEntity, which fails.
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        restTransactionEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTransactionEntities() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transactionEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransactionEntitiesWithEagerRelationshipsIsEnabled() throws Exception {
        when(transactionEntityServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransactionEntityMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(transactionEntityServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransactionEntitiesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(transactionEntityServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransactionEntityMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(transactionEntityRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTransactionEntity() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get the transactionEntity
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL_ID, transactionEntity.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(transactionEntity.getId().intValue()))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()));
    }

    @Test
    @Transactional
    void getTransactionEntitiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        Long id = transactionEntity.getId();

        defaultTransactionEntityFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTransactionEntityFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTransactionEntityFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount equals to
        defaultTransactionEntityFiltering("amount.equals=" + DEFAULT_AMOUNT, "amount.equals=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount in
        defaultTransactionEntityFiltering("amount.in=" + DEFAULT_AMOUNT + "," + UPDATED_AMOUNT, "amount.in=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount is not null
        defaultTransactionEntityFiltering("amount.specified=true", "amount.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount is greater than or equal to
        defaultTransactionEntityFiltering("amount.greaterThanOrEqual=" + DEFAULT_AMOUNT, "amount.greaterThanOrEqual=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount is less than or equal to
        defaultTransactionEntityFiltering("amount.lessThanOrEqual=" + DEFAULT_AMOUNT, "amount.lessThanOrEqual=" + SMALLER_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount is less than
        defaultTransactionEntityFiltering("amount.lessThan=" + UPDATED_AMOUNT, "amount.lessThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where amount is greater than
        defaultTransactionEntityFiltering("amount.greaterThan=" + SMALLER_AMOUNT, "amount.greaterThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where date equals to
        defaultTransactionEntityFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where date in
        defaultTransactionEntityFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where date is not null
        defaultTransactionEntityFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where description equals to
        defaultTransactionEntityFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where description in
        defaultTransactionEntityFiltering(
            "description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION,
            "description.in=" + UPDATED_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where description is not null
        defaultTransactionEntityFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where description contains
        defaultTransactionEntityFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where description does not contain
        defaultTransactionEntityFiltering(
            "description.doesNotContain=" + UPDATED_DESCRIPTION,
            "description.doesNotContain=" + DEFAULT_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where type equals to
        defaultTransactionEntityFiltering("type.equals=" + DEFAULT_TYPE, "type.equals=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where type in
        defaultTransactionEntityFiltering("type.in=" + DEFAULT_TYPE + "," + UPDATED_TYPE, "type.in=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        // Get all the transactionEntityList where type is not null
        defaultTransactionEntityFiltering("type.specified=true", "type.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByAccountIsEqualToSomething() throws Exception {
        AccountEntity account;
        if (TestUtil.findAll(em, AccountEntity.class).isEmpty()) {
            transactionEntityRepository.saveAndFlush(transactionEntity);
            account = AccountEntityResourceIT.createEntity();
        } else {
            account = TestUtil.findAll(em, AccountEntity.class).get(0);
        }
        em.persist(account);
        em.flush();
        transactionEntity.setAccount(account);
        transactionEntityRepository.saveAndFlush(transactionEntity);
        Long accountId = account.getId();
        // Get all the transactionEntityList where account equals to accountId
        defaultTransactionEntityShouldBeFound("accountId.equals=" + accountId);

        // Get all the transactionEntityList where account equals to (accountId + 1)
        defaultTransactionEntityShouldNotBeFound("accountId.equals=" + (accountId + 1));
    }

    @Test
    @Transactional
    void getAllTransactionEntitiesByCategoryIsEqualToSomething() throws Exception {
        CategoryEntity category;
        if (TestUtil.findAll(em, CategoryEntity.class).isEmpty()) {
            transactionEntityRepository.saveAndFlush(transactionEntity);
            category = CategoryEntityResourceIT.createEntity();
        } else {
            category = TestUtil.findAll(em, CategoryEntity.class).get(0);
        }
        em.persist(category);
        em.flush();
        transactionEntity.setCategory(category);
        transactionEntityRepository.saveAndFlush(transactionEntity);
        Long categoryId = category.getId();
        // Get all the transactionEntityList where category equals to categoryId
        defaultTransactionEntityShouldBeFound("categoryId.equals=" + categoryId);

        // Get all the transactionEntityList where category equals to (categoryId + 1)
        defaultTransactionEntityShouldNotBeFound("categoryId.equals=" + (categoryId + 1));
    }

    private void defaultTransactionEntityFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTransactionEntityShouldBeFound(shouldBeFound);
        defaultTransactionEntityShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTransactionEntityShouldBeFound(String filter) throws Exception {
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transactionEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())));

        // Check, that the count call also returns 1
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTransactionEntityShouldNotBeFound(String filter) throws Exception {
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTransactionEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTransactionEntity() throws Exception {
        // Get the transactionEntity
        restTransactionEntityMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTransactionEntity() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionEntity
        TransactionEntity updatedTransactionEntity = transactionEntityRepository.findById(transactionEntity.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTransactionEntity are not directly saved in db
        em.detach(updatedTransactionEntity);
        updatedTransactionEntity.amount(UPDATED_AMOUNT).date(UPDATED_DATE).description(UPDATED_DESCRIPTION).type(UPDATED_TYPE);
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(updatedTransactionEntity);

        restTransactionEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transactionEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionEntityDTO))
            )
            .andExpect(status().isOk());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTransactionEntityToMatchAllProperties(updatedTransactionEntity);
    }

    @Test
    @Transactional
    void putNonExistingTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transactionEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTransactionEntityWithPatch() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionEntity using partial update
        TransactionEntity partialUpdatedTransactionEntity = new TransactionEntity();
        partialUpdatedTransactionEntity.setId(transactionEntity.getId());

        partialUpdatedTransactionEntity.description(UPDATED_DESCRIPTION);

        restTransactionEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransactionEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransactionEntity))
            )
            .andExpect(status().isOk());

        // Validate the TransactionEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransactionEntityUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTransactionEntity, transactionEntity),
            getPersistedTransactionEntity(transactionEntity)
        );
    }

    @Test
    @Transactional
    void fullUpdateTransactionEntityWithPatch() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionEntity using partial update
        TransactionEntity partialUpdatedTransactionEntity = new TransactionEntity();
        partialUpdatedTransactionEntity.setId(transactionEntity.getId());

        partialUpdatedTransactionEntity.amount(UPDATED_AMOUNT).date(UPDATED_DATE).description(UPDATED_DESCRIPTION).type(UPDATED_TYPE);

        restTransactionEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransactionEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransactionEntity))
            )
            .andExpect(status().isOk());

        // Validate the TransactionEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransactionEntityUpdatableFieldsEquals(
            partialUpdatedTransactionEntity,
            getPersistedTransactionEntity(partialUpdatedTransactionEntity)
        );
    }

    @Test
    @Transactional
    void patchNonExistingTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, transactionEntityDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transactionEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transactionEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTransactionEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionEntity.setId(longCount.incrementAndGet());

        // Create the TransactionEntity
        TransactionEntityDTO transactionEntityDTO = transactionEntityMapper.toDto(transactionEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionEntityMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(transactionEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransactionEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTransactionEntity() throws Exception {
        // Initialize the database
        insertedTransactionEntity = transactionEntityRepository.saveAndFlush(transactionEntity);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the transactionEntity
        restTransactionEntityMockMvc
            .perform(delete(ENTITY_API_URL_ID, transactionEntity.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return transactionEntityRepository.count();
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

    protected TransactionEntity getPersistedTransactionEntity(TransactionEntity transactionEntity) {
        return transactionEntityRepository.findById(transactionEntity.getId()).orElseThrow();
    }

    protected void assertPersistedTransactionEntityToMatchAllProperties(TransactionEntity expectedTransactionEntity) {
        assertTransactionEntityAllPropertiesEquals(expectedTransactionEntity, getPersistedTransactionEntity(expectedTransactionEntity));
    }

    protected void assertPersistedTransactionEntityToMatchUpdatableProperties(TransactionEntity expectedTransactionEntity) {
        assertTransactionEntityAllUpdatablePropertiesEquals(
            expectedTransactionEntity,
            getPersistedTransactionEntity(expectedTransactionEntity)
        );
    }
}
