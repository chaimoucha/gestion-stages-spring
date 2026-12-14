package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.iit.gestionstages.domain.enums.StatutEtape;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "etapes_progression")
@Getter
@Setter
@NoArgsConstructor
public class EtapeProgression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    /** Position de l'etape dans le stage (1, 2, 3...). */
    @Column(nullable = false)
    private int ordre;

    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    private LocalDateTime dateValidation;

    @Column(length = 1000)
    private String commentaireValidation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
}
