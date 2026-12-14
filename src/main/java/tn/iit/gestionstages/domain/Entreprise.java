package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "entreprises")
@Getter
@Setter
@NoArgsConstructor
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    @Column(length = 80)
    private String secteur;

    private String adresse;

    @Column(length = 60)
    private String ville;

    @Column(length = 120)
    private String email;

    @Column(length = 20)
    private String telephone;

    @OneToMany(mappedBy = "entreprise")
    private List<Stage> stages = new ArrayList<>();
}
