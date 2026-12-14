package tn.iit.gestionstages.dto;

/**
 * Etudiant renvoye aux vues et a l'API.
 * encadrantId / encadrantNomComplet / stageId sont null si non definis.
 */
public record EtudiantResponse(
        Long id,
        String matricule,
        String nom,
        String prenom,
        String email,
        String filiere,
        String niveau,
        Long encadrantId,
        String encadrantNomComplet,
        Long stageId
) {
}
