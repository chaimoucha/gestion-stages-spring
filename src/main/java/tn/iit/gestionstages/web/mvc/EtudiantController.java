package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtapeProgressionService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/etudiant/{etudiantId}")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final EtapeProgressionService etapeService;
    private final ObservationService observationService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;

    public EtudiantController(EtudiantService etudiantService, StageService stageService,
                              EtapeProgressionService etapeService, ObservationService observationService,
                              AvancementService avancementService, LivrableService livrableService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.observationService = observationService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
    }

    /* ---------- Outils ---------- */

    /** Le stage de l'étudiant, ou vide s'il n'en a pas encore. */
    private Optional<StageResponse> stageDe(Long etudiantId) {
        try {
            return Optional.of(stageService.findByEtudiant(etudiantId));
        } catch (ResourceNotFoundException e) {
            return Optional.empty();
        }
    }

    private String sansStage(Long etudiantId, RedirectAttributes ra) {
        ra.addFlashAttribute("erreur", "Vous n'avez pas encore de stage");
        return "redirect:/etudiant/" + etudiantId + "/stage";
    }

    /* ---------- Mon stage ---------- */

    @GetMapping("/stage")
    public String stage(@PathVariable Long etudiantId, Model model) {
        model.addAttribute("etudiant", etudiantService.findById(etudiantId));
        model.addAttribute("etudiantId", etudiantId);
        stageDe(etudiantId).ifPresent(s -> {
            model.addAttribute("stage", s);
            model.addAttribute("etapes", etapeService.findByStage(s.id()));
            model.addAttribute("observations", observationService.findByStage(s.id()));
        });
        return "etudiant/stage";
    }

    @PostMapping("/etapes/{id}/soumettre")
    public String soumettre(@PathVariable Long etudiantId, @PathVariable Long id, RedirectAttributes ra) {
        try {
            etapeService.soumettre(id, etudiantId);
            ra.addFlashAttribute("message", "Étape soumise à votre encadrant");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/" + etudiantId + "/stage";
    }

    /* ---------- Avancements ---------- */

    private void preparerAvancements(Long etudiantId, StageResponse s, Model model) {
        model.addAttribute("etudiantId", etudiantId);
        model.addAttribute("stage", s);
        model.addAttribute("avancements", avancementService.findByStage(s.id()));
        model.addAttribute("etapes", etapeService.findByStage(s.id()));
    }

    @GetMapping("/avancements")
    public String avancements(@PathVariable Long etudiantId, Model model, RedirectAttributes ra) {
        Optional<StageResponse> s = stageDe(etudiantId);
        if (s.isEmpty()) {
            return sansStage(etudiantId, ra);
        }
        model.addAttribute("avancement", new AvancementRequest("", 0, null));
        preparerAvancements(etudiantId, s.get(), model);
        return "etudiant/avancements";
    }

    @PostMapping("/avancements")
    public String declarer(@PathVariable Long etudiantId,
                           @Valid @ModelAttribute("avancement") AvancementRequest req,
                           BindingResult br, Model model, RedirectAttributes ra) {
        Optional<StageResponse> s = stageDe(etudiantId);
        if (s.isEmpty()) {
            return sansStage(etudiantId, ra);
        }
        if (!br.hasErrors()) {
            try {
                avancementService.declarer(s.get().id(), etudiantId, req);
                ra.addFlashAttribute("message", "Avancement déclaré");
                return "redirect:/etudiant/" + etudiantId + "/avancements";
            } catch (BusinessException e) {
                br.reject("metier", e.getMessage());
            }
        }
        preparerAvancements(etudiantId, s.get(), model);
        return "etudiant/avancements";
    }

    /* ---------- Livrables ---------- */

    private void preparerLivrables(Long etudiantId, StageResponse s, Model model) {
        model.addAttribute("etudiantId", etudiantId);
        model.addAttribute("stage", s);
        model.addAttribute("livrables", livrableService.findByStage(s.id()));
    }

    @GetMapping("/livrables")
    public String livrables(@PathVariable Long etudiantId, Model model, RedirectAttributes ra) {
        Optional<StageResponse> s = stageDe(etudiantId);
        if (s.isEmpty()) {
            return sansStage(etudiantId, ra);
        }
        model.addAttribute("livrable", new LivrableRequest("", "", ""));
        preparerLivrables(etudiantId, s.get(), model);
        return "etudiant/livrables";
    }

    @PostMapping("/livrables")
    public String deposer(@PathVariable Long etudiantId,
                          @Valid @ModelAttribute("livrable") LivrableRequest req,
                          BindingResult br, Model model, RedirectAttributes ra) {
        Optional<StageResponse> s = stageDe(etudiantId);
        if (s.isEmpty()) {
            return sansStage(etudiantId, ra);
        }
        if (!br.hasErrors()) {
            try {
                livrableService.deposer(s.get().id(), etudiantId, req);
                ra.addFlashAttribute("message", "Livrable déposé");
                return "redirect:/etudiant/" + etudiantId + "/livrables";
            } catch (BusinessException e) {
                br.reject("metier", e.getMessage());
            }
        }
        preparerLivrables(etudiantId, s.get(), model);
        return "etudiant/livrables";
    }

    @PostMapping("/livrables/{id}/supprimer")
    public String supprimerLivrable(@PathVariable Long etudiantId, @PathVariable Long id,
                                    RedirectAttributes ra) {
        try {
            livrableService.delete(id, etudiantId);
            ra.addFlashAttribute("message", "Livrable supprimé");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/" + etudiantId + "/livrables";
    }
}