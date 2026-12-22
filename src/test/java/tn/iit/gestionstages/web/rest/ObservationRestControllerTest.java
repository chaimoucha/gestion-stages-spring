package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.enums.TypeObservation;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.ObservationService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(ObservationRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class ObservationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ObservationService observationService;

    @Test
    void lister_renvoieUneListe() throws Exception {
        when(observationService.findByStage(11L)).thenReturn(List.of());

        mockMvc.perform(get("/api/stages/11/observations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void lister_stageInexistant_renvoie404() throws Exception {
        when(observationService.findByStage(99L)).thenThrow(new ResourceNotFoundException("Stage", 99L));

        mockMvc.perform(get("/api/stages/99/observations"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_valide_renvoie201() throws Exception {
        when(observationService.ajouter(eq(11L), eq(5L), any(ObservationRequest.class)))
                .thenReturn(new ObservationResponse(41L, "Bon travail", TypeObservation.OBSERVATION, null, 11L, 5L, "Amel Trabelsi"));

        mockMvc.perform(post("/api/stages/11/observations").param("enseignantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contenu":"Bon travail","type":"OBSERVATION"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/stages/11/observations")));
    }

    @Test
    void creer_invalide_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/observations").param("enseignantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contenu":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.contenu").exists());

        verify(observationService, never()).ajouter(any(), any(), any());
    }

    @Test
    void creer_acteurRefuse_renvoie409() throws Exception {
        when(observationService.ajouter(eq(11L), eq(5L), any(ObservationRequest.class)))
                .thenThrow(new BusinessException("Action non autorisee"));

        mockMvc.perform(post("/api/stages/11/observations").param("enseignantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contenu":"Bon travail","type":"OBSERVATION"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/observations/41").param("enseignantId", "5"))
                .andExpect(status().isNoContent());

        verify(observationService).delete(41L, 5L);
    }
}
