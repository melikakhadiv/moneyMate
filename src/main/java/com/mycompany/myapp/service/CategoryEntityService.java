package com.mycompany.myapp.service;

import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.CategoryEntity}.
 */
public interface CategoryEntityService {
    /**
     * Save a categoryEntity.
     *
     * @param categoryEntityDTO the entity to save.
     * @return the persisted entity.
     */
    CategoryEntityDTO save(CategoryEntityDTO categoryEntityDTO);

    /**
     * Updates a categoryEntity.
     *
     * @param categoryEntityDTO the entity to update.
     * @return the persisted entity.
     */
    CategoryEntityDTO update(CategoryEntityDTO categoryEntityDTO);

    /**
     * Partially updates a categoryEntity.
     *
     * @param categoryEntityDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<CategoryEntityDTO> partialUpdate(CategoryEntityDTO categoryEntityDTO);

    /**
     * Get the "id" categoryEntity.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<CategoryEntityDTO> findOne(Long id);

    /**
     * Delete the "id" categoryEntity.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
