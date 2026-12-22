package tn.iit.gestionstages.web.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.LivrableService;

import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Teste uniquement la couche REST : le service est un mock, aucune base de donnees. */
@WebMvcTest(LivrableRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class LivrableRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LivrableService livrableService;

    @Test
    void lister_renvoieUneListe() throws Exception {
        when(livrableService.findByStage(11L)).thenReturn(List.of());

        mockMvc.perform(get("/api/stages/11/livrables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void lister_stageInexistant_renvoie404() throws Exception {
        when(livrableService.findByStage(99L)).thenThrow(new ResourceNotFoundException("Stage", 99L));

        mockMvc.perform(get("/api/stages/99/livrables"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_valide_renvoie201() throws Exception {
        when(livrableService.deposer(eq(11L), eq(5L), any(LivrableRequest.class)))
                .thenReturn(new LivrableResponse(41L, "Rapport", null, "https://github.com/iit/rapport", null, 11L));

        mockMvc.perform(post("/api/stages/11/livrables").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Rapport","lien":"https://github.com/iit/rapport"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/stages/11/livrables")));
    }

    @Test
    void creer_invalide_renvoie400() throws Exception {
        mockMvc.perform(post("/api/stages/11/livrables").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Rapport","lien":"pas-un-lien"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.lien").exists());

        verify(livrableService, never()).deposer(any(), any(), any());
    }

    @Test
    void creer_acteurRefuse_renvoie409() throws Exception {
        when(livrableService.deposer(eq(11L), eq(5L), any(LivrableRequest.class)))
                .thenThrow(new BusinessException("Action non autorisee"));

        mockMvc.perform(post("/api/stages/11/livrables").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Rapport","lien":"https://github.com/iit/rapport"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void modifier_renvoie200() throws Exception {
        when(livrableService.update(eq(41L), eq(5L), any(LivrableRequest.class)))
                .thenReturn(new LivrableResponse(41L, "Rapport", null, "https://github.com/iit/rapport", null, 11L));

        mockMvc.perform(put("/api/livrables/41").param("etudiantId", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre":"Rapport","lien":"https://github.com/iit/rapport"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Rapport"));
    }

    @Test
    void supprimer_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/livrables/41").param("etudiantId", "5"))
                .andExpect(status().isNoContent());

        verify(livrableService).delete(41L, 5L);
    }
}
