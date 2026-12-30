package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.service.EtapeProgressionService;

import java.net.URI;
import java.util.List;

/**
 * API REST des etapes de progression. Voir CONTRAT.md, section 6 "Suivi d'un stage".
 * Les URL commencent soit par /api/stages/{stageId}/etapes, soit par /api/etapes/{id},
 * d'ou le prefixe commun "/api".
 * L'acteur est passe en parametre (etudiantId / enseignantId), voir CONTRAT.md section 5.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api")
public class EtapeRestController {

    private final EtapeProgressionService etapeService;

    public EtapeRestController(EtapeProgressionService etapeService) {
        this.etapeService = etapeService;
    }

    /** GET /api/stages/{stageId}/etapes -> les etapes du stage, triees par ordre. */
    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeResponse> lister(@PathVariable Long stageId) {
        return etapeService.findByStage(stageId);
    }

    /** POST /api/stages/{stageId}/etapes -> 201. 409 si une etape a deja cet ordre. */
    @PostMapping("/stages/{stageId}/etapes")
    public ResponseEntity<EtapeResponse> creer(@PathVariable Long stageId,
                                               @Valid @RequestBody EtapeRequest requete) {
        EtapeResponse creee = etapeService.create(stageId, requete);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/etapes/{id}")
                .buildAndExpand(creee.id())
                .toUri();
        return ResponseEntity.created(location).body(creee);
    }

    /** PUT /api/etapes/{id} -> 200. 409 si l'etape est deja validee. */
    @PutMapping("/etapes/{id}")
    public EtapeResponse modifier(@PathVariable Long id, @Valid @RequestBody EtapeRequest requete) {
        return etapeService.update(id, requete);
    }

    /** DELETE /api/etapes/{id} -> 204. 409 si l'etape est deja validee. */
    @DeleteMapping("/etapes/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        etapeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/etapes/{id}/soumission?etudiantId= -> l'etudiant declare l'etape terminee. */
    @PostMapping("/etapes/{id}/soumission")
    public EtapeResponse soumettre(@PathVariable Long id, @RequestParam Long etudiantId) {
        return etapeService.soumettre(id, etudiantId);
    }

    /** POST /api/etapes/{id}/validation?enseignantId= -> l'encadrant valide ou rejette. */
    @PostMapping("/etapes/{id}/validation")
    public EtapeResponse valider(@PathVariable Long id,
                                 @RequestParam Long enseignantId,
                                 @Valid @RequestBody ValidationEtapeRequest requete) {
        return etapeService.valider(id, enseignantId, requete);
    }
}
