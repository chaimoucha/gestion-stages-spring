package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.EntrepriseService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseController {

    private final EntrepriseService entrepriseService;

    public AdminEntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) String nom, Model model) {
        model.addAttribute("entreprises", entrepriseService.search(nom));
        model.addAttribute("nom", nom);
        return "admin/entreprises/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("entreprise", new EntrepriseRequest("", "", "", "", "", ""));
        return "admin/entreprises/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("entreprise") EntrepriseRequest req,
                        BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "admin/entreprises/formulaire";
        }
        try {
            entrepriseService.create(req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/entreprises/formulaire";
        }
        ra.addFlashAttribute("message", "Entreprise ajoutée");
        return "redirect:/admin/entreprises";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        EntrepriseResponse e = entrepriseService.findById(id);
        model.addAttribute("entreprise", new EntrepriseRequest(e.nom(), e.secteur(), e.adresse(),
                e.ville(), e.email(), e.telephone()));
        model.addAttribute("id", id);
        return "admin/entreprises/formulaire";
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("entreprise") EntrepriseRequest req,
                              BindingResult br, Model model, RedirectAttributes ra) {
        model.addAttribute("id", id);
        if (br.hasErrors()) {
            return "admin/entreprises/formulaire";
        }
        try {
            entrepriseService.update(id, req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/entreprises/formulaire";
        }
        ra.addFlashAttribute("message", "Entreprise modifiée");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            entrepriseService.delete(id);
            ra.addFlashAttribute("message", "Entreprise supprimée");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/entreprises";
    }
}