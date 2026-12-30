package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.service.LivrableService;

import java.net.URI;
import java.util.List;

/** API REST des livrables deposes par l'etudiant. Voir CONTRAT.md, section 6 "Suivi d'un stage". */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api")
public class LivrableRestController {

    private final LivrableService livrableService;

    public LivrableRestController(LivrableService livrableService) {
        this.livrableService = livrableService;
    }

    /** GET /api/stages/{stageId}/livrables -> les plus recents d'abord. */
    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableResponse> lister(@PathVariable Long stageId) {
        return livrableService.findByStage(stageId);
    }

    /** POST /api/stages/{stageId}/livrables?etudiantId= -> 201. */
    @PostMapping("/stages/{stageId}/livrables")
    public ResponseEntity<LivrableResponse> deposer(@PathVariable Long stageId,
            @RequestParam Long etudiantId,
            @Valid @RequestBody LivrableRequest requete) {
        LivrableResponse cree = livrableService.deposer(stageId, etudiantId, requete);
        // Pas de GET par id dans le contrat : Location pointe vers la liste du stage.
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/stages/{stageId}/livrables")
                .buildAndExpand(stageId)
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    /** PUT /api/livrables/{id}?etudiantId= -> 200. */
    @PutMapping("/livrables/{id}")
    public LivrableResponse modifier(@PathVariable Long id,
            @RequestParam Long etudiantId,
            @Valid @RequestBody LivrableRequest requete) {
        return livrableService.update(id, etudiantId, requete);
    }

    /** DELETE /api/livrables/{id}?etudiantId= -> 204. */
    @DeleteMapping("/livrables/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam Long etudiantId) {
        livrableService.delete(id, etudiantId);
        return ResponseEntity.noContent().build();
    }
}
