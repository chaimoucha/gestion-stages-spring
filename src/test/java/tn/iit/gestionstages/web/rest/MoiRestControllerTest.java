package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.config.UtilisateurConnecte;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MoiRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class MoiRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UtilisateurConnecte utilisateur;

    @Test
    void moi_sansConnexion_renvoie401() throws Exception {
        mockMvc.perform(get("/api/moi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void moi_etudiant_renvoieSonId() throws Exception {
        when(utilisateur.idEtudiant("amira@iit.tn")).thenReturn(1L);
        when(utilisateur.nomAffiche(any())).thenReturn("Amira Trabelsi");

        mockMvc.perform(get("/api/moi").principal(new UsernamePasswordAuthenticationToken(
                        "amira@iit.tn", "x", AuthorityUtils.createAuthorityList("ROLE_ETUDIANT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nomComplet").value("Amira Trabelsi"));
    }
}
