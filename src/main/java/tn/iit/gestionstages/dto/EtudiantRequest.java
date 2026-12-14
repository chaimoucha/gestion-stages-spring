package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Creation / modification d'un etudiant (administrateur). */
public record EtudiantRequest(
        @NotBlank @Size(max = 20) String matricule,
        @NotBlank @Size(max = 60) String nom,
        @NotBlank @Size(max = 60) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 80) String filiere,
        @Size(max = 30) String niveau
) {
}
