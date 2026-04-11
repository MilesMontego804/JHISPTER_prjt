package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.OrganisateurTestSamples.*;
import static com.mycompany.myapp.domain.SondageTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OrganisateurTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Organisateur.class);
        Organisateur organisateur1 = getOrganisateurSample1();
        Organisateur organisateur2 = new Organisateur();
        assertThat(organisateur1).isNotEqualTo(organisateur2);

        organisateur2.setId(organisateur1.getId());
        assertThat(organisateur1).isEqualTo(organisateur2);

        organisateur2 = getOrganisateurSample2();
        assertThat(organisateur1).isNotEqualTo(organisateur2);
    }

    @Test
    void sondageTest() {
        Organisateur organisateur = getOrganisateurRandomSampleGenerator();
        Sondage sondageBack = getSondageRandomSampleGenerator();

        organisateur.addSondage(sondageBack);
        assertThat(organisateur.getSondages()).containsOnly(sondageBack);
        assertThat(sondageBack.getOrganisateur()).isEqualTo(organisateur);

        organisateur.removeSondage(sondageBack);
        assertThat(organisateur.getSondages()).doesNotContain(sondageBack);
        assertThat(sondageBack.getOrganisateur()).isNull();

        organisateur.sondages(new HashSet<>(Set.of(sondageBack)));
        assertThat(organisateur.getSondages()).containsOnly(sondageBack);
        assertThat(sondageBack.getOrganisateur()).isEqualTo(organisateur);

        organisateur.setSondages(new HashSet<>());
        assertThat(organisateur.getSondages()).doesNotContain(sondageBack);
        assertThat(sondageBack.getOrganisateur()).isNull();
    }
}
