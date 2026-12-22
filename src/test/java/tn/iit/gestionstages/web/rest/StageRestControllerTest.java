package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.StatistiquesResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(StageRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class StageRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StageService stageService;

    private final StageResponse stage = new StageResponse(
            11L, "Application mobile", null, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), null,
            StatutStage.EN_ATTENTE, 5L, "Sami Ben Ali", 2L, "Telnet", null, null, 0);

    private static final String CORPS_VALIDE = """
            {"sujet":"Application mobile","dateDebut":"2027-02-01","dateFin":"2027-06-30",
             "etudiantId":5,"entrepriseId":2}
            """;

    @Test
    void lister_sansFiltre_appelleLeServiceAvecNull() throws Exception {
        when(stageService.findAll(null)).thenReturn(List.of(stage));

        mockMvc.perform(get("/api/stages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sujet").value("Application mobile"))
                .andExpect(jsonPath("$[0].dateDebut").value("2027-02-01"));
    }

    @Test
    void lister_avecStatut_filtre() throws Exception {
        when(stageService.findAll(StatutStage.EN_COURS)).thenReturn(List.of());

        mockMvc.perform(get("/api/stages").param("statut", "EN_COURS"))
                .andExpect(status().isOk());

        verify(stageService).findAll(StatutStage.EN_COURS);
    }

    @Test
    void lister_statutInconnu_renvoie400() throws Exception {
        mockMvc.perform(get("/api/stages").param("statut", "BIDON"))
                .andExpect(status().isBadRequest());

        verify(stageService, never()).findAll(any());
    }

    @Test
    void statistiques_neSeConfondPasAvecUnId() throws Exception {
        when(stageService.getStatistiques()).thenReturn(new StatistiquesResponse(
                3, 4, 2, 3, Map.of(StatutStage.EN_COURS, 1L), Map.of("Telnet", 2L), 1, 1, 42.5));

        mockMvc.perform(get("/api/stages/statistiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStages").value(3))
                .andExpect(jsonPath("$.stagesParStatut.EN_COURS").value(1));
    }

    @Test
    void trouver_idInexistant_renvoie404() throws Exception {
        when(stageService.findById(99L)).thenThrow(new ResourceNotFoundException("Stage", 99L));

        mockMvc.perform(get("/api/stages/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_valide_renvoie201EtLocation() throws Exception {
        when(stageService.create(any(StageRequest.class))).thenReturn(stage);

        mockMvc.perform(post("/api/stages")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/stages/11")));
    }

    @Test
    void creer_champsManquants_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.sujet").exists())
                .andExpect(jsonPath("$.fieldErrors.dateDebut").exists())
                .andExpect(jsonPath("$.fieldErrors.etudiantId").exists());

        verify(stageService, never()).create(any());
    }

    @Test
    void modifier_renvoie200() throws Exception {
        when(stageService.update(eq(11L), any(StageRequest.class))).thenReturn(stage);

        mockMvc.perform(put("/api/stages/11")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11));
    }

    @Test
    void changerStatut_renvoie200() throws Exception {
        when(stageService.changerStatut(11L, StatutStage.EN_COURS)).thenReturn(stage);

        mockMvc.perform(patch("/api/stages/11/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"statut":"EN_COURS"}
                                """))
                .andExpect(status().isOk());

        verify(stageService).changerStatut(11L, StatutStage.EN_COURS);
    }

    @Test
    void changerStatut_transitionInterdite_renvoie409() throws Exception {
        when(stageService.changerStatut(11L, StatutStage.VALIDE))
                .thenThrow(new BusinessException("Transition interdite"));

        mockMvc.perform(patch("/api/stages/11/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"statut":"VALIDE"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Transition interdite"));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/stages/11"))
                .andExpect(status().isNoContent());

        verify(stageService).delete(11L);
    }
}
