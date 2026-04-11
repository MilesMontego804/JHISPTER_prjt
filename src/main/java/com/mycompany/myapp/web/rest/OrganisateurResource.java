package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Organisateur;
import com.mycompany.myapp.repository.OrganisateurRepository;
import com.mycompany.myapp.service.OrganisateurService;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.Organisateur}.
 */
@RestController
@RequestMapping("/api/organisateurs")
public class OrganisateurResource {

    private static final Logger LOG = LoggerFactory.getLogger(OrganisateurResource.class);

    private static final String ENTITY_NAME = "organisateur";

    @Value("${jhipster.clientApp.name:sondage}")
    private String applicationName;

    private final OrganisateurService organisateurService;

    private final OrganisateurRepository organisateurRepository;

    public OrganisateurResource(OrganisateurService organisateurService, OrganisateurRepository organisateurRepository) {
        this.organisateurService = organisateurService;
        this.organisateurRepository = organisateurRepository;
    }

    /**
     * {@code POST  /organisateurs} : Create a new organisateur.
     *
     * @param organisateur the organisateur to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new organisateur, or with status {@code 400 (Bad Request)} if the organisateur has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Organisateur> createOrganisateur(@Valid @RequestBody Organisateur organisateur) throws URISyntaxException {
        LOG.debug("REST request to save Organisateur : {}", organisateur);
        if (organisateur.getId() != null) {
            throw new BadRequestAlertException("A new organisateur cannot already have an ID", ENTITY_NAME, "idexists");
        }
        organisateur = organisateurService.save(organisateur);
        return ResponseEntity.created(new URI("/api/organisateurs/" + organisateur.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, organisateur.getId().toString()))
            .body(organisateur);
    }

    /**
     * {@code PUT  /organisateurs/:id} : Updates an existing organisateur.
     *
     * @param id the id of the organisateur to save.
     * @param organisateur the organisateur to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated organisateur,
     * or with status {@code 400 (Bad Request)} if the organisateur is not valid,
     * or with status {@code 500 (Internal Server Error)} if the organisateur couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Organisateur> updateOrganisateur(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Organisateur organisateur
    ) throws URISyntaxException {
        LOG.debug("REST request to update Organisateur : {}, {}", id, organisateur);
        if (organisateur.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, organisateur.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!organisateurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        organisateur = organisateurService.update(organisateur);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, organisateur.getId().toString()))
            .body(organisateur);
    }

    /**
     * {@code PATCH  /organisateurs/:id} : Partial updates given fields of an existing organisateur, field will ignore if it is null
     *
     * @param id the id of the organisateur to save.
     * @param organisateur the organisateur to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated organisateur,
     * or with status {@code 400 (Bad Request)} if the organisateur is not valid,
     * or with status {@code 404 (Not Found)} if the organisateur is not found,
     * or with status {@code 500 (Internal Server Error)} if the organisateur couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Organisateur> partialUpdateOrganisateur(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Organisateur organisateur
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Organisateur partially : {}, {}", id, organisateur);
        if (organisateur.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, organisateur.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!organisateurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Organisateur> result = organisateurService.partialUpdate(organisateur);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, organisateur.getId().toString())
        );
    }

    /**
     * {@code GET  /organisateurs} : get all the Organisateurs.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Organisateurs in body.
     */
    @GetMapping("")
    public List<Organisateur> getAllOrganisateurs() {
        LOG.debug("REST request to get all Organisateurs");
        return organisateurService.findAll();
    }

    /**
     * {@code GET  /organisateurs/:id} : get the "id" organisateur.
     *
     * @param id the id of the organisateur to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the organisateur, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Organisateur> getOrganisateur(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Organisateur : {}", id);
        Optional<Organisateur> organisateur = organisateurService.findOne(id);
        return ResponseUtil.wrapOrNotFound(organisateur);
    }

    /**
     * {@code DELETE  /organisateurs/:id} : delete the "id" organisateur.
     *
     * @param id the id of the organisateur to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganisateur(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Organisateur : {}", id);
        organisateurService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
