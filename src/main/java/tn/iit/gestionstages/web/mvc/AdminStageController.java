package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/admin/stages")
public class AdminStageController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;

    public AdminStageController(StageService stageService, EtudiantService etudiantService,
                                EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
    }

    private void ajouterListes(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("entreprises", entrepriseService.findAll());
    }

    @GetMapping
    public String liste(@RequestParam(required = false) StatutStage statut, Model model) {
        model.addAttribute("stages", stageService.findAll(statut));
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("statutChoisi", statut);
        return "admin/stages/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("stage", new StageRequest("", "", null, null, "", null, null));
        ajouterListes(model);
        return "admin/stages/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("stage") StageRequest req,
                        BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                stageService.create(req);
                ra.addFlashAttribute("message", "Stage créé");
                return "redirect:/admin/stages";
            } catch (BusinessException e) {
                br.reject("metier", e.getMessage());
            }
        }
        ajouterListes(model);
        return "admin/stages/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        StageResponse s = stageService.findById(id);
        model.addAttribute("stage", new StageRequest(s.sujet(), s.description(), s.dateDebut(),
                s.dateFin(), s.tuteurEntreprise(), s.etudiantId(), s.entrepriseId()));
        model.addAttribute("id", id);
        ajouterListes(model);
        return "admin/stages/formulaire";
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("stage") StageRequest req,
                              BindingResult br, Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                stageService.update(id, req);
                ra.addFlashAttribute("message", "Stage modifié");
                return "redirect:/admin/stages";
            } catch (BusinessException e) {
                br.reject("metier", e.getMessage());
            }
        }
        model.addAttribute("id", id);
        ajouterListes(model);
        return "admin/stages/formulaire";
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutStage statut,
                                RedirectAttributes ra) {
        try {
            stageService.changerStatut(id, statut);
            ra.addFlashAttribute("message", "Statut changé en " + statut);
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/stages";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        stageService.delete(id);
        ra.addFlashAttribute("message", "Stage supprimé");
        return "redirect:/admin/stages";
    }
}