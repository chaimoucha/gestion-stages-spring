package tn.iit.gestionstages.web.mvc.fake;

import java.util.List;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;

/** TEMPORAIRE : à compléter quand vous ferez les écrans des enseignants. */
@Service
public class FakeEnseignantService implements EnseignantService {

    private final List<EnseignantResponse> enseignants = List.of(
        new EnseignantResponse(1L, "Trabelsi", "Mohamed", "m.trabelsi@iit.tn", "Maître assistant", "Informatique", 1),
        new EnseignantResponse(2L, "Mansouri", "Leila", "l.mansouri@iit.tn", "Professeur", "Informatique", 0));

    @Override
    public List<EnseignantResponse> findAll() {
        return enseignants;
    }

    @Override
    public EnseignantResponse findById(Long id) {
        return enseignants.stream().filter(e -> e.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    public EnseignantResponse create(EnseignantRequest r) {
        throw new UnsupportedOperationException("Pas encore fait");
    }

    @Override
    public EnseignantResponse update(Long id, EnseignantRequest r) {
        throw new UnsupportedOperationException("Pas encore fait");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("Pas encore fait");
    }

    @Override
    public List<EtudiantResponse> findEtudiantsAffectes(Long enseignantId) {
        return List.of();
    }
}