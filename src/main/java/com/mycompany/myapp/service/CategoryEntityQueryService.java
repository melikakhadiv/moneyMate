package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.CategoryEntity;
import com.mycompany.myapp.repository.CategoryEntityRepository;
import com.mycompany.myapp.service.criteria.CategoryEntityCriteria;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
import com.mycompany.myapp.service.mapper.CategoryEntityMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link CategoryEntity} entities in the database.
 * The main input is a {@link CategoryEntityCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link CategoryEntityDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class CategoryEntityQueryService extends QueryService<CategoryEntity> {

    private static final Logger LOG = LoggerFactory.getLogger(CategoryEntityQueryService.class);

    private final CategoryEntityRepository categoryEntityRepository;

    private final CategoryEntityMapper categoryEntityMapper;

    public CategoryEntityQueryService(CategoryEntityRepository categoryEntityRepository, CategoryEntityMapper categoryEntityMapper) {
        this.categoryEntityRepository = categoryEntityRepository;
        this.categoryEntityMapper = categoryEntityMapper;
    }

    /**
     * Return a {@link Page} of {@link CategoryEntityDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<CategoryEntityDTO> findByCriteria(CategoryEntityCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<CategoryEntity> specification = createSpecification(criteria);
        return categoryEntityRepository.findAll(specification, page).map(categoryEntityMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(CategoryEntityCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<CategoryEntity> specification = createSpecification(criteria);
        return categoryEntityRepository.count(specification);
    }

    /**
     * Function to convert {@link CategoryEntityCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<CategoryEntity> createSpecification(CategoryEntityCriteria criteria) {
        Specification<CategoryEntity> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), CategoryEntity_.id),
                buildStringSpecification(criteria.getName(), CategoryEntity_.name),
                buildSpecification(criteria.getTransactionType(), CategoryEntity_.transactionType)
            );
        }
        return specification;
    }
}
