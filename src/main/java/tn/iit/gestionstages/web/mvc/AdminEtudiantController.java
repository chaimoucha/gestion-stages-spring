package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.dto.AffectationRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.service.EnseignantService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {

	private final EtudiantService etudiantService;
	private final EnseignantService enseignantService;

	public AdminEtudiantController(EtudiantService etudiantService,
	                               EnseignantService enseignantService) {
	    this.etudiantService = etudiantService;
	    this.enseignantService = enseignantService;
	}

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        return "admin/etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("etudiant", new EtudiantRequest("", "", "", "", "", ""));
        return "admin/etudiants/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("etudiant") EtudiantRequest req,
                        BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "admin/etudiants/formulaire";
        }
        try {
            etudiantService.create(req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/etudiants/formulaire";
        }
        ra.addFlashAttribute("message", "Étudiant ajouté");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            etudiantService.delete(id);
            ra.addFlashAttribute("message", "Étudiant supprimé");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        EtudiantResponse e = etudiantService.findById(id);
        model.addAttribute("etudiant", new EtudiantRequest(e.matricule(), e.nom(),
                e.prenom(), e.email(), e.filiere(), e.niveau()));
        model.addAttribute("id", id);
        return "admin/etudiants/formulaire";
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("etudiant") EtudiantRequest req,
                              BindingResult br, Model model, RedirectAttributes ra) {
        model.addAttribute("id", id);
        if (br.hasErrors()) {
            return "admin/etudiants/formulaire";
        }
        try {
            etudiantService.update(id, req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/etudiants/formulaire";
        }
        ra.addFlashAttribute("message", "Étudiant modifié");
        return "redirect:/admin/etudiants";
    }

    @GetMapping("/{id}/affecter")
    public String affectation(@PathVariable Long id, Model model) {
        EtudiantResponse e = etudiantService.findById(id);
        model.addAttribute("etudiantInfo", e);
        model.addAttribute("enseignants", enseignantService.findAll());
        model.addAttribute("affectation", new AffectationRequest(e.encadrantId()));
        return "admin/etudiants/affectation";
    }

    @PostMapping("/{id}/affecter")
    public String affecter(@PathVariable Long id,
                           @Valid @ModelAttribute("affectation") AffectationRequest req,
                           BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("etudiantInfo", etudiantService.findById(id));
            model.addAttribute("enseignants", enseignantService.findAll());
            return "admin/etudiants/affectation";
        }
        etudiantService.affecterEncadrant(id, req.enseignantId());
        ra.addFlashAttribute("message", "Encadrant affecté");
        return "redirect:/admin/etudiants";
    }
}