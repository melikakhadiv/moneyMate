package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.CategoryEntityRepository;
import com.mycompany.myapp.service.CategoryEntityQueryService;
import com.mycompany.myapp.service.CategoryEntityService;
import com.mycompany.myapp.service.criteria.CategoryEntityCriteria;
import com.mycompany.myapp.service.dto.CategoryEntityDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.CategoryEntity}.
 */
@RestController
@RequestMapping("/api/category-entities")
public class CategoryEntityResource {

    private static final Logger LOG = LoggerFactory.getLogger(CategoryEntityResource.class);

    private static final String ENTITY_NAME = "categoryEntity";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CategoryEntityService categoryEntityService;

    private final CategoryEntityRepository categoryEntityRepository;

    private final CategoryEntityQueryService categoryEntityQueryService;

    public CategoryEntityResource(
        CategoryEntityService categoryEntityService,
        CategoryEntityRepository categoryEntityRepository,
        CategoryEntityQueryService categoryEntityQueryService
    ) {
        this.categoryEntityService = categoryEntityService;
        this.categoryEntityRepository = categoryEntityRepository;
        this.categoryEntityQueryService = categoryEntityQueryService;
    }

    /**
     * {@code POST  /category-entities} : Create a new categoryEntity.
     *
     * @param categoryEntityDTO the categoryEntityDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new categoryEntityDTO, or with status {@code 400 (Bad Request)} if the categoryEntity has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CategoryEntityDTO> createCategoryEntity(@Valid @RequestBody CategoryEntityDTO categoryEntityDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save CategoryEntity : {}", categoryEntityDTO);
        if (categoryEntityDTO.getId() != null) {
            throw new BadRequestAlertException("A new categoryEntity cannot already have an ID", ENTITY_NAME, "idexists");
        }
        categoryEntityDTO = categoryEntityService.save(categoryEntityDTO);
        return ResponseEntity.created(new URI("/api/category-entities/" + categoryEntityDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, categoryEntityDTO.getId().toString()))
            .body(categoryEntityDTO);
    }

    /**
     * {@code PUT  /category-entities/:id} : Updates an existing categoryEntity.
     *
     * @param id the id of the categoryEntityDTO to save.
     * @param categoryEntityDTO the categoryEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated categoryEntityDTO,
     * or with status {@code 400 (Bad Request)} if the categoryEntityDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the categoryEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryEntityDTO> updateCategoryEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CategoryEntityDTO categoryEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update CategoryEntity : {}, {}", id, categoryEntityDTO);
        if (categoryEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, categoryEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!categoryEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        categoryEntityDTO = categoryEntityService.update(categoryEntityDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, categoryEntityDTO.getId().toString()))
            .body(categoryEntityDTO);
    }

    /**
     * {@code PATCH  /category-entities/:id} : Partial updates given fields of an existing categoryEntity, field will ignore if it is null
     *
     * @param id the id of the categoryEntityDTO to save.
     * @param categoryEntityDTO the categoryEntityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated categoryEntityDTO,
     * or with status {@code 400 (Bad Request)} if the categoryEntityDTO is not valid,
     * or with status {@code 404 (Not Found)} if the categoryEntityDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the categoryEntityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CategoryEntityDTO> partialUpdateCategoryEntity(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CategoryEntityDTO categoryEntityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update CategoryEntity partially : {}, {}", id, categoryEntityDTO);
        if (categoryEntityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, categoryEntityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!categoryEntityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CategoryEntityDTO> result = categoryEntityService.partialUpdate(categoryEntityDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, categoryEntityDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /category-entities} : get all the categoryEntities.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of categoryEntities in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CategoryEntityDTO>> getAllCategoryEntities(
        CategoryEntityCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get CategoryEntities by criteria: {}", criteria);

        Page<CategoryEntityDTO> page = categoryEntityQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /category-entities/count} : count all the categoryEntities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countCategoryEntities(CategoryEntityCriteria criteria) {
        LOG.debug("REST request to count CategoryEntities by criteria: {}", criteria);
        return ResponseEntity.ok().body(categoryEntityQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /category-entities/:id} : get the "id" categoryEntity.
     *
     * @param id the id of the categoryEntityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the categoryEntityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryEntityDTO> getCategoryEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CategoryEntity : {}", id);
        Optional<CategoryEntityDTO> categoryEntityDTO = categoryEntityService.findOne(id);
        return ResponseUtil.wrapOrNotFound(categoryEntityDTO);
    }

    /**
     * {@code DELETE  /category-entities/:id} : delete the "id" categoryEntity.
     *
     * @param id the id of the categoryEntityDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategoryEntity(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CategoryEntity : {}", id);
        categoryEntityService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
