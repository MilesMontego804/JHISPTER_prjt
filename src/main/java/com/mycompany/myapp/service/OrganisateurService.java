package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Organisateur;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.Organisateur}.
 */
public interface OrganisateurService {
    /**
     * Save a organisateur.
     *
     * @param organisateur the entity to save.
     * @return the persisted entity.
     */
    Organisateur save(Organisateur organisateur);

    /**
     * Updates a organisateur.
     *
     * @param organisateur the entity to update.
     * @return the persisted entity.
     */
    Organisateur update(Organisateur organisateur);

    /**
     * Partially updates a organisateur.
     *
     * @param organisateur the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Organisateur> partialUpdate(Organisateur organisateur);

    /**
     * Get all the organisateurs.
     *
     * @return the list of entities.
     */
    List<Organisateur> findAll();

    /**
     * Get the "id" organisateur.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Organisateur> findOne(Long id);

    /**
     * Delete the "id" organisateur.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
