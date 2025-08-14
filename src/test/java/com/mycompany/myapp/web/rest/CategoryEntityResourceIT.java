package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.CategoryEntityAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.domain.enumeration.TransactionType;
import com.mycompany.myapp.repository.CategoryEntityRepository;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import com.mycompany.myapp.service.mapper.CategoryEntityMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link CategoryEntityResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class CategoryEntityResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final TransactionType DEFAULT_TRANSACTION_TYPE = TransactionType.INCOME;
    private static final TransactionType UPDATED_TRANSACTION_TYPE = TransactionType.EXPENSE;

    private static final String ENTITY_API_URL = "/api/category-entities";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CategoryEntityRepository categoryEntityRepository;

    @Autowired
    private CategoryEntityMapper categoryEntityMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCategoryEntityMockMvc;

    private CategoryEntity categoryEntity;

    private CategoryEntity insertedCategoryEntity;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CategoryEntity createEntity() {
        return new CategoryEntity().name(DEFAULT_NAME).transactionType(DEFAULT_TRANSACTION_TYPE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CategoryEntity createUpdatedEntity() {
        return new CategoryEntity().name(UPDATED_NAME).transactionType(UPDATED_TRANSACTION_TYPE);
    }

    @BeforeEach
    void initTest() {
        categoryEntity = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCategoryEntity != null) {
            categoryEntityRepository.delete(insertedCategoryEntity);
            insertedCategoryEntity = null;
        }
    }

    @Test
    @Transactional
    void createCategoryEntity() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);
        var returnedCategoryEntityDTO = om.readValue(
            restCategoryEntityMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(categoryEntityDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CategoryEntityDTO.class
        );

        // Validate the CategoryEntity in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCategoryEntity = categoryEntityMapper.toEntity(returnedCategoryEntityDTO);
        assertCategoryEntityUpdatableFieldsEquals(returnedCategoryEntity, getPersistedCategoryEntity(returnedCategoryEntity));

        insertedCategoryEntity = returnedCategoryEntity;
    }

    @Test
    @Transactional
    void createCategoryEntityWithExistingId() throws Exception {
        // Create the CategoryEntity with an existing ID
        categoryEntity.setId(1L);
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCategoryEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(categoryEntityDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        categoryEntity.setName(null);

        // Create the CategoryEntity, which fails.
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        restCategoryEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(categoryEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTransactionTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        categoryEntity.setTransactionType(null);

        // Create the CategoryEntity, which fails.
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        restCategoryEntityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(categoryEntityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCategoryEntities() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(categoryEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].transactionType").value(hasItem(DEFAULT_TRANSACTION_TYPE.toString())));
    }

    @Test
    @Transactional
    void getCategoryEntity() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get the categoryEntity
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL_ID, categoryEntity.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(categoryEntity.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.transactionType").value(DEFAULT_TRANSACTION_TYPE.toString()));
    }

    @Test
    @Transactional
    void getCategoryEntitiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        Long id = categoryEntity.getId();

        defaultCategoryEntityFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCategoryEntityFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCategoryEntityFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where name equals to
        defaultCategoryEntityFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where name in
        defaultCategoryEntityFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where name is not null
        defaultCategoryEntityFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where name contains
        defaultCategoryEntityFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where name does not contain
        defaultCategoryEntityFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByTransactionTypeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where transactionType equals to
        defaultCategoryEntityFiltering(
            "transactionType.equals=" + DEFAULT_TRANSACTION_TYPE,
            "transactionType.equals=" + UPDATED_TRANSACTION_TYPE
        );
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByTransactionTypeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where transactionType in
        defaultCategoryEntityFiltering(
            "transactionType.in=" + DEFAULT_TRANSACTION_TYPE + "," + UPDATED_TRANSACTION_TYPE,
            "transactionType.in=" + UPDATED_TRANSACTION_TYPE
        );
    }

    @Test
    @Transactional
    void getAllCategoryEntitiesByTransactionTypeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        // Get all the categoryEntityList where transactionType is not null
        defaultCategoryEntityFiltering("transactionType.specified=true", "transactionType.specified=false");
    }

    private void defaultCategoryEntityFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCategoryEntityShouldBeFound(shouldBeFound);
        defaultCategoryEntityShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCategoryEntityShouldBeFound(String filter) throws Exception {
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(categoryEntity.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].transactionType").value(hasItem(DEFAULT_TRANSACTION_TYPE.toString())));

        // Check, that the count call also returns 1
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCategoryEntityShouldNotBeFound(String filter) throws Exception {
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCategoryEntityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCategoryEntity() throws Exception {
        // Get the categoryEntity
        restCategoryEntityMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCategoryEntity() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the categoryEntity
        CategoryEntity updatedCategoryEntity = categoryEntityRepository.findById(categoryEntity.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCategoryEntity are not directly saved in db
        em.detach(updatedCategoryEntity);
        updatedCategoryEntity.name(UPDATED_NAME).transactionType(UPDATED_TRANSACTION_TYPE);
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(updatedCategoryEntity);

        restCategoryEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, categoryEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(categoryEntityDTO))
            )
            .andExpect(status().isOk());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCategoryEntityToMatchAllProperties(updatedCategoryEntity);
    }

    @Test
    @Transactional
    void putNonExistingCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, categoryEntityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(categoryEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(categoryEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(categoryEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCategoryEntityWithPatch() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the categoryEntity using partial update
        CategoryEntity partialUpdatedCategoryEntity = new CategoryEntity();
        partialUpdatedCategoryEntity.setId(categoryEntity.getId());

        restCategoryEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCategoryEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCategoryEntity))
            )
            .andExpect(status().isOk());

        // Validate the CategoryEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCategoryEntityUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCategoryEntity, categoryEntity),
            getPersistedCategoryEntity(categoryEntity)
        );
    }

    @Test
    @Transactional
    void fullUpdateCategoryEntityWithPatch() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the categoryEntity using partial update
        CategoryEntity partialUpdatedCategoryEntity = new CategoryEntity();
        partialUpdatedCategoryEntity.setId(categoryEntity.getId());

        partialUpdatedCategoryEntity.name(UPDATED_NAME).transactionType(UPDATED_TRANSACTION_TYPE);

        restCategoryEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCategoryEntity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCategoryEntity))
            )
            .andExpect(status().isOk());

        // Validate the CategoryEntity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCategoryEntityUpdatableFieldsEquals(partialUpdatedCategoryEntity, getPersistedCategoryEntity(partialUpdatedCategoryEntity));
    }

    @Test
    @Transactional
    void patchNonExistingCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, categoryEntityDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(categoryEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(categoryEntityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCategoryEntity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        categoryEntity.setId(longCount.incrementAndGet());

        // Create the CategoryEntity
        CategoryEntityDTO categoryEntityDTO = categoryEntityMapper.toDto(categoryEntity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCategoryEntityMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(categoryEntityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CategoryEntity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCategoryEntity() throws Exception {
        // Initialize the database
        insertedCategoryEntity = categoryEntityRepository.saveAndFlush(categoryEntity);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the categoryEntity
        restCategoryEntityMockMvc
            .perform(delete(ENTITY_API_URL_ID, categoryEntity.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return categoryEntityRepository.count();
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

    protected CategoryEntity getPersistedCategoryEntity(CategoryEntity categoryEntity) {
        return categoryEntityRepository.findById(categoryEntity.getId()).orElseThrow();
    }

    protected void assertPersistedCategoryEntityToMatchAllProperties(CategoryEntity expectedCategoryEntity) {
        assertCategoryEntityAllPropertiesEquals(expectedCategoryEntity, getPersistedCategoryEntity(expectedCategoryEntity));
    }

    protected void assertPersistedCategoryEntityToMatchUpdatableProperties(CategoryEntity expectedCategoryEntity) {
        assertCategoryEntityAllUpdatablePropertiesEquals(expectedCategoryEntity, getPersistedCategoryEntity(expectedCategoryEntity));
    }
}
