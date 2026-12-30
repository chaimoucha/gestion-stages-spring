package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.ReunionSuiviService;
import tn.iit.gestionstages.service.StageService;

import java.net.URI;
import java.util.List;

/**
 * API REST des enseignants encadrants. Voir CONTRAT.md, section 6 "Enseignants".
 * Regle d'or : on ne depend que des interfaces service.* et des DTO.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api/enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionSuiviService reunionService;

    public EnseignantRestController(EnseignantService enseignantService,
                                    StageService stageService,
                                    ReunionSuiviService reunionService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
    }

    /** GET /api/enseignants -> tous les enseignants. */
    @GetMapping
    public List<EnseignantResponse> lister() {
        return enseignantService.findAll();
    }

    /** GET /api/enseignants/{id} -> 200, ou 404 si l'id n'existe pas. */
    @GetMapping("/{id}")
    public EnseignantResponse trouver(@PathVariable Long id) {
        return enseignantService.findById(id);
    }

    /** POST /api/enseignants -> 201 + en-tete Location. */
    @PostMapping
    public ResponseEntity<EnseignantResponse> creer(@Valid @RequestBody EnseignantRequest requete) {
        EnseignantResponse cree = enseignantService.create(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    /** PUT /api/enseignants/{id} -> 200 avec l'enseignant modifie. */
    @PutMapping("/{id}")
    public EnseignantResponse modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequest requete) {
        return enseignantService.update(id, requete);
    }

    /** DELETE /api/enseignants/{id} -> 204. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        enseignantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/enseignants/{id}/etudiants -> les etudiants encadres. */
    @GetMapping("/{id}/etudiants")
    public List<EtudiantResponse> etudiants(@PathVariable Long id) {
        enseignantService.findById(id); // 404 si l'enseignant n'existe pas
        return enseignantService.findEtudiantsAffectes(id);
    }

    /** GET /api/enseignants/{id}/stages -> les stages des etudiants encadres. */
    @GetMapping("/{id}/stages")
    public List<StageResponse> stages(@PathVariable Long id) {
        enseignantService.findById(id);
        return stageService.findByEncadrant(id);
    }

    /** GET /api/enseignants/{id}/reunions/prochaines -> les reunions a venir. */
    @GetMapping("/{id}/reunions/prochaines")
    public List<ReunionResponse> prochainesReunions(@PathVariable Long id) {
        enseignantService.findById(id);
        return reunionService.findProchainesParEnseignant(id);
    }
}
