package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.ReunionSuiviService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : les services sont des mocks, aucune base de donnees. */
@WebMvcTest(EnseignantRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnseignantRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnseignantService enseignantService;

    @MockitoBean
    private StageService stageService;

    @MockitoBean
    private ReunionSuiviService reunionService;

    private final EnseignantResponse amel = new EnseignantResponse(
            3L, "Trabelsi", "Amel", "amel@iit.tn", "Maitre assistant", "Informatique", 2);

    private static final String CORPS_VALIDE = """
            {"nom":"Trabelsi","prenom":"Amel","email":"amel@iit.tn"}
            """;

    @Test
    void lister_renvoieLaListe() throws Exception {
        when(enseignantService.findAll()).thenReturn(List.of(amel));

        mockMvc.perform(get("/api/enseignants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Trabelsi"));
    }

    @Test
    void trouver_idInexistant_renvoie404() throws Exception {
        when(enseignantService.findById(99L)).thenThrow(new ResourceNotFoundException("Enseignant", 99L));

        mockMvc.perform(get("/api/enseignants/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/enseignants/99"));
    }

    @Test
    void creer_valide_renvoie201EtLocation() throws Exception {
        when(enseignantService.create(any(EnseignantRequest.class))).thenReturn(amel);

        mockMvc.perform(post("/api/enseignants")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/enseignants/3")));
    }

    @Test
    void creer_champsInvalides_renvoie400() throws Exception {
        mockMvc.perform(post("/api/enseignants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","prenom":"Amel","email":"pas-un-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nom").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        verify(enseignantService, never()).create(any());
    }

    @Test
    void creer_emailDejaPris_renvoie409() throws Exception {
        when(enseignantService.create(any(EnseignantRequest.class)))
                .thenThrow(new BusinessException("Cet email existe deja"));

        mockMvc.perform(post("/api/enseignants")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isConflict());
    }

    @Test
    void modifier_renvoie200() throws Exception {
        when(enseignantService.update(eq(3L), any(EnseignantRequest.class))).thenReturn(amel);

        mockMvc.perform(put("/api/enseignants/3")
                        .contentType(MediaType.APPLICATION_JSON).content(CORPS_VALIDE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/enseignants/3"))
                .andExpect(status().isNoContent());

        verify(enseignantService).delete(3L);
    }

    @Test
    void etudiants_renvoieLaListe() throws Exception {
        when(enseignantService.findById(3L)).thenReturn(amel);
        when(enseignantService.findEtudiantsAffectes(3L)).thenReturn(List.of());

        mockMvc.perform(get("/api/enseignants/3/etudiants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void stages_renvoieLaListe() throws Exception {
        when(enseignantService.findById(3L)).thenReturn(amel);
        when(stageService.findByEncadrant(3L)).thenReturn(List.of());

        mockMvc.perform(get("/api/enseignants/3/stages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void prochainesReunions_renvoieLaListe() throws Exception {
        when(enseignantService.findById(3L)).thenReturn(amel);
        when(reunionService.findProchainesParEnseignant(3L)).thenReturn(List.of());

        mockMvc.perform(get("/api/enseignants/3/reunions/prochaines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void stages_enseignantInexistant_renvoie404() throws Exception {
        when(enseignantService.findById(99L)).thenThrow(new ResourceNotFoundException("Enseignant", 99L));

        mockMvc.perform(get("/api/enseignants/99/stages"))
                .andExpect(status().isNotFound());

        verify(stageService, never()).findByEncadrant(any());
    }
}
