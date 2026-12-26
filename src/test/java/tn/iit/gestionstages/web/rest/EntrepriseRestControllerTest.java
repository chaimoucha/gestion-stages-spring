package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste uniquement la couche REST : les services sont remplaces par des mocks Mockito.
 * Aucune base de donnees, aucune implementation de Chaima n'est necessaire.
 */
@WebMvcTest(EntrepriseRestController.class)
@AutoConfigureMockMvc(addFilters = false) // pas de filtres Spring Security dans les tests REST
class EntrepriseRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntrepriseService entrepriseService;

    @MockitoBean
    private StageService stageService;

    private final EntrepriseResponse novatech = new EntrepriseResponse(
            7L, "NovaTech", "Services numeriques", "Route de Tunis", "Sfax", "contact@novatech.tn", "74000000", 2);

    @Test
    void rechercher_renvoieLaListe() throws Exception {
        when(entrepriseService.search(null)).thenReturn(List.of(novatech));

        mockMvc.perform(get("/api/entreprises"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].nom").value("NovaTech"));
    }

    @Test
    void trouver_idInexistant_renvoie404() throws Exception {
        when(entrepriseService.findById(99L)).thenThrow(new ResourceNotFoundException("Entreprise", 99L));

        mockMvc.perform(get("/api/entreprises/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Entreprise introuvable (id = 99)"))
                .andExpect(jsonPath("$.path").value("/api/entreprises/99"));
    }

    @Test
    void creer_valide_renvoie201EtLocation() throws Exception {
        when(entrepriseService.create(any(EntrepriseRequest.class))).thenReturn(novatech);

        mockMvc.perform(post("/api/entreprises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"NovaTech","ville":"Sfax","email":"contact@novatech.tn"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/entreprises/7")))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void creer_nomVide_renvoie400AvecErreurDeChamp() throws Exception {
        mockMvc.perform(post("/api/entreprises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","email":"pas-un-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nom").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        verify(entrepriseService, never()).create(any()); // le service n'est jamais appele
    }

    @Test
    void creer_nomDejaPris_renvoie409() throws Exception {
        when(entrepriseService.create(any(EntrepriseRequest.class)))
                .thenThrow(new BusinessException("Une entreprise porte deja ce nom"));

        mockMvc.perform(post("/api/entreprises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"NovaTech"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Une entreprise porte deja ce nom"));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/entreprises/7"))
                .andExpect(status().isNoContent());

        verify(entrepriseService).delete(7L);
    }

    @Test
    void idNonNumerique_renvoie400() throws Exception {
        mockMvc.perform(get("/api/entreprises/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void stages_entrepriseExistante_renvoieLaListe() throws Exception {
        when(entrepriseService.findById(7L)).thenReturn(novatech);
        when(stageService.findByEntreprise(7L)).thenReturn(List.of());

        mockMvc.perform(get("/api/entreprises/7/stages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
