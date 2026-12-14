package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseRequest(
        @NotBlank @Size(max = 120) String nom,
        @Size(max = 80) String secteur,
        @Size(max = 255) String adresse,
        @Size(max = 60) String ville,
        @Email @Size(max = 120) String email,
        @Size(max = 20) String telephone
) {
}
