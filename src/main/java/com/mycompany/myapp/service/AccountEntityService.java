package com.mycompany.myapp.service;

import com.mycompany.myapp.service.dto.AccountEntityDTO;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.AccountEntity}.
 */
public interface AccountEntityService {
    /**
     * Save a accountEntity.
     *
     * @param accountEntityDTO the entity to save.
     * @return the persisted entity.
     */
    AccountEntityDTO save(AccountEntityDTO accountEntityDTO);

    /**
     * Updates a accountEntity.
     *
     * @param accountEntityDTO the entity to update.
     * @return the persisted entity.
     */
    AccountEntityDTO update(AccountEntityDTO accountEntityDTO);

    /**
     * Partially updates a accountEntity.
     *
     * @param accountEntityDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<AccountEntityDTO> partialUpdate(AccountEntityDTO accountEntityDTO);

    /**
     * Get the "id" accountEntity.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<AccountEntityDTO> findOne(Long id);

    /**
     * Delete the "id" accountEntity.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
