package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.SondageAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Sondage;
import com.mycompany.myapp.repository.SondageRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link SondageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SondageResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Instant DEFAULT_DATE_CREATION = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE_CREATION = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/sondages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SondageRepository sondageRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSondageMockMvc;

    private Sondage sondage;

    private Sondage insertedSondage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Sondage createEntity() {
        return new Sondage().nom(DEFAULT_NOM).description(DEFAULT_DESCRIPTION).dateCreation(DEFAULT_DATE_CREATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Sondage createUpdatedEntity() {
        return new Sondage().nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).dateCreation(UPDATED_DATE_CREATION);
    }

    @BeforeEach
    void initTest() {
        sondage = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSondage != null) {
            sondageRepository.delete(insertedSondage);
            insertedSondage = null;
        }
    }

    @Test
    @Transactional
    void createSondage() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Sondage
        var returnedSondage = om.readValue(
            restSondageMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sondage)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Sondage.class
        );

        // Validate the Sondage in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertSondageUpdatableFieldsEquals(returnedSondage, getPersistedSondage(returnedSondage));

        insertedSondage = returnedSondage;
    }

    @Test
    @Transactional
    void createSondageWithExistingId() throws Exception {
        // Create the Sondage with an existing ID
        sondage.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSondageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sondage)))
            .andExpect(status().isBadRequest());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sondage.setNom(null);

        // Create the Sondage, which fails.

        restSondageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sondage)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSondages() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        // Get all the sondageList
        restSondageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(sondage.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].dateCreation").value(hasItem(DEFAULT_DATE_CREATION.toString())));
    }

    @Test
    @Transactional
    void getSondage() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        // Get the sondage
        restSondageMockMvc
            .perform(get(ENTITY_API_URL_ID, sondage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(sondage.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.dateCreation").value(DEFAULT_DATE_CREATION.toString()));
    }

    @Test
    @Transactional
    void getNonExistingSondage() throws Exception {
        // Get the sondage
        restSondageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSondage() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sondage
        Sondage updatedSondage = sondageRepository.findById(sondage.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSondage are not directly saved in db
        em.detach(updatedSondage);
        updatedSondage.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).dateCreation(UPDATED_DATE_CREATION);

        restSondageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedSondage.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedSondage))
            )
            .andExpect(status().isOk());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSondageToMatchAllProperties(updatedSondage);
    }

    @Test
    @Transactional
    void putNonExistingSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(put(ENTITY_API_URL_ID, sondage.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sondage)))
            .andExpect(status().isBadRequest());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(sondage))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sondage)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSondageWithPatch() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sondage using partial update
        Sondage partialUpdatedSondage = new Sondage();
        partialUpdatedSondage.setId(sondage.getId());

        partialUpdatedSondage.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).dateCreation(UPDATED_DATE_CREATION);

        restSondageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSondage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSondage))
            )
            .andExpect(status().isOk());

        // Validate the Sondage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSondageUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedSondage, sondage), getPersistedSondage(sondage));
    }

    @Test
    @Transactional
    void fullUpdateSondageWithPatch() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sondage using partial update
        Sondage partialUpdatedSondage = new Sondage();
        partialUpdatedSondage.setId(sondage.getId());

        partialUpdatedSondage.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).dateCreation(UPDATED_DATE_CREATION);

        restSondageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSondage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSondage))
            )
            .andExpect(status().isOk());

        // Validate the Sondage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSondageUpdatableFieldsEquals(partialUpdatedSondage, getPersistedSondage(partialUpdatedSondage));
    }

    @Test
    @Transactional
    void patchNonExistingSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, sondage.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(sondage))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(sondage))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSondage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sondage.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSondageMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(sondage)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Sondage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSondage() throws Exception {
        // Initialize the database
        insertedSondage = sondageRepository.saveAndFlush(sondage);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the sondage
        restSondageMockMvc
            .perform(delete(ENTITY_API_URL_ID, sondage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return sondageRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Sondage getPersistedSondage(Sondage sondage) {
        return sondageRepository.findById(sondage.getId()).orElseThrow();
    }

    protected void assertPersistedSondageToMatchAllProperties(Sondage expectedSondage) {
        assertSondageAllPropertiesEquals(expectedSondage, getPersistedSondage(expectedSondage));
    }

    protected void assertPersistedSondageToMatchUpdatableProperties(Sondage expectedSondage) {
        assertSondageAllUpdatablePropertiesEquals(expectedSondage, getPersistedSondage(expectedSondage));
    }
}
