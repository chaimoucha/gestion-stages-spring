package tn.iit.gestionstages.web.mvc.fake;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EntrepriseService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeEntrepriseService implements EntrepriseService {

    private final List<EntrepriseResponse> entreprises = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    public FakeEntrepriseService() {
        entreprises.add(new EntrepriseResponse(sequence.incrementAndGet(), "Vermeg", "Logiciel",
                "Les Berges du Lac", "Tunis", "rh@vermeg.com", "71000000", 1));
        entreprises.add(new EntrepriseResponse(sequence.incrementAndGet(), "Sofrecom", "Télécoms",
                "Charguia", "Tunis", "contact@sofrecom.tn", "71111111", 0));
    }

    @Override
    public List<EntrepriseResponse> findAll() {
        return List.copyOf(entreprises);
    }

    @Override
    public List<EntrepriseResponse> search(String nom) {
        if (nom == null || nom.isBlank()) {
            return findAll();
        }
        String n = nom.toLowerCase();
        return entreprises.stream().filter(e -> e.nom().toLowerCase().contains(n)).toList();
    }

    @Override
    public EntrepriseResponse findById(Long id) {
        return entreprises.stream().filter(e -> e.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    @Override
    public EntrepriseResponse create(EntrepriseRequest r) {
        if (entreprises.stream().anyMatch(e -> e.nom().equalsIgnoreCase(r.nom()))) {
            throw new BusinessException("Une entreprise porte déjà ce nom");
        }
        EntrepriseResponse e = new EntrepriseResponse(sequence.incrementAndGet(), r.nom(), r.secteur(),
                r.adresse(), r.ville(), r.email(), r.telephone(), 0);
        entreprises.add(e);
        return e;
    }

    @Override
    public EntrepriseResponse update(Long id, EntrepriseRequest r) {
        EntrepriseResponse old = findById(id);
        if (entreprises.stream().anyMatch(e -> !e.id().equals(id) && e.nom().equalsIgnoreCase(r.nom()))) {
            throw new BusinessException("Ce nom appartient à une autre entreprise");
        }
        EntrepriseResponse e = new EntrepriseResponse(id, r.nom(), r.secteur(), r.adresse(), r.ville(),
                r.email(), r.telephone(), old.nombreStages());
        entreprises.set(entreprises.indexOf(old), e);
        return e;
    }

    @Override
    public void delete(Long id) {
        EntrepriseResponse e = findById(id);
        if (e.nombreStages() > 0) {
            throw new BusinessException("Des stages sont rattachés à cette entreprise");
        }
        entreprises.remove(e);
    }
}