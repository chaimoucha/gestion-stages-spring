package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.iit.gestionstages.domain.enums.StatutReunion;

import java.time.LocalDateTime;

@Entity
@Table(name = "reunions_suivi")
@Getter
@Setter
@NoArgsConstructor
public class ReunionSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    /** Salle, adresse ou lien de visioconference. */
    @Column(length = 200)
    private String lieu;

    @Column(length = 1000)
    private String ordreDuJour;

    @Column(length = 3000)
    private String compteRendu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
}
