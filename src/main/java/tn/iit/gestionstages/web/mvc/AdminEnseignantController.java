package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.EnseignantService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/admin/enseignants")
public class AdminEnseignantController {

    private final EnseignantService enseignantService;

    public AdminEnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", enseignantService.findAll());
        return "admin/enseignants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("enseignant", new EnseignantRequest("", "", "", "", ""));
        return "admin/enseignants/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("enseignant") EnseignantRequest req,
                        BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "admin/enseignants/formulaire";
        }
        try {
            enseignantService.create(req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/enseignants/formulaire";
        }
        ra.addFlashAttribute("message", "Enseignant ajouté");
        return "redirect:/admin/enseignants";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        EnseignantResponse e = enseignantService.findById(id);
        model.addAttribute("enseignant", new EnseignantRequest(e.nom(), e.prenom(), e.email(),
                e.grade(), e.departement()));
        model.addAttribute("id", id);
        return "admin/enseignants/formulaire";
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("enseignant") EnseignantRequest req,
                              BindingResult br, Model model, RedirectAttributes ra) {
        model.addAttribute("id", id);
        if (br.hasErrors()) {
            return "admin/enseignants/formulaire";
        }
        try {
            enseignantService.update(id, req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/enseignants/formulaire";
        }
        ra.addFlashAttribute("message", "Enseignant modifié");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            enseignantService.delete(id);
            ra.addFlashAttribute("message", "Enseignant supprimé");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/enseignants";
    }
}