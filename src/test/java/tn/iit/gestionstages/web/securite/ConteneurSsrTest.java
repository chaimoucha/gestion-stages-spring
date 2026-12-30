package tn.iit.gestionstages.web.securite;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Profil "ssr" : les pages repondent, l'API et les pages CSR sont absentes. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:conteneurssr;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@ActiveProfiles("ssr")
class ConteneurSsrTest {

    private static final RequestPostProcessor ADMIN = user("admin@iit.tn").roles("ADMIN");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void lesPagesRepondent() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/admin").with(ADMIN)).andExpect(status().isOk());
        mockMvc.perform(get("/").with(ADMIN)).andExpect(redirectedUrl("/admin"));
    }

    @Test
    void lApiEtLeCsrSontAbsents() throws Exception {
        mockMvc.perform(get("/api/etudiants").with(ADMIN)).andExpect(status().isNotFound());
        mockMvc.perform(get("/csr/index.html").with(ADMIN)).andExpect(status().isNotFound());
    }
}
