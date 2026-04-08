package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Sondage;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Sondage entity.
 */
@SuppressWarnings("unused")
@Repository
public interface SondageRepository extends JpaRepository<Sondage, Long> {}
