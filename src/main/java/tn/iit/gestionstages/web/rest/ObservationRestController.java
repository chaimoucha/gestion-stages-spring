package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.service.ObservationService;

import java.net.URI;
import java.util.List;

/** API REST des observations de l'encadrant. Voir CONTRAT.md, section 6 "Suivi d'un stage". */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api")
public class ObservationRestController {

    private final ObservationService observationService;

    public ObservationRestController(ObservationService observationService) {
        this.observationService = observationService;
    }

    /** GET /api/stages/{stageId}/observations -> les plus recents d'abord. */
    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationResponse> lister(@PathVariable Long stageId) {
        return observationService.findByStage(stageId);
    }

    /** POST /api/stages/{stageId}/observations?enseignantId= -> 201. */
    @PostMapping("/stages/{stageId}/observations")
    public ResponseEntity<ObservationResponse> ajouter(@PathVariable Long stageId,
            @RequestParam Long enseignantId,
            @Valid @RequestBody ObservationRequest requete) {
        ObservationResponse cree = observationService.ajouter(stageId, enseignantId, requete);
        // Pas de GET par id dans le contrat : Location pointe vers la liste du stage.
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/stages/{stageId}/observations")
                .buildAndExpand(stageId)
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    /** DELETE /api/observations/{id}?enseignantId= -> 204. */
    @DeleteMapping("/observations/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam Long enseignantId) {
        observationService.delete(id, enseignantId);
        return ResponseEntity.noContent().build();
    }
}
