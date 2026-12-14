package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Declaration d'avancement faite par l'etudiant. */
@Entity
@Table(name = "avancements")
@Getter
@Setter
@NoArgsConstructor
public class Avancement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateDeclaration;

    @Column(nullable = false, length = 2000)
    private String description;

    /** Pourcentage global d'avancement du stage (0 a 100). */
    @Column(nullable = false)
    private int pourcentage;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    /** Etape concernee (optionnelle). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_id")
    private EtapeProgression etape;
}
