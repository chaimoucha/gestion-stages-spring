package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompteRenduRequest(
        @NotBlank @Size(max = 3000) String compteRendu
) {
}
