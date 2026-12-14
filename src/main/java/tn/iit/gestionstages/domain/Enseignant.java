package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enseignants")
@Getter
@Setter
@NoArgsConstructor
public class Enseignant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 60)
    private String grade;

    @Column(length = 80)
    private String departement;

    @OneToMany(mappedBy = "encadrant")
    private List<Etudiant> etudiants = new ArrayList<>();
}
