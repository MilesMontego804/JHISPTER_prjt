package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.OptionTestSamples.*;
import static com.mycompany.myapp.domain.OrganisateurTestSamples.*;
import static com.mycompany.myapp.domain.SondageTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SondageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Sondage.class);
        Sondage sondage1 = getSondageSample1();
        Sondage sondage2 = new Sondage();
        assertThat(sondage1).isNotEqualTo(sondage2);

        sondage2.setId(sondage1.getId());
        assertThat(sondage1).isEqualTo(sondage2);

        sondage2 = getSondageSample2();
        assertThat(sondage1).isNotEqualTo(sondage2);
    }

    @Test
    void optionTest() {
        Sondage sondage = getSondageRandomSampleGenerator();
        Option optionBack = getOptionRandomSampleGenerator();

        sondage.addOption(optionBack);
        assertThat(sondage.getOptions()).containsOnly(optionBack);
        assertThat(optionBack.getSondage()).isEqualTo(sondage);

        sondage.removeOption(optionBack);
        assertThat(sondage.getOptions()).doesNotContain(optionBack);
        assertThat(optionBack.getSondage()).isNull();

        sondage.options(new HashSet<>(Set.of(optionBack)));
        assertThat(sondage.getOptions()).containsOnly(optionBack);
        assertThat(optionBack.getSondage()).isEqualTo(sondage);

        sondage.setOptions(new HashSet<>());
        assertThat(sondage.getOptions()).doesNotContain(optionBack);
        assertThat(optionBack.getSondage()).isNull();
    }

    @Test
    void organisateurTest() {
        Sondage sondage = getSondageRandomSampleGenerator();
        Organisateur organisateurBack = getOrganisateurRandomSampleGenerator();

        sondage.setOrganisateur(organisateurBack);
        assertThat(sondage.getOrganisateur()).isEqualTo(organisateurBack);

        sondage.organisateur(null);
        assertThat(sondage.getOrganisateur()).isNull();
    }
}
