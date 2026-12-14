package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record EtapeRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @Min(1) int ordre,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEcheance
) {
}
