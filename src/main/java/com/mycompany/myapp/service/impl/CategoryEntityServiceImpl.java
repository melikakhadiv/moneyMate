package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.repository.CategoryEntityRepository;
import com.mycompany.myapp.service.CategoryEntityService;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import com.mycompany.myapp.service.mapper.CategoryEntityMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.CategoryEntity}.
 */
@Service
@Transactional
public class CategoryEntityServiceImpl implements CategoryEntityService {

    private static final Logger LOG = LoggerFactory.getLogger(CategoryEntityServiceImpl.class);

    private final CategoryEntityRepository categoryEntityRepository;

    private final CategoryEntityMapper categoryEntityMapper;

    public CategoryEntityServiceImpl(CategoryEntityRepository categoryEntityRepository, CategoryEntityMapper categoryEntityMapper) {
        this.categoryEntityRepository = categoryEntityRepository;
        this.categoryEntityMapper = categoryEntityMapper;
    }

    @Override
    public CategoryEntityDTO save(CategoryEntityDTO categoryEntityDTO) {
        LOG.debug("Request to save CategoryEntity : {}", categoryEntityDTO);
        CategoryEntity categoryEntity = categoryEntityMapper.toEntity(categoryEntityDTO);
        categoryEntity = categoryEntityRepository.save(categoryEntity);
        return categoryEntityMapper.toDto(categoryEntity);
    }

    @Override
    public CategoryEntityDTO update(CategoryEntityDTO categoryEntityDTO) {
        LOG.debug("Request to update CategoryEntity : {}", categoryEntityDTO);
        CategoryEntity categoryEntity = categoryEntityMapper.toEntity(categoryEntityDTO);
        categoryEntity = categoryEntityRepository.save(categoryEntity);
        return categoryEntityMapper.toDto(categoryEntity);
    }

    @Override
    public Optional<CategoryEntityDTO> partialUpdate(CategoryEntityDTO categoryEntityDTO) {
        LOG.debug("Request to partially update CategoryEntity : {}", categoryEntityDTO);

        return categoryEntityRepository
            .findById(categoryEntityDTO.getId())
            .map(existingCategoryEntity -> {
                categoryEntityMapper.partialUpdate(existingCategoryEntity, categoryEntityDTO);

                return existingCategoryEntity;
            })
            .map(categoryEntityRepository::save)
            .map(categoryEntityMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryEntityDTO> findOne(Long id) {
        LOG.debug("Request to get CategoryEntity : {}", id);
        return categoryEntityRepository.findById(id).map(categoryEntityMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete CategoryEntity : {}", id);
        categoryEntityRepository.deleteById(id);
    }
}
