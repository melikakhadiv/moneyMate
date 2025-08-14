package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.AccountEntityRepository;
import com.mycompany.myapp.service.AccountEntityQueryService;
import com.mycompany.myapp.service.AccountEntityService;
import com.mycompany.myapp.service.criteria.AccountEntityCriteria;
import com.mycompany.myapp.service.dto.AccountEntityDTO;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.AccountEntity}.
 */
@RestController
@RequestMapping("/api/account-entities")
public class AccountEntityResource {

    private static final Logger LOG = LoggerFactory.getLogger(AccountEntityResource.class);

    private static final String ENTITY_NAME = "accountEntity";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AccountEntityService accountEntityService;

    private final AccountEntityRepository accountEntityRepository;

    private final AccountEntityQueryService accountEntityQueryService;

    public AccountEntityResource(
        AccountEntityService accountEntityService,
        AccountEntityRepository accountEntityRepository,
        AccountEntityQueryService accountEntityQueryService
    ) {
        this.accountEntityService = accountEntityService;
        this.accountEntityRepository = accountEntityRepository;
        this.accountEntityQueryService = accountEntityQueryService;
    }

    /**
     * {@code POST  /account-entities} : Create a new accountEntity.
     *
     * @param accountEntityDTO the accountEntityDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new accountEntityDTO, or with status {@code 400 (Bad Request)} if the accountEntity has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AccountEntityDTO> createAccountEntity(@Valid @RequestBody AccountEntityDTO accountEntityDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save AccountEntity : {}", accountEntityDTO);
        if (accountEntityDTO.getId() != null) {
            throw new BadRequestAlertException("A new accountEntity cannot already have an ID", ENTITY_NAME, "idexists");
        }
        accountEntityDTO = accountEntityService.save(accountEntityDTO);
        return ResponseEntity.created(new URI("/api/account-entities/" + accountEntityDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, accountEntityDTO.getId().toString()))
            .body(accountEntityDTO);
    }

    /**
     * {@code PUT  /account-entities/:id} : Updates an existing accountEntity.
     *
     * @param id the id of the accountEntityDTO to save.
     * @param accountEntityDTO the accountEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accountEntityDTO,
     * or with status {@code 400 (Bad Request)} if the accountEntityDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the accountEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AccountEntityDTO> updateAccountEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AccountEntityDTO accountEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AccountEntity : {}, {}", id, accountEntityDTO);
        if (accountEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accountEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accountEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        accountEntityDTO = accountEntityService.update(accountEntityDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accountEntityDTO.getId().toString()))
            .body(accountEntityDTO);
    }

    /**
     * {@code PATCH  /account-entities/:id} : Partial updates given fields of an existing accountEntity, field will ignore if it is null
     *
     * @param id the id of the accountEntityDTO to save.
     * @param accountEntityDTO the accountEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated accountEntityDTO,
     * or with status {@code 400 (Bad Request)} if the accountEntityDTO is not valid,
     * or with status {@code 404 (Not Found)} if the accountEntityDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the accountEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AccountEntityDTO> partialUpdateAccountEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AccountEntityDTO accountEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AccountEntity partially : {}, {}", id, accountEntityDTO);
        if (accountEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, accountEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!accountEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AccountEntityDTO> result = accountEntityService.partialUpdate(accountEntityDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, accountEntityDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /account-entities} : get all the accountEntities.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of accountEntities in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AccountEntityDTO>> getAllAccountEntities(
        AccountEntityCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get AccountEntities by criteria: {}", criteria);

        Page<AccountEntityDTO> page = accountEntityQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /account-entities/count} : count all the accountEntities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAccountEntities(AccountEntityCriteria criteria) {
        LOG.debug("REST request to count AccountEntities by criteria: {}", criteria);
        return ResponseEntity.ok().body(accountEntityQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /account-entities/:id} : get the "id" accountEntity.
     *
     * @param id the id of the accountEntityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the accountEntityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountEntityDTO> getAccountEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AccountEntity : {}", id);
        Optional<AccountEntityDTO> accountEntityDTO = accountEntityService.findOne(id);
        return ResponseUtil.wrapOrNotFound(accountEntityDTO);
    }

    /**
     * {@code DELETE  /account-entities/:id} : delete the "id" accountEntity.
     *
     * @param id the id of the accountEntityDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccountEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AccountEntity : {}", id);
        accountEntityService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
