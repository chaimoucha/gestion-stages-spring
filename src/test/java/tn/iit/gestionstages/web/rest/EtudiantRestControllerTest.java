package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : les services sont des mocks, aucune base de donnees. */
@WebMvcTest(EtudiantRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class EtudiantRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EtudiantService etudiantService;

    @MockitoBean
    private StageService stageService;

    private final EtudiantResponse sami = new EtudiantResponse(
            5L, "E2026-001", "Ben Ali", "Sami", "sami@iit.tn", "Informatique", "3eme annee", null, null, null);

    @Test
    void lister_renvoieLaListe() throws Exception {
        when(etudiantService.findAll()).thenReturn(List.of(sami));

        mockMvc.perform(get("/api/etudiants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matricule").value("E2026-001"));
    }

    @Test
    void sansEncadrant_neSeConfondPasAvecUnId() throws Exception {
        when(etudiantService.findSansEncadrant()).thenReturn(List.of(sami));

        mockMvc.perform(get("/api/etudiants/sans-encadrant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));

        verify(etudiantService, never()).findById(any());
    }

    @Test
    void trouver_idInexistant_renvoie404() throws Exception {
        when(etudiantService.findById(99L)).thenThrow(new ResourceNotFoundException("Etudiant", 99L));

        mockMvc.perform(get("/api/etudiants/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/etudiants/99"));
    }

    @Test
    void creer_valide_renvoie201EtLocation() throws Exception {
        when(etudiantService.create(any(EtudiantRequest.class))).thenReturn(sami);

        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricule":"E2026-001","nom":"Ben Ali","prenom":"Sami","email":"sami@iit.tn"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/etudiants/5")))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void creer_champsInvalides_renvoie400AvecErreursDeChamps() throws Exception {
        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricule":"","nom":"Ben Ali","prenom":"Sami","email":"pas-un-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.matricule").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        verify(etudiantService, never()).create(any());
    }

    @Test
    void creer_matriculeDejaPris_renvoie409() throws Exception {
        when(etudiantService.create(any(EtudiantRequest.class)))
                .thenThrow(new BusinessException("Ce matricule existe deja"));

        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricule":"E2026-001","nom":"Ben Ali","prenom":"Sami","email":"sami@iit.tn"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ce matricule existe deja"));
    }

    @Test
    void modifier_renvoie200() throws Exception {
        when(etudiantService.update(eq(5L), any(EtudiantRequest.class))).thenReturn(sami);

        mockMvc.perform(put("/api/etudiants/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"matricule":"E2026-001","nom":"Ben Ali","prenom":"Sami","email":"sami@iit.tn"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Ben Ali"));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/etudiants/5"))
                .andExpect(status().isNoContent());

        verify(etudiantService).delete(5L);
    }

    @Test
    void supprimer_etudiantAvecStage_renvoie409() throws Exception {
        doThrow(new BusinessException("L'etudiant a deja un stage")).when(etudiantService).delete(5L);

        mockMvc.perform(delete("/api/etudiants/5"))
                .andExpect(status().isConflict());
    }

    @Test
    void affecterEncadrant_renvoieLEtudiantMisAJour() throws Exception {
        EtudiantResponse encadre = new EtudiantResponse(
                5L, "E2026-001", "Ben Ali", "Sami", "sami@iit.tn", "Informatique", "3eme annee", 3L, "Dr Trabelsi", null);
        when(etudiantService.affecterEncadrant(5L, 3L)).thenReturn(encadre);

        mockMvc.perform(put("/api/etudiants/5/encadrant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enseignantId":3}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encadrantId").value(3));
    }

    @Test
    void affecterEncadrant_sansEnseignantId_renvoie400() throws Exception {
        mockMvc.perform(put("/api/etudiants/5/encadrant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.enseignantId").exists());

        verify(etudiantService, never()).affecterEncadrant(any(), any());
    }

    @Test
    void retirerEncadrant_renvoie200() throws Exception {
        when(etudiantService.retirerEncadrant(5L)).thenReturn(sami);

        mockMvc.perform(delete("/api/etudiants/5/encadrant"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encadrantId").doesNotExist());
    }

    @Test
    void stage_renvoieLeStageDeLEtudiant() throws Exception {
        StageResponse stage = new StageResponse(
                11L, "Application mobile", null, null, null, null, null, 5L, "Sami Ben Ali", 2L, "Telnet", null, null, 40);
        when(etudiantService.findById(5L)).thenReturn(sami);
        when(stageService.findByEtudiant(5L)).thenReturn(stage);

        mockMvc.perform(get("/api/etudiants/5/stage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Application mobile"))
                .andExpect(jsonPath("$.pourcentageAvancement").value(40));
    }

    @Test
    void stage_etudiantSansStage_renvoie404() throws Exception {
        when(etudiantService.findById(5L)).thenReturn(sami);
        when(stageService.findByEtudiant(5L)).thenThrow(new ResourceNotFoundException("Stage de l'etudiant", 5L));

        mockMvc.perform(get("/api/etudiants/5/stage"))
                .andExpect(status().isNotFound());
    }
}
