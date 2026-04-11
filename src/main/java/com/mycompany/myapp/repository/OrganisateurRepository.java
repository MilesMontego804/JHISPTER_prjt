package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.Organisateur;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Organisateur entity.
 */
@SuppressWarnings("unused")
@Repository
public interface OrganisateurRepository extends JpaRepository<Organisateur, Long> {}
