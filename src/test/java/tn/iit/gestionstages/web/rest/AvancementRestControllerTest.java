package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.AvancementService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(AvancementRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class AvancementRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvancementService avancementService;

    @Test
    void lister_renvoieUneListe() throws Exception {
        when(avancementService.findByStage(11L)).thenReturn(List.of());

        mockMvc.perform(get("/api/stages/11/avancements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void lister_stageInexistant_renvoie404() throws Exception {
        when(avancementService.findByStage(99L)).thenThrow(new ResourceNotFoundException("Stage", 99L));

        mockMvc.perform(get("/api/stages/99/avancements"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_valide_renvoie201() throws Exception {
        when(avancementService.declarer(eq(11L), eq(5L), any(AvancementRequest.class)))
                .thenReturn(new AvancementResponse(41L, null, "Analyse terminee", 40, 11L, null, null));

        mockMvc.perform(post("/api/stages/11/avancements").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Analyse terminee","pourcentage":40}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/stages/11/avancements")));
    }

    @Test
    void creer_invalide_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/avancements").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"x","pourcentage":150}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.pourcentage").exists());

        verify(avancementService, never()).declarer(any(), any(), any());
    }

    @Test
    void creer_acteurRefuse_renvoie409() throws Exception {
        when(avancementService.declarer(eq(11L), eq(5L), any(AvancementRequest.class)))
                .thenThrow(new BusinessException("Action non autorisee"));

        mockMvc.perform(post("/api/stages/11/avancements").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Analyse terminee","pourcentage":40}
                                """))
                .andExpect(status().isConflict());
    }
}
