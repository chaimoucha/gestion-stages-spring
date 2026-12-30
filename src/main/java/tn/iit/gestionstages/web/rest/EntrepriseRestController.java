package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.StageService;

import java.net.URI;
import java.util.List;

/**
 * API REST des entreprises d'accueil. Voir CONTRAT.md, section 6 "Entreprises".
 * Regle d'or : on ne depend que des interfaces service.* et des DTO.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    // Injection par constructeur : Spring fournit l'implementation de chaque interface.
    public EntrepriseRestController(EntrepriseService entrepriseService, StageService stageService) {
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
    }

    /** GET /api/entreprises?nom=  -> toutes les entreprises, ou celles dont le nom contient "nom". */
    @GetMapping
    public List<EntrepriseResponse> rechercher(@RequestParam(required = false) String nom) {
        return entrepriseService.search(nom);
    }

    /** GET /api/entreprises/{id} -> 200, ou 404 si l'id n'existe pas. */
    @GetMapping("/{id}")
    public EntrepriseResponse trouver(@PathVariable Long id) {
        return entrepriseService.findById(id);
    }

    /** POST /api/entreprises -> 201 + en-tete Location vers la nouvelle entreprise. */
    @PostMapping
    public ResponseEntity<EntrepriseResponse> creer(@Valid @RequestBody EntrepriseRequest requete) {
        EntrepriseResponse creee = entrepriseService.create(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creee.id())
                .toUri();
        return ResponseEntity.created(location).body(creee);
    }

    /** PUT /api/entreprises/{id} -> 200 avec l'entreprise modifiee. */
    @PutMapping("/{id}")
    public EntrepriseResponse modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest requete) {
        return entrepriseService.update(id, requete);
    }

    /** DELETE /api/entreprises/{id} -> 204 (pas de corps). 409 si des stages y sont rattaches. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entrepriseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/entreprises/{id}/stages -> les stages accueillis par cette entreprise. */
    @GetMapping("/{id}/stages")
    public List<StageResponse> stages(@PathVariable Long id) {
        entrepriseService.findById(id); // leve ResourceNotFoundException (404) si l'entreprise n'existe pas
        return stageService.findByEntreprise(id);
    }
}
