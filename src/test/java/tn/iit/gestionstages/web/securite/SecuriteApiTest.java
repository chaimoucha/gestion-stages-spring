package tn.iit.gestionstages.web.securite;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Verifie les vraies regles de securite de l'API (base H2 en memoire). */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:securite;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
class SecuriteApiTest {

    @Autowired
    private MockMvc mockMvc;

    private static final RequestPostProcessor ADMIN = user("admin@iit.tn").roles("ADMIN");
    private static final RequestPostProcessor ETUDIANT = user("amira.trabelsi@iit.tn").roles("ETUDIANT");

    @Test
    void sansConnexion_renvoie401() throws Exception {
        mockMvc.perform(get("/api/etudiants")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/moi")).andExpect(status().isUnauthorized());
    }

    @Test
    void admin_litLesEtudiants() throws Exception {
        mockMvc.perform(get("/api/etudiants").with(ADMIN)).andExpect(status().isOk());
    }

    @Test
    void etudiant_neVoitPasLaListeDesEtudiants() throws Exception {
        mockMvc.perform(get("/api/etudiants").with(ETUDIANT)).andExpect(status().isForbidden());
    }

    @Test
    void etudiant_neSupprimePasUnEnseignant() throws Exception {
        mockMvc.perform(delete("/api/enseignants/1").with(ETUDIANT).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiant_nAgitPasAuNomDUnAutre() throws Exception {
        mockMvc.perform(post("/api/etapes/1/soumission?etudiantId=999").with(ETUDIANT).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void ecritureSansJetonCsrf_estRefusee() throws Exception {
        mockMvc.perform(delete("/api/entreprises/9999").with(ADMIN)).andExpect(status().isForbidden());
    }

    @Test
    void ecritureAvecJetonCsrf_passeLaSecurite() throws Exception {
        mockMvc.perform(delete("/api/entreprises/9999").with(ADMIN).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
