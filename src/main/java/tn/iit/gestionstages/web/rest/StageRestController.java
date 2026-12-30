package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.StatistiquesResponse;
import tn.iit.gestionstages.dto.StatutStageRequest;
import tn.iit.gestionstages.service.StageService;

import java.net.URI;
import java.util.List;

/**
 * API REST des stages. Voir CONTRAT.md, section 6 "Stages".
 * Regle d'or : on ne depend que des interfaces service.*, des DTO et des enums.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api/stages")
public class StageRestController {

    private final StageService stageService;

    public StageRestController(StageService stageService) {
        this.stageService = stageService;
    }

    /** GET /api/stages?statut= -> tous les stages, ou ceux du statut demande. 400 si statut inconnu. */
    @GetMapping
    public List<StageResponse> lister(@RequestParam(required = false) StatutStage statut) {
        return stageService.findAll(statut);
    }

    /** GET /api/stages/statistiques -> chiffres du tableau de bord. */
    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return stageService.getStatistiques();
    }

    /** GET /api/stages/{id} -> 200, ou 404 si l'id n'existe pas. */
    @GetMapping("/{id}")
    public StageResponse trouver(@PathVariable Long id) {
        return stageService.findById(id);
    }

    /** POST /api/stages -> 201 + en-tete Location. Le stage est cree EN_ATTENTE. */
    @PostMapping
    public ResponseEntity<StageResponse> creer(@Valid @RequestBody StageRequest requete) {
        StageResponse cree = stageService.create(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    /** PUT /api/stages/{id} -> 200 avec le stage modifie. */
    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable Long id, @Valid @RequestBody StageRequest requete) {
        return stageService.update(id, requete);
    }

    /** PATCH /api/stages/{id}/statut -> change le statut. 409 si la transition est interdite. */
    @PatchMapping("/{id}/statut")
    public StageResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutStageRequest requete) {
        return stageService.changerStatut(id, requete.statut());
    }

    /** DELETE /api/stages/{id} -> 204. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        stageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
