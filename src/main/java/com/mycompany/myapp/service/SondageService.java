package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Sondage;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.mycompany.myapp.domain.Sondage}.
 */
public interface SondageService {
    /**
     * Save a sondage.
     *
     * @param sondage the entity to save.
     * @return the persisted entity.
     */
    Sondage save(Sondage sondage);

    /**
     * Updates a sondage.
     *
     * @param sondage the entity to update.
     * @return the persisted entity.
     */
    Sondage update(Sondage sondage);

    /**
     * Partially updates a sondage.
     *
     * @param sondage the entity to update partially.
     * @return the persisted entity.
     */
    Optional<Sondage> partialUpdate(Sondage sondage);

    /**
     * Get all the sondages.
     *
     * @return the list of entities.
     */
    List<Sondage> findAll();

    /**
     * Get the "id" sondage.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<Sondage> findOne(Long id);

    /**
     * Delete the "id" sondage.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
