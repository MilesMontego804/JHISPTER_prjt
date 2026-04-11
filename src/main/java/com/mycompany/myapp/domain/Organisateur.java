package com.mycompany.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Organisateur.
 */
@Entity
@Table(name = "organisateur")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Organisateur implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "email", nullable = false)
    private String email;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "organisateur")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "options", "organisateur" }, allowSetters = true)
    private Set<Sondage> sondages = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Organisateur id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return this.email;
    }

    public Organisateur email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Sondage> getSondages() {
        return this.sondages;
    }

    public void setSondages(Set<Sondage> sondages) {
        if (this.sondages != null) {
            this.sondages.forEach(i -> i.setOrganisateur(null));
        }
        if (sondages != null) {
            sondages.forEach(i -> i.setOrganisateur(this));
        }
        this.sondages = sondages;
    }

    public Organisateur sondages(Set<Sondage> sondages) {
        this.setSondages(sondages);
        return this;
    }

    public Organisateur addSondage(Sondage sondage) {
        this.sondages.add(sondage);
        sondage.setOrganisateur(this);
        return this;
    }

    public Organisateur removeSondage(Sondage sondage) {
        this.sondages.remove(sondage);
        sondage.setOrganisateur(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Organisateur)) {
            return false;
        }
        return getId() != null && getId().equals(((Organisateur) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Organisateur{" +
            "id=" + getId() +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
