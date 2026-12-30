package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.iit.gestionstages.dto.AffectationRequest;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

import java.net.URI;
import java.util.List;

/**
 * API REST des etudiants. Voir CONTRAT.md, section 6 "Etudiants".
 * Regle d'or : on ne depend que des interfaces service.* et des DTO.
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
@RequestMapping("/api/etudiants")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final StageService stageService;

    public EtudiantRestController(EtudiantService etudiantService, StageService stageService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
    }

    /** GET /api/etudiants -> tous les etudiants. */
    @GetMapping
    public List<EtudiantResponse> lister() {
        return etudiantService.findAll();
    }

    /**
     * GET /api/etudiants/sans-encadrant -> etudiants sans enseignant encadrant.
     * Spring choisit toujours l'URL "litterale" avant "/{id}", il n'y a donc pas de conflit.
     */
    @GetMapping("/sans-encadrant")
    public List<EtudiantResponse> sansEncadrant() {
        return etudiantService.findSansEncadrant();
    }

    /** GET /api/etudiants/{id} -> 200, ou 404 si l'id n'existe pas. */
    @GetMapping("/{id}")
    public EtudiantResponse trouver(@PathVariable Long id) {
        return etudiantService.findById(id);
    }

    /** POST /api/etudiants -> 201 + en-tete Location. 409 si matricule ou email deja pris. */
    @PostMapping
    public ResponseEntity<EtudiantResponse> creer(@Valid @RequestBody EtudiantRequest requete) {
        EtudiantResponse cree = etudiantService.create(requete);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(location).body(cree);
    }

    /** PUT /api/etudiants/{id} -> 200 avec l'etudiant modifie. */
    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest requete) {
        return etudiantService.update(id, requete);
    }

    /** DELETE /api/etudiants/{id} -> 204. 409 si l'etudiant a deja un stage. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        etudiantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** PUT /api/etudiants/{id}/encadrant -> affecte (ou remplace) l'enseignant encadrant. */
    @PutMapping("/{id}/encadrant")
    public EtudiantResponse affecterEncadrant(@PathVariable Long id, @Valid @RequestBody AffectationRequest requete) {
        return etudiantService.affecterEncadrant(id, requete.enseignantId());
    }

    /** DELETE /api/etudiants/{id}/encadrant -> retire l'encadrant et renvoie l'etudiant mis a jour (200). */
    @DeleteMapping("/{id}/encadrant")
    public EtudiantResponse retirerEncadrant(@PathVariable Long id) {
        return etudiantService.retirerEncadrant(id);
    }

    /** GET /api/etudiants/{id}/stage -> le stage de l'etudiant. 404 si l'etudiant ou son stage n'existe pas. */
    @GetMapping("/{id}/stage")
    public StageResponse stage(@PathVariable Long id) {
        etudiantService.findById(id); // 404 "Etudiant introuvable" si l'etudiant n'existe pas
        return stageService.findByEtudiant(id);
    }
}
