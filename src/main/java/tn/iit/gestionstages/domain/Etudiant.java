package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "etudiants")
@Getter
@Setter
@NoArgsConstructor
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricule;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 80)
    private String filiere;

    @Column(length = 30)
    private String niveau;

    /** Enseignant encadrant affecte par l'administrateur (peut etre null). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Enseignant encadrant;

    /** Stage de l'etudiant (un seul stage par etudiant). */
    @OneToOne(mappedBy = "etudiant", fetch = FetchType.LAZY)
    private Stage stage;
}
