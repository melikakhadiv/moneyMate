package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.AccountEntity;
import com.mycompany.myapp.repository.AccountEntityRepository;
import com.mycompany.myapp.service.criteria.AccountEntityCriteria;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import com.mycompany.myapp.service.mapper.AccountEntityMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link AccountEntity} entities in the database.
 * The main input is a {@link AccountEntityCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link AccountEntityDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AccountEntityQueryService extends QueryService<AccountEntity> {

    private static final Logger LOG = LoggerFactory.getLogger(AccountEntityQueryService.class);

    private final AccountEntityRepository accountEntityRepository;

    private final AccountEntityMapper accountEntityMapper;

    public AccountEntityQueryService(AccountEntityRepository accountEntityRepository, AccountEntityMapper accountEntityMapper) {
        this.accountEntityRepository = accountEntityRepository;
        this.accountEntityMapper = accountEntityMapper;
    }

    /**
     * Return a {@link Page} of {@link AccountEntityDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<AccountEntityDTO> findByCriteria(AccountEntityCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<AccountEntity> specification = createSpecification(criteria);
        return accountEntityRepository.findAll(specification, page).map(accountEntityMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AccountEntityCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<AccountEntity> specification = createSpecification(criteria);
        return accountEntityRepository.count(specification);
    }

    /**
     * Function to convert {@link AccountEntityCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<AccountEntity> createSpecification(AccountEntityCriteria criteria) {
        Specification<AccountEntity> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), AccountEntity_.id),
                buildStringSpecification(criteria.getName(), AccountEntity_.name),
                buildSpecification(criteria.getType(), AccountEntity_.type),
                buildRangeSpecification(criteria.getBalance(), AccountEntity_.balance)
            );
        }
        return specification;
    }
}
