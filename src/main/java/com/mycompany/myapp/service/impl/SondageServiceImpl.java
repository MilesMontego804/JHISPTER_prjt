package com.mycompany.myapp.service.impl;

import com.mycompany.myapp.domain.Sondage;
import com.mycompany.myapp.repository.SondageRepository;
import com.mycompany.myapp.service.SondageService;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Sondage}.
 */
@Service
@Transactional
public class SondageServiceImpl implements SondageService {

    private static final Logger LOG = LoggerFactory.getLogger(SondageServiceImpl.class);

    private final SondageRepository sondageRepository;

    public SondageServiceImpl(SondageRepository sondageRepository) {
        this.sondageRepository = sondageRepository;
    }

    @Override
    public Sondage save(Sondage sondage) {
        LOG.debug("Request to save Sondage : {}", sondage);
        return sondageRepository.save(sondage);
    }

    @Override
    public Sondage update(Sondage sondage) {
        LOG.debug("Request to update Sondage : {}", sondage);
        return sondageRepository.save(sondage);
    }

    @Override
    public Optional<Sondage> partialUpdate(Sondage sondage) {
        LOG.debug("Request to partially update Sondage : {}", sondage);

        return sondageRepository
            .findById(sondage.getId())
            .map(existingSondage -> {
                updateIfPresent(existingSondage::setNom, sondage.getNom());
                updateIfPresent(existingSondage::setDescription, sondage.getDescription());
                updateIfPresent(existingSondage::setDateCreation, sondage.getDateCreation());

                return existingSondage;
            })
            .map(sondageRepository::save);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sondage> findAll() {
        LOG.debug("Request to get all Sondages");
        return sondageRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Sondage> findOne(Long id) {
        LOG.debug("Request to get Sondage : {}", id);
        return sondageRepository.findById(id);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Sondage : {}", id);
        sondageRepository.deleteById(id);
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
