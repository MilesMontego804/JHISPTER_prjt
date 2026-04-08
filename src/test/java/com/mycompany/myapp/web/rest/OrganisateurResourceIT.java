package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.OrganisateurAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Organisateur;
import com.mycompany.myapp.repository.OrganisateurRepository;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link OrganisateurResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class OrganisateurResourceIT {

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/organisateurs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private OrganisateurRepository organisateurRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restOrganisateurMockMvc;

    private Organisateur organisateur;

    private Organisateur insertedOrganisateur;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Organisateur createEntity() {
        return new Organisateur().email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Organisateur createUpdatedEntity() {
        return new Organisateur().email(UPDATED_EMAIL);
    }

    @BeforeEach
    void initTest() {
        organisateur = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedOrganisateur != null) {
            organisateurRepository.delete(insertedOrganisateur);
            insertedOrganisateur = null;
        }
    }

    @Test
    @Transactional
    void createOrganisateur() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Organisateur
        var returnedOrganisateur = om.readValue(
            restOrganisateurMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(organisateur)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Organisateur.class
        );

        // Validate the Organisateur in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertOrganisateurUpdatableFieldsEquals(returnedOrganisateur, getPersistedOrganisateur(returnedOrganisateur));

        insertedOrganisateur = returnedOrganisateur;
    }

    @Test
    @Transactional
    void createOrganisateurWithExistingId() throws Exception {
        // Create the Organisateur with an existing ID
        organisateur.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restOrganisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(organisateur)))
            .andExpect(status().isBadRequest());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        organisateur.setEmail(null);

        // Create the Organisateur, which fails.

        restOrganisateurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(organisateur)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllOrganisateurs() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        // Get all the organisateurList
        restOrganisateurMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(organisateur.getId().intValue())))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @Test
    @Transactional
    void getOrganisateur() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        // Get the organisateur
        restOrganisateurMockMvc
            .perform(get(ENTITY_API_URL_ID, organisateur.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(organisateur.getId().intValue()))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getNonExistingOrganisateur() throws Exception {
        // Get the organisateur
        restOrganisateurMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingOrganisateur() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the organisateur
        Organisateur updatedOrganisateur = organisateurRepository.findById(organisateur.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedOrganisateur are not directly saved in db
        em.detach(updatedOrganisateur);
        updatedOrganisateur.email(UPDATED_EMAIL);

        restOrganisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedOrganisateur.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedOrganisateur))
            )
            .andExpect(status().isOk());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedOrganisateurToMatchAllProperties(updatedOrganisateur);
    }

    @Test
    @Transactional
    void putNonExistingOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, organisateur.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(organisateur))
            )
            .andExpect(status().isBadRequest());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(organisateur))
            )
            .andExpect(status().isBadRequest());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(organisateur)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateOrganisateurWithPatch() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the organisateur using partial update
        Organisateur partialUpdatedOrganisateur = new Organisateur();
        partialUpdatedOrganisateur.setId(organisateur.getId());

        restOrganisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrganisateur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOrganisateur))
            )
            .andExpect(status().isOk());

        // Validate the Organisateur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOrganisateurUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedOrganisateur, organisateur),
            getPersistedOrganisateur(organisateur)
        );
    }

    @Test
    @Transactional
    void fullUpdateOrganisateurWithPatch() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the organisateur using partial update
        Organisateur partialUpdatedOrganisateur = new Organisateur();
        partialUpdatedOrganisateur.setId(organisateur.getId());

        partialUpdatedOrganisateur.email(UPDATED_EMAIL);

        restOrganisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedOrganisateur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedOrganisateur))
            )
            .andExpect(status().isOk());

        // Validate the Organisateur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertOrganisateurUpdatableFieldsEquals(partialUpdatedOrganisateur, getPersistedOrganisateur(partialUpdatedOrganisateur));
    }

    @Test
    @Transactional
    void patchNonExistingOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, organisateur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(organisateur))
            )
            .andExpect(status().isBadRequest());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(organisateur))
            )
            .andExpect(status().isBadRequest());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamOrganisateur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        organisateur.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restOrganisateurMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(organisateur)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Organisateur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteOrganisateur() throws Exception {
        // Initialize the database
        insertedOrganisateur = organisateurRepository.saveAndFlush(organisateur);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the organisateur
        restOrganisateurMockMvc
            .perform(delete(ENTITY_API_URL_ID, organisateur.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return organisateurRepository.count();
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

    protected Organisateur getPersistedOrganisateur(Organisateur organisateur) {
        return organisateurRepository.findById(organisateur.getId()).orElseThrow();
    }

    protected void assertPersistedOrganisateurToMatchAllProperties(Organisateur expectedOrganisateur) {
        assertOrganisateurAllPropertiesEquals(expectedOrganisateur, getPersistedOrganisateur(expectedOrganisateur));
    }

    protected void assertPersistedOrganisateurToMatchUpdatableProperties(Organisateur expectedOrganisateur) {
        assertOrganisateurAllUpdatablePropertiesEquals(expectedOrganisateur, getPersistedOrganisateur(expectedOrganisateur));
    }
}
