package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.TransactionEntity;
import com.mycompany.myapp.repository.TransactionEntityRepository;
import com.mycompany.myapp.service.criteria.TransactionEntityCriteria;
import com.mycompany.myapp.service.dto.TransactionEntityDTO;
import com.mycompany.myapp.service.mapper.TransactionEntityMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TransactionEntity} entities in the database.
 * The main input is a {@link TransactionEntityCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransactionEntityDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransactionEntityQueryService extends QueryService<TransactionEntity> {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionEntityQueryService.class);

    private final TransactionEntityRepository transactionEntityRepository;

    private final TransactionEntityMapper transactionEntityMapper;

    public TransactionEntityQueryService(
        TransactionEntityRepository transactionEntityRepository,
        TransactionEntityMapper transactionEntityMapper
    ) {
        this.transactionEntityRepository = transactionEntityRepository;
        this.transactionEntityMapper = transactionEntityMapper;
    }

    /**
     * Return a {@link Page} of {@link TransactionEntityDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransactionEntityDTO> findByCriteria(TransactionEntityCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TransactionEntity> specification = createSpecification(criteria);
        return transactionEntityRepository.findAll(specification, page).map(transactionEntityMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransactionEntityCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<TransactionEntity> specification = createSpecification(criteria);
        return transactionEntityRepository.count(specification);
    }

    /**
     * Function to convert {@link TransactionEntityCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<TransactionEntity> createSpecification(TransactionEntityCriteria criteria) {
        Specification<TransactionEntity> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), TransactionEntity_.id),
                buildRangeSpecification(criteria.getAmount(), TransactionEntity_.amount),
                buildRangeSpecification(criteria.getDate(), TransactionEntity_.date),
                buildStringSpecification(criteria.getDescription(), TransactionEntity_.description),
                buildSpecification(criteria.getType(), TransactionEntity_.type),
                buildSpecification(criteria.getAccountId(), root ->
                    root.join(TransactionEntity_.account, JoinType.LEFT).get(AccountEntity_.id)
                ),
                buildSpecification(criteria.getCategoryId(), root ->
                    root.join(TransactionEntity_.category, JoinType.LEFT).get(CategoryEntity_.id)
                )
            );
        }
        return specification;
    }
}
