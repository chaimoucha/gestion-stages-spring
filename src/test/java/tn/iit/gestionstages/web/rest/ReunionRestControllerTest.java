package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.domain.enums.StatutReunion;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.ReunionSuiviService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(ReunionRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReunionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReunionSuiviService reunionService;

    private final ReunionResponse reunion = new ReunionResponse(
            31L, LocalDateTime.of(2027, 3, 1, 10, 0), "Salle B2", "Point d'etape", null,
            StatutReunion.PLANIFIEE, 11L, "Sami Ben Ali");

    private static final String CORPS_VALIDE = """
            {"dateHeure":"2027-03-01T10:00:00","lieu":"Salle B2"}
            """;

    @Test
    void lister_renvoieLesReunionsDuStage() throws Exception {
        when(reunionService.findByStage(11L)).thenReturn(List.of(reunion));

        mockMvc.perform(get("/api/stages/11/reunions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lieu").value("Salle B2"));
    }

    @Test
    void planifier_renvoie201EtLocation() throws Exception {
        when(reunionService.planifier(eq(11L), eq(3L), any(ReunionRequest.class))).thenReturn(reunion);

        mockMvc.perform(post("/api/stages/11/reunions").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/stages/11/reunions")))
                .andExpect(jsonPath("$.id").value(31));
    }

    @Test
    void planifier_sansDate_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/reunions").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.dateHeure").exists());

        verify(reunionService, never()).planifier(any(), any(), any());
    }

    @Test
    void planifier_sansEnseignantId_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/reunions")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isBadRequest());
    }

    @Test
    void modifier_renvoie200() throws Exception {
        when(reunionService.update(eq(31L), eq(3L), any(ReunionRequest.class))).thenReturn(reunion);

        mockMvc.perform(put("/api/reunions/31").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isOk());
    }

    @Test
    void compteRendu_transmetLeTexte() throws Exception {
        when(reunionService.enregistrerCompteRendu(eq(31L), eq(3L), any(CompteRenduRequest.class)))
                .thenReturn(reunion);

        mockMvc.perform(patch("/api/reunions/31/compte-rendu").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"compteRendu":"Avancement conforme"}
                                """))
                .andExpect(status().isOk());

        verify(reunionService).enregistrerCompteRendu(31L, 3L, new CompteRenduRequest("Avancement conforme"));
    }

    @Test
    void compteRendu_vide_renvoie400() throws Exception {
        mockMvc.perform(patch("/api/reunions/31/compte-rendu").param("enseignantId", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"compteRendu":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void annuler_reunionEffectuee_renvoie409() throws Exception {
        when(reunionService.annuler(31L, 3L)).thenThrow(new BusinessException("Reunion deja effectuee"));

        mockMvc.perform(patch("/api/reunions/31/annulation").param("enseignantId", "3"))
                .andExpect(status().isConflict());
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/reunions/31").param("enseignantId", "3"))
                .andExpect(status().isNoContent());

        verify(reunionService).delete(31L, 3L);
    }
}
