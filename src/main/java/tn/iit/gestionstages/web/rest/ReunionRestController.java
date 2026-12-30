package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.service.ReunionSuiviService;

import java.net.URI;
import java.util.List;

/**
 * API REST des reunions de suivi. Voir CONTRAT.md, section 6 "Suivi d'un stage".
 * Chaque ecriture recoit enseignantId : le service verifie qu'il est bien l'encadrant.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api")
public class ReunionRestController {

    private final ReunionSuiviService reunionService;

    public ReunionRestController(ReunionSuiviService reunionService) {
        this.reunionService = reunionService;
    }

    /** GET /api/stages/{stageId}/reunions -> reunions du stage, plus recentes d'abord. */
    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionResponse> lister(@PathVariable Long stageId) {
        return reunionService.findByStage(stageId);
    }

    /** POST /api/stages/{stageId}/reunions?enseignantId= -> 201, reunion PLANIFIEE. */
    @PostMapping("/stages/{stageId}/reunions")
    public ResponseEntity<ReunionResponse> planifier(@PathVariable Long stageId,
                                                     @RequestParam Long enseignantId,
                                                     @Valid @RequestBody ReunionRequest requete) {
        ReunionResponse creee = reunionService.planifier(stageId, enseignantId, requete);
        // Pas de GET /api/reunions/{id} dans le contrat : Location pointe vers la liste du stage.
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/stages/{stageId}/reunions")
                .buildAndExpand(stageId)
                .toUri();
        return ResponseEntity.created(location).body(creee);
    }

    /** PUT /api/reunions/{id}?enseignantId= -> 200. 409 si la reunion n'est plus PLANIFIEE. */
    @PutMapping("/reunions/{id}")
    public ReunionResponse modifier(@PathVariable Long id,
                                    @RequestParam Long enseignantId,
                                    @Valid @RequestBody ReunionRequest requete) {
        return reunionService.update(id, enseignantId, requete);
    }

    /** PATCH /api/reunions/{id}/compte-rendu?enseignantId= -> la reunion passe EFFECTUEE. */
    @PatchMapping("/reunions/{id}/compte-rendu")
    public ReunionResponse compteRendu(@PathVariable Long id,
                                       @RequestParam Long enseignantId,
                                       @Valid @RequestBody CompteRenduRequest requete) {
        return reunionService.enregistrerCompteRendu(id, enseignantId, requete);
    }

    /** PATCH /api/reunions/{id}/annulation?enseignantId= -> 409 si deja EFFECTUEE. */
    @PatchMapping("/reunions/{id}/annulation")
    public ReunionResponse annuler(@PathVariable Long id, @RequestParam Long enseignantId) {
        return reunionService.annuler(id, enseignantId);
    }

    /** DELETE /api/reunions/{id}?enseignantId= -> 204. */
    @DeleteMapping("/reunions/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam Long enseignantId) {
        reunionService.delete(id, enseignantId);
        return ResponseEntity.noContent().build();
    }
}
