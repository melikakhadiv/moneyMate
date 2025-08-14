package com.mycompany.myapp.service;

import com.mycompany.myapp.service.dto.TransactionEntityDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.TransactionEntity}.
 */
public interface TransactionEntityService {
    /**
     * Save a transactionEntity.
     *
     * @param transactionEntityDTO the entity to save.
     * @return the persisted entity.
     */
    TransactionEntityDTO save(TransactionEntityDTO transactionEntityDTO);

    /**
     * Updates a transactionEntity.
     *
     * @param transactionEntityDTO the entity to update.
     * @return the persisted entity.
     */
    TransactionEntityDTO update(TransactionEntityDTO transactionEntityDTO);

    /**
     * Partially updates a transactionEntity.
     *
     * @param transactionEntityDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TransactionEntityDTO> partialUpdate(TransactionEntityDTO transactionEntityDTO);

    /**
     * Get all the transactionEntities with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TransactionEntityDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" transactionEntity.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TransactionEntityDTO> findOne(Long id);

    /**
     * Delete the "id" transactionEntity.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
