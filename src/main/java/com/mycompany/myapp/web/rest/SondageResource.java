package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Sondage;
import com.mycompany.myapp.repository.SondageRepository;
import com.mycompany.myapp.service.SondageService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.Sondage}.
 */
@RestController
@RequestMapping("/api/sondages")
public class SondageResource {

    private static final Logger LOG = LoggerFactory.getLogger(SondageResource.class);

    private static final String ENTITY_NAME = "sondage";

    @Value("${jhipster.clientApp.name:sondage}")
    private String applicationName;

    private final SondageService sondageService;

    private final SondageRepository sondageRepository;

    public SondageResource(SondageService sondageService, SondageRepository sondageRepository) {
        this.sondageService = sondageService;
        this.sondageRepository = sondageRepository;
    }

    /**
     * {@code POST  /sondages} : Create a new sondage.
     *
     * @param sondage the sondage to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new sondage, or with status {@code 400 (Bad Request)} if the sondage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Sondage> createSondage(@Valid @RequestBody Sondage sondage) throws URISyntaxException {
        LOG.debug("REST request to save Sondage : {}", sondage);
        if (sondage.getId() != null) {
            throw new BadRequestAlertException("A new sondage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        sondage = sondageService.save(sondage);
        return ResponseEntity.created(new URI("/api/sondages/" + sondage.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, sondage.getId().toString()))
            .body(sondage);
    }

    /**
     * {@code PUT  /sondages/:id} : Updates an existing sondage.
     *
     * @param id the id of the sondage to save.
     * @param sondage the sondage to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sondage,
     * or with status {@code 400 (Bad Request)} if the sondage is not valid,
     * or with status {@code 500 (Internal Server Error)} if the sondage couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Sondage> updateSondage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Sondage sondage
    ) throws URISyntaxException {
        LOG.debug("REST request to update Sondage : {}, {}", id, sondage);
        if (sondage.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sondage.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sondageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        sondage = sondageService.update(sondage);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, sondage.getId().toString()))
            .body(sondage);
    }

    /**
     * {@code PATCH  /sondages/:id} : Partial updates given fields of an existing sondage, field will ignore if it is null
     *
     * @param id the id of the sondage to save.
     * @param sondage the sondage to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sondage,
     * or with status {@code 400 (Bad Request)} if the sondage is not valid,
     * or with status {@code 404 (Not Found)} if the sondage is not found,
     * or with status {@code 500 (Internal Server Error)} if the sondage couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Sondage> partialUpdateSondage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Sondage sondage
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Sondage partially : {}, {}", id, sondage);
        if (sondage.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sondage.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sondageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Sondage> result = sondageService.partialUpdate(sondage);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, sondage.getId().toString())
        );
    }

    /**
     * {@code GET  /sondages} : get all the Sondages.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Sondages in body.
     */
    @GetMapping("")
    public List<Sondage> getAllSondages() {
        LOG.debug("REST request to get all Sondages");
        return sondageService.findAll();
    }

    /**
     * {@code GET  /sondages/:id} : get the "id" sondage.
     *
     * @param id the id of the sondage to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the sondage, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Sondage> getSondage(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Sondage : {}", id);
        Optional<Sondage> sondage = sondageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(sondage);
    }

    /**
     * {@code DELETE  /sondages/:id} : delete the "id" sondage.
     *
     * @param id the id of the sondage to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSondage(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Sondage : {}", id);
        sondageService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
