package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.service.AvancementService;

import java.net.URI;
import java.util.List;

/** API REST des declarations d'avancement de l'etudiant. Voir CONTRAT.md, section 6 "Suivi d'un stage". */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api")
public class AvancementRestController {

    private final AvancementService avancementService;

    public AvancementRestController(AvancementService avancementService) {
        this.avancementService = avancementService;
    }

    /** GET /api/stages/{stageId}/avancements -> les plus recents d'abord. */
    @GetMapping("/stages/{stageId}/avancements")
    public List<AvancementResponse> lister(@PathVariable Long stageId) {
        return avancementService.findByStage(stageId);
    }

    /** POST /api/stages/{stageId}/avancements?etudiantId= -> 201. */
    @PostMapping("/stages/{stageId}/avancements")
    public ResponseEntity<AvancementResponse> declarer(@PathVariable Long stageId,
            @RequestParam Long etudiantId,
            @Valid @RequestBody AvancementRequest requete) {
        AvancementResponse cree = avancementService.declarer(stageId, etudiantId, requete);
        // Pas de GET par id dans le contrat : Location pointe vers la liste du stage.
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/stages/{stageId}/avancements")
                .buildAndExpand(stageId)
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }
}
