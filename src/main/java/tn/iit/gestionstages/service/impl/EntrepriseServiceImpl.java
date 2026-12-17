package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Entreprise;
import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EntrepriseService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository, StageRepository stageRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<EntrepriseResponse> findAll() {
        return entrepriseRepository.findAll().stream().map(Mapper::toEntrepriseResponse).toList();
    }

    @Override
    public List<EntrepriseResponse> search(String nom) {
        if (nom == null || nom.isBlank()) {
            return findAll();
        }
        return entrepriseRepository.findByNomContainingIgnoreCase(nom.trim()).stream()
                .map(Mapper::toEntrepriseResponse).toList();
    }

    @Override
    public EntrepriseResponse findById(Long id) {
        return Mapper.toEntrepriseResponse(getEntreprise(id));
    }

    @Override
    @Transactional
    public EntrepriseResponse create(EntrepriseRequest request) {
        if (entrepriseRepository.existsByNomIgnoreCase(request.nom().trim())) {
            throw new BusinessException("L'entreprise " + request.nom() + " existe déjà");
        }
        Entreprise entreprise = new Entreprise();
        Mapper.copier(request, entreprise);
        return Mapper.toEntrepriseResponse(entrepriseRepository.save(entreprise));
    }

    @Override
    @Transactional
    public EntrepriseResponse update(Long id, EntrepriseRequest request) {
        Entreprise entreprise = getEntreprise(id);
        String nouveauNom = request.nom().trim();
        if (!entreprise.getNom().equalsIgnoreCase(nouveauNom) && entrepriseRepository.existsByNomIgnoreCase(nouveauNom)) {
            throw new BusinessException("L'entreprise " + nouveauNom + " existe déjà");
        }
        Mapper.copier(request, entreprise);
        return Mapper.toEntrepriseResponse(entreprise);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Entreprise entreprise = getEntreprise(id);
        if (stageRepository.countByEntrepriseId(id) > 0) {
            throw new BusinessException("Impossible de supprimer une entreprise qui accueille des stages");
        }
        entrepriseRepository.delete(entreprise);
    }

    private Entreprise getEntreprise(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }
}
