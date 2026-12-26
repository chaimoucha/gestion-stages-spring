package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.enums.StatutEtape;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EtapeProgressionService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(EtapeRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class EtapeRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EtapeProgressionService etapeService;

    private final EtapeResponse etape = new EtapeResponse(
            21L, "Analyse", null, 1, null, StatutEtape.A_FAIRE, null, null, 11L);

    @Test
    void lister_renvoieLesEtapesDuStage() throws Exception {
        when(etapeService.findByStage(11L)).thenReturn(List.of(etape));

        mockMvc.perform(get("/api/stages/11/etapes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titre").value("Analyse"));
    }

    @Test
    void lister_stageInexistant_renvoie404() throws Exception {
        when(etapeService.findByStage(99L)).thenThrow(new ResourceNotFoundException("Stage", 99L));

        mockMvc.perform(get("/api/stages/99/etapes"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_renvoie201EtLocation() throws Exception {
        when(etapeService.create(eq(11L), any(EtapeRequest.class))).thenReturn(etape);

        mockMvc.perform(post("/api/stages/11/etapes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Analyse","ordre":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/etapes/21")));
    }

    @Test
    void creer_titreVideEtOrdreZero_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/etapes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"","ordre":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.titre").exists())
                .andExpect(jsonPath("$.fieldErrors.ordre").exists());

        verify(etapeService, never()).create(any(), any());
    }

    @Test
    void modifier_etapeValidee_renvoie409() throws Exception {
        when(etapeService.update(eq(21L), any(EtapeRequest.class)))
                .thenThrow(new BusinessException("Etape deja validee"));

        mockMvc.perform(put("/api/etapes/21")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Analyse","ordre":1}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/etapes/21"))
                .andExpect(status().isNoContent());

        verify(etapeService).delete(21L);
    }

    @Test
    void soumettre_transmetLEtudiant() throws Exception {
        when(etapeService.soumettre(21L, 5L)).thenReturn(etape);

        mockMvc.perform(post("/api/etapes/21/soumission").param("etudiantId", "5"))
                .andExpect(status().isOk());

        verify(etapeService).soumettre(21L, 5L);
    }

    @Test
    void soumettre_sansEtudiantId_renvoie400() throws Exception {
        mockMvc.perform(post("/api/etapes/21/soumission"))
                .andExpect(status().isBadRequest());

        verify(etapeService, never()).soumettre(any(), any());
    }

    @Test
    void valider_transmetLaDecision() throws Exception {
        when(etapeService.valider(eq(21L), eq(3L), any(ValidationEtapeRequest.class))).thenReturn(etape);

        mockMvc.perform(post("/api/etapes/21/validation").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"validee":true,"commentaire":"Tres bien"}
                                """))
                .andExpect(status().isOk());

        verify(etapeService).valider(21L, 3L, new ValidationEtapeRequest(true, "Tres bien"));
    }

    @Test
    void valider_pasLEncadrant_renvoie409() throws Exception {
        when(etapeService.valider(eq(21L), eq(4L), any(ValidationEtapeRequest.class)))
                .thenThrow(new BusinessException("Vous n'etes pas l'encadrant de ce stage"));

        mockMvc.perform(post("/api/etapes/21/validation").param("enseignantId", "4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"validee":false}
                                """))
                .andExpect(status().isConflict());
    }
}
