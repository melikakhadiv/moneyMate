package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.TransactionEntityRepository;
import com.mycompany.myapp.service.TransactionEntityQueryService;
import com.mycompany.myapp.service.TransactionEntityService;
import com.mycompany.myapp.service.criteria.TransactionEntityCriteria;
import com.mycompany.myapp.service.dto.TransactionEntityDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.TransactionEntity}.
 */
@RestController
@RequestMapping("/api/transaction-entities")
public class TransactionEntityResource {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionEntityResource.class);

    private static final String ENTITY_NAME = "transactionEntity";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final TransactionEntityService transactionEntityService;

    private final TransactionEntityRepository transactionEntityRepository;

    private final TransactionEntityQueryService transactionEntityQueryService;

    public TransactionEntityResource(
        TransactionEntityService transactionEntityService,
        TransactionEntityRepository transactionEntityRepository,
        TransactionEntityQueryService transactionEntityQueryService
    ) {
        this.transactionEntityService = transactionEntityService;
        this.transactionEntityRepository = transactionEntityRepository;
        this.transactionEntityQueryService = transactionEntityQueryService;
    }

    /**
     * {@code POST  /transaction-entities} : Create a new transactionEntity.
     *
     * @param transactionEntityDTO the transactionEntityDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new transactionEntityDTO, or with status {@code 400 (Bad Request)} if the transactionEntity has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TransactionEntityDTO> createTransactionEntity(@Valid @RequestBody TransactionEntityDTO transactionEntityDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save TransactionEntity : {}", transactionEntityDTO);
        if (transactionEntityDTO.getId() != null) {
            throw new BadRequestAlertException("A new transactionEntity cannot already have an ID", ENTITY_NAME, "idexists");
        }
        transactionEntityDTO = transactionEntityService.save(transactionEntityDTO);
        return ResponseEntity.created(new URI("/api/transaction-entities/" + transactionEntityDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, transactionEntityDTO.getId().toString()))
            .body(transactionEntityDTO);
    }

    /**
     * {@code PUT  /transaction-entities/:id} : Updates an existing transactionEntity.
     *
     * @param id the id of the transactionEntityDTO to save.
     * @param transactionEntityDTO the transactionEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated transactionEntityDTO,
     * or with status {@code 400 (Bad Request)} if the transactionEntityDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the transactionEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionEntityDTO> updateTransactionEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TransactionEntityDTO transactionEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update TransactionEntity : {}, {}", id, transactionEntityDTO);
        if (transactionEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, transactionEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!transactionEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        transactionEntityDTO = transactionEntityService.update(transactionEntityDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, transactionEntityDTO.getId().toString()))
            .body(transactionEntityDTO);
    }

    /**
     * {@code PATCH  /transaction-entities/:id} : Partial updates given fields of an existing transactionEntity, field will ignore if it is null
     *
     * @param id the id of the transactionEntityDTO to save.
     * @param transactionEntityDTO the transactionEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated transactionEntityDTO,
     * or with status {@code 400 (Bad Request)} if the transactionEntityDTO is not valid,
     * or with status {@code 404 (Not Found)} if the transactionEntityDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the transactionEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TransactionEntityDTO> partialUpdateTransactionEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TransactionEntityDTO transactionEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update TransactionEntity partially : {}, {}", id, transactionEntityDTO);
        if (transactionEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, transactionEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!transactionEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<TransactionEntityDTO> result = transactionEntityService.partialUpdate(transactionEntityDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, transactionEntityDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /transaction-entities} : get all the transactionEntities.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of transactionEntities in body.
     */
    @GetMapping("")
    public ResponseEntity<List<TransactionEntityDTO>> getAllTransactionEntities(
        TransactionEntityCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get TransactionEntities by criteria: {}", criteria);

        Page<TransactionEntityDTO> page = transactionEntityQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /transaction-entities/count} : count all the transactionEntities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countTransactionEntities(TransactionEntityCriteria criteria) {
        LOG.debug("REST request to count TransactionEntities by criteria: {}", criteria);
        return ResponseEntity.ok().body(transactionEntityQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /transaction-entities/:id} : get the "id" transactionEntity.
     *
     * @param id the id of the transactionEntityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the transactionEntityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionEntityDTO> getTransactionEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TransactionEntity : {}", id);
        Optional<TransactionEntityDTO> transactionEntityDTO = transactionEntityService.findOne(id);
        return ResponseUtil.wrapOrNotFound(transactionEntityDTO);
    }

    /**
     * {@code DELETE  /transaction-entities/:id} : delete the "id" transactionEntity.
     *
     * @param id the id of the transactionEntityDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransactionEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TransactionEntity : {}", id);
        transactionEntityService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
