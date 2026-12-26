package tn.iit.gestionstages.dto;

/** Compte connecte, pour le client CSR. id est null pour l'administrateur. */
public record MoiResponse(String role, Long id, String nomComplet) {
}
