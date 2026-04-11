package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Organisateur;
import com.mycompany.myapp.repository.OrganisateurRepository;
import com.mycompany.myapp.service.OrganisateurService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Organisateur}.
 */
@Service
@Transactional
public class OrganisateurServiceImpl implements OrganisateurService {

    private static final Logger LOG = LoggerFactory.getLogger(OrganisateurServiceImpl.class);

    private final OrganisateurRepository organisateurRepository;

    public OrganisateurServiceImpl(OrganisateurRepository organisateurRepository) {
        this.organisateurRepository = organisateurRepository;
    }

    @Override
    public Organisateur save(Organisateur organisateur) {
        LOG.debug("Request to save Organisateur : {}", organisateur);
        return organisateurRepository.save(organisateur);
    }

    @Override
    public Organisateur update(Organisateur organisateur) {
        LOG.debug("Request to update Organisateur : {}", organisateur);
        return organisateurRepository.save(organisateur);
    }

    @Override
    public Optional<Organisateur> partialUpdate(Organisateur organisateur) {
        LOG.debug("Request to partially update Organisateur : {}", organisateur);

        return organisateurRepository
            .findById(organisateur.getId())
            .map(existingOrganisateur -> {
                updateIfPresent(existingOrganisateur::setEmail, organisateur.getEmail());

                return existingOrganisateur;
            })
            .map(organisateurRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Organisateur> findAll() {
        LOG.debug("Request to get all Organisateurs");
        return organisateurRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Organisateur> findOne(Long id) {
        LOG.debug("Request to get Organisateur : {}", id);
        return organisateurRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Organisateur : {}", id);
        organisateurRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
