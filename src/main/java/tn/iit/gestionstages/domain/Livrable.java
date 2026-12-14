package tn.iit.gestionstages.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "livrables")
@Getter
@Setter
@NoArgsConstructor
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    /** Lien vers le livrable (GitHub, Drive...). */
    @Column(nullable = false, length = 500)
    private String lien;

    @Column(nullable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
}
