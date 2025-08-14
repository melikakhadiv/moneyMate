package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AccountEntityAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.domain.enumeration.AccountType;
import com.mycompany.myapp.repository.AccountEntityRepository;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import com.mycompany.myapp.service.mapper.AccountEntityMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link AccountEntityResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class AccountEntityResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final AccountType DEFAULT_TYPE = AccountType.BANK;
    private static final AccountType UPDATED_TYPE = AccountType.CASH;

    private static final BigDecimal DEFAULT_BALANCE = new BigDecimal(1);
    private static final BigDecimal UPDATED_BALANCE = new BigDecimal(2);
    private static final BigDecimal SMALLER_BALANCE = new BigDecimal(1 - 1);

    private static final String ENTITY_API_URL = "/api/account-entities";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AccountEntityRepository accountEntityRepository;

    @Autowired
    private AccountEntityMapper accountEntityMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAccountEntityMockMvc;

    private AccountEntity accountEntity;

    private AccountEntity insertedAccountEntity;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AccountEntity createEntity() {
        return new AccountEntity().name(DEFAULT_NAME).type(DEFAULT_TYPE).balance(DEFAULT_BALANCE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AccountEntity createUpdatedEntity() {
        return new AccountEntity().name(UPDATED_NAME).type(UPDATED_TYPE).balance(UPDATED_BALANCE);
    }

    @BeforeEach
    void initTest() {
        accountEntity = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAccountEntity != null) {
            accountEntityRepository.delete(insertedAccountEntity);
            insertedAccountEntity = null;
        }
    }

    @Test
    @Transactional
    void createAccountEntity() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);
        var returnedAccountEntityDTO = om.readValue(
            restAccountEntityMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AccountEntityDTO.class
        );

        // Validate the AccountEntity in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAccountEntity = accountEntityMapper.toEntity(returnedAccountEntityDTO);
        assertAccountEntityUpdatableFieldsEquals(returnedAccountEntity, getPersistedAccountEntity(returnedAccountEntity));

        insertedAccountEntity = returnedAccountEntity;
    }

    @Test
    @Transactional
    void createAccountEntityWithExistingId() throws Exception {
        // Create the AccountEntity with an existing ID
        accountEntity.setId(1L);
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAccountEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accountEntity.setName(null);

        // Create the AccountEntity, which fails.
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        restAccountEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accountEntity.setType(null);

        // Create the AccountEntity, which fails.
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        restAccountEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkBalanceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        accountEntity.setBalance(null);

        // Create the AccountEntity, which fails.
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        restAccountEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAccountEntities() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(accountEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].balance").value(hasItem(sameNumber(DEFAULT_BALANCE))));
    }

    @Test
    @Transactional
    void getAccountEntity() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get the accountEntity
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL_ID, accountEntity.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(accountEntity.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.type").value(DEFAULT_TYPE.toString()))
            .andExpect(jsonPath("$.balance").value(sameNumber(DEFAULT_BALANCE)));
    }

    @Test
    @Transactional
    void getAccountEntitiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        Long id = accountEntity.getId();

        defaultAccountEntityFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAccountEntityFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAccountEntityFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where name equals to
        defaultAccountEntityFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where name in
        defaultAccountEntityFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where name is not null
        defaultAccountEntityFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where name contains
        defaultAccountEntityFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where name does not contain
        defaultAccountEntityFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where type equals to
        defaultAccountEntityFiltering("type.equals=" + DEFAULT_TYPE, "type.equals=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where type in
        defaultAccountEntityFiltering("type.in=" + DEFAULT_TYPE + "," + UPDATED_TYPE, "type.in=" + UPDATED_TYPE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where type is not null
        defaultAccountEntityFiltering("type.specified=true", "type.specified=false");
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance equals to
        defaultAccountEntityFiltering("balance.equals=" + DEFAULT_BALANCE, "balance.equals=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance in
        defaultAccountEntityFiltering("balance.in=" + DEFAULT_BALANCE + "," + UPDATED_BALANCE, "balance.in=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance is not null
        defaultAccountEntityFiltering("balance.specified=true", "balance.specified=false");
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance is greater than or equal to
        defaultAccountEntityFiltering("balance.greaterThanOrEqual=" + DEFAULT_BALANCE, "balance.greaterThanOrEqual=" + UPDATED_BALANCE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance is less than or equal to
        defaultAccountEntityFiltering("balance.lessThanOrEqual=" + DEFAULT_BALANCE, "balance.lessThanOrEqual=" + SMALLER_BALANCE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance is less than
        defaultAccountEntityFiltering("balance.lessThan=" + UPDATED_BALANCE, "balance.lessThan=" + DEFAULT_BALANCE);
    }

    @Test
    @Transactional
    void getAllAccountEntitiesByBalanceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        // Get all the accountEntityList where balance is greater than
        defaultAccountEntityFiltering("balance.greaterThan=" + SMALLER_BALANCE, "balance.greaterThan=" + DEFAULT_BALANCE);
    }

    private void defaultAccountEntityFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAccountEntityShouldBeFound(shouldBeFound);
        defaultAccountEntityShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAccountEntityShouldBeFound(String filter) throws Exception {
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(accountEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].type").value(hasItem(DEFAULT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].balance").value(hasItem(sameNumber(DEFAULT_BALANCE))));

        // Check, that the count call also returns 1
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAccountEntityShouldNotBeFound(String filter) throws Exception {
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAccountEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAccountEntity() throws Exception {
        // Get the accountEntity
        restAccountEntityMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAccountEntity() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accountEntity
        AccountEntity updatedAccountEntity = accountEntityRepository.findById(accountEntity.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAccountEntity are not directly saved in db
        em.detach(updatedAccountEntity);
        updatedAccountEntity.name(UPDATED_NAME).type(UPDATED_TYPE).balance(UPDATED_BALANCE);
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(updatedAccountEntity);

        restAccountEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accountEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accountEntityDTO))
            )
            .andExpect(status().isOk());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAccountEntityToMatchAllProperties(updatedAccountEntity);
    }

    @Test
    @Transactional
    void putNonExistingAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, accountEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accountEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(accountEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAccountEntityWithPatch() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accountEntity using partial update
        AccountEntity partialUpdatedAccountEntity = new AccountEntity();
        partialUpdatedAccountEntity.setId(accountEntity.getId());

        partialUpdatedAccountEntity.name(UPDATED_NAME).balance(UPDATED_BALANCE);

        restAccountEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccountEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccountEntity))
            )
            .andExpect(status().isOk());

        // Validate the AccountEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccountEntityUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAccountEntity, accountEntity),
            getPersistedAccountEntity(accountEntity)
        );
    }

    @Test
    @Transactional
    void fullUpdateAccountEntityWithPatch() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the accountEntity using partial update
        AccountEntity partialUpdatedAccountEntity = new AccountEntity();
        partialUpdatedAccountEntity.setId(accountEntity.getId());

        partialUpdatedAccountEntity.name(UPDATED_NAME).type(UPDATED_TYPE).balance(UPDATED_BALANCE);

        restAccountEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAccountEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAccountEntity))
            )
            .andExpect(status().isOk());

        // Validate the AccountEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAccountEntityUpdatableFieldsEquals(partialUpdatedAccountEntity, getPersistedAccountEntity(partialUpdatedAccountEntity));
    }

    @Test
    @Transactional
    void patchNonExistingAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, accountEntityDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accountEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(accountEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAccountEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        accountEntity.setId(longCount.incrementAndGet());

        // Create the AccountEntity
        AccountEntityDTO accountEntityDTO = accountEntityMapper.toDto(accountEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAccountEntityMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(accountEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AccountEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAccountEntity() throws Exception {
        // Initialize the database
        insertedAccountEntity = accountEntityRepository.saveAndFlush(accountEntity);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the accountEntity
        restAccountEntityMockMvc
            .perform(delete(ENTITY_API_URL_ID, accountEntity.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return accountEntityRepository.count();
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

    protected AccountEntity getPersistedAccountEntity(AccountEntity accountEntity) {
        return accountEntityRepository.findById(accountEntity.getId()).orElseThrow();
    }

    protected void assertPersistedAccountEntityToMatchAllProperties(AccountEntity expectedAccountEntity) {
        assertAccountEntityAllPropertiesEquals(expectedAccountEntity, getPersistedAccountEntity(expectedAccountEntity));
    }

    protected void assertPersistedAccountEntityToMatchUpdatableProperties(AccountEntity expectedAccountEntity) {
        assertAccountEntityAllUpdatablePropertiesEquals(expectedAccountEntity, getPersistedAccountEntity(expectedAccountEntity));
    }
}
