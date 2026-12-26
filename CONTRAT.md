# Contrat d'interfaces : Gestion des stages

Ce document fixe ce que les trois membres de l'équipe partagent. **On le valide ensemble au début**,
puis toute modification passe par une Pull Request relue par les trois.

## 1. Répartition et dépendances

| Rôle | Paquetages | Implémente | Utilise |
|---|---|---|---|
| **Eya : SSR** (`feature/ssr`) | `web.mvc`, `templates/` | contrôleurs MVC, pages Thymeleaf, Spring Security du SSR | interfaces `service.*`, DTO |
| **Firas : REST/CSR** (`feature/rest`) | `web.rest`, `static/` (ou projet front) | contrôleurs REST, `GlobalRestExceptionHandler`, front CSR | interfaces `service.*`, DTO, `ApiError` |
| **Chaima : métier/persistance** (`feature/metier`) | `domain`, `repository`, `service.impl`, Docker | `*ServiceImpl`, tests JPA, `Dockerfile`, `docker-compose.yml` | repositories |

Règle d'or : **les contrôleurs (MVC et REST) ne voient que les interfaces `service.*` et les DTO.**
Ils n'importent jamais `domain.*` ni `repository.*` (sauf les enums de `domain.enums`).

Pour avancer avant que Chaima ait terminé les implémentations, Eya et Firas peuvent créer une implémentation
temporaire (`@Service` qui renvoie des données en dur) dans leur branche, sans la fusionner.

## 2. Arborescence

```
tn.iit.gestionstages
├── domain/            entités JPA            (Chaima)
│   └── enums/         StatutStage, StatutEtape, StatutReunion, TypeObservation
├── repository/        Spring Data JPA         (Chaima)
├── dto/               records Request/Response  (CONTRAT PARTAGÉ)
├── exception/         ResourceNotFoundException, BusinessException  (CONTRAT PARTAGÉ)
├── service/           interfaces              (CONTRAT PARTAGÉ)
│   └── impl/          implémentations         (Chaima)
├── web/mvc/           @Controller + Thymeleaf (Eya)
├── web/rest/          @RestController         (Firas)
└── config/            SecurityConfig, DataInitializer…
```

## 3. Modèle de données

- `Etudiant` *—0..1→* `Enseignant` (encadrant) ; `Etudiant` *1—0..1* `Stage`
- `Stage` *—1→* `Entreprise`
- `Stage` *1—\** `EtapeProgression`, `ReunionSuivi`, `Observation`, `Avancement`, `Livrable`
- `Observation` *—1→* `Enseignant` (auteur) ; `Avancement` *—0..1→* `EtapeProgression`

Cycles de vie :
- **Stage** : `EN_ATTENTE → EN_COURS | ANNULE`, `EN_COURS → TERMINE | ANNULE`, `TERMINE → VALIDE`
- **Étape** : `A_FAIRE → SOUMISE` (étudiant) `→ VALIDEE | REJETEE` (encadrant), `REJETEE → SOUMISE`
- **Réunion** : `PLANIFIEE → EFFECTUEE` (compte rendu) `| ANNULEE`

## 4. Exceptions et codes HTTP

| Situation | Exception (service) | REST | MVC |
|---|---|---|---|
| Ressource absente | `ResourceNotFoundException` | 404 + `ApiError` | page `error/404` |
| Règle métier violée | `BusinessException` | 409 + `ApiError` | message dans le formulaire |
| `@Valid` échoue | `MethodArgumentNotValidException` | 400 + `ApiError.fieldErrors` | `BindingResult`, réaffichage du formulaire |
| Accès interdit | – | 403 | page `error/403` |

Codes de succès : `200` lecture/modification, `201` + en-tête `Location` création, `204` suppression.

## 5. Identification de l'acteur

- **MVC (SSR)** : Spring Security est en place. On se connecte sur `/login`, puis l'accès est vérifié
  par rôle (`ADMIN`, `ENSEIGNANT`, `ETUDIANT`) et par id : un utilisateur ne peut ouvrir que
  `/enseignant/{sonId}/...` ou `/etudiant/{sonId}/...` (protection IDOR).
  Les comptes de démonstration sont dans `SecurityConfig` en attendant des comptes en base.
- **REST** : connexion obligatoire (`401` sinon), avec la session du site (CSR) ou HTTP Basic (Postman).
  Les droits sont vérifiés par `config/AccesApi` (`403` sinon) : un étudiant n'accède qu'à son stage,
  un enseignant qu'aux stages qu'il encadre, l'administrateur gère étudiants, enseignants, entreprises
  et stages et peut tout lire. L'acteur reste passé en paramètre (`?enseignantId=` ou `?etudiantId=`)
  et doit correspondre au compte connecté. Avec la session, les requêtes autres que `GET` doivent
  renvoyer le cookie `XSRF-TOKEN` dans l'en-tête `X-XSRF-TOKEN` (protection CSRF).

## 6. API REST (Firas) : préfixe `/api`

JSON, dates ISO-8601 (`2027-02-01`, `2027-02-01T10:00:00`).

### Compte connecté (`UtilisateurConnecte`)
| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/moi` | | `MoiResponse` (rôle et id du compte connecté, utilisé par les pages CSR) |

### Étudiants (`EtudiantService`)
| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/etudiants` | | `EtudiantResponse[]` |
| GET | `/api/etudiants/sans-encadrant` | | `EtudiantResponse[]` |
| GET | `/api/etudiants/{id}` | | `EtudiantResponse` |
| POST | `/api/etudiants` | `EtudiantRequest` | 201 `EtudiantResponse` |
| PUT | `/api/etudiants/{id}` | `EtudiantRequest` | `EtudiantResponse` |
| DELETE | `/api/etudiants/{id}` | | 204 |
| PUT | `/api/etudiants/{id}/encadrant` | `AffectationRequest` | `EtudiantResponse` |
| DELETE | `/api/etudiants/{id}/encadrant` | | `EtudiantResponse` |
| GET | `/api/etudiants/{id}/stage` | | `StageResponse` (`StageService.findByEtudiant`) |

### Enseignants (`EnseignantService`)
| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/enseignants` | | `EnseignantResponse[]` |
| GET | `/api/enseignants/{id}` | | `EnseignantResponse` |
| POST | `/api/enseignants` | `EnseignantRequest` | 201 |
| PUT | `/api/enseignants/{id}` | `EnseignantRequest` | `EnseignantResponse` |
| DELETE | `/api/enseignants/{id}` | | 204 |
| GET | `/api/enseignants/{id}/etudiants` | | `EtudiantResponse[]` |
| GET | `/api/enseignants/{id}/stages` | | `StageResponse[]` (`StageService.findByEncadrant`) |
| GET | `/api/enseignants/{id}/reunions/prochaines` | | `ReunionResponse[]` |

### Entreprises (`EntrepriseService`)
| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/entreprises?nom=` | | `EntrepriseResponse[]` (`search`) |
| GET | `/api/entreprises/{id}` | | `EntrepriseResponse` |
| POST | `/api/entreprises` | `EntrepriseRequest` | 201 |
| PUT | `/api/entreprises/{id}` | `EntrepriseRequest` | `EntrepriseResponse` |
| DELETE | `/api/entreprises/{id}` | | 204 |
| GET | `/api/entreprises/{id}/stages` | | `StageResponse[]` |

### Stages (`StageService`)
| Méthode | URL | Corps | Réponse |
|---|---|---|---|
| GET | `/api/stages?statut=` | | `StageResponse[]` |
| GET | `/api/stages/statistiques` | | `StatistiquesResponse` |
| GET | `/api/stages/{id}` | | `StageResponse` |
| POST | `/api/stages` | `StageRequest` | 201 |
| PUT | `/api/stages/{id}` | `StageRequest` | `StageResponse` |
| PATCH | `/api/stages/{id}/statut` | `StatutStageRequest` | `StageResponse` |
| DELETE | `/api/stages/{id}` | | 204 |

### Suivi d'un stage
| Méthode | URL | Corps | Service |
|---|---|---|---|
| GET | `/api/stages/{stageId}/etapes` | | `EtapeProgressionService.findByStage` |
| POST | `/api/stages/{stageId}/etapes` | `EtapeRequest` | `create`, 201 |
| PUT | `/api/etapes/{id}` | `EtapeRequest` | `update` |
| DELETE | `/api/etapes/{id}` | | `delete`, 204 |
| POST | `/api/etapes/{id}/soumission?etudiantId=` | | `soumettre` |
| POST | `/api/etapes/{id}/validation?enseignantId=` | `ValidationEtapeRequest` | `valider` |
| GET | `/api/stages/{stageId}/reunions` | | `ReunionSuiviService.findByStage` |
| POST | `/api/stages/{stageId}/reunions?enseignantId=` | `ReunionRequest` | `planifier`, 201 |
| PUT | `/api/reunions/{id}?enseignantId=` | `ReunionRequest` | `update` |
| PATCH | `/api/reunions/{id}/compte-rendu?enseignantId=` | `CompteRenduRequest` | `enregistrerCompteRendu` |
| PATCH | `/api/reunions/{id}/annulation?enseignantId=` | | `annuler` |
| DELETE | `/api/reunions/{id}?enseignantId=` | | `delete`, 204 |
| GET | `/api/stages/{stageId}/observations` | | `ObservationService.findByStage` |
| POST | `/api/stages/{stageId}/observations?enseignantId=` | `ObservationRequest` | `ajouter`, 201 |
| DELETE | `/api/observations/{id}?enseignantId=` | | `delete`, 204 |
| GET | `/api/stages/{stageId}/avancements` | | `AvancementService.findByStage` |
| POST | `/api/stages/{stageId}/avancements?etudiantId=` | `AvancementRequest` | `declarer`, 201 |
| GET | `/api/stages/{stageId}/livrables` | | `LivrableService.findByStage` |
| POST | `/api/stages/{stageId}/livrables?etudiantId=` | `LivrableRequest` | `deposer`, 201 |
| PUT | `/api/livrables/{id}?etudiantId=` | `LivrableRequest` | `update` |
| DELETE | `/api/livrables/{id}?etudiantId=` | | `delete`, 204 |

## 7. Routes SSR Thymeleaf (Eya)

Formulaires en POST avec le motif **Post/Redirect/Get** (redirection + message flash après succès).
Chaque formulaire contient le jeton CSRF (ajouté automatiquement par `th:action`).

### Commun
| GET | POST | Vue |
|---|---|---|
| `/login` | `/login` | `login` (connexion) |
| `/` | | redirection vers l'accueil du rôle |
| | `/logout` | déconnexion, retour à `/login?logout` |

### Administrateur : `/admin`
| GET | POST | Vue |
|---|---|---|
| `/admin` | | `admin/tableau-de-bord` (statistiques et graphiques) |
| `/admin/etudiants` | | `admin/etudiants/liste` |
| `/admin/etudiants/nouveau` | `/admin/etudiants` | `admin/etudiants/formulaire` |
| `/admin/etudiants/{id}/modifier` | `/admin/etudiants/{id}` | `admin/etudiants/formulaire` |
| | `/admin/etudiants/{id}/supprimer` | redirection |
| `/admin/etudiants/{id}/affecter` | `/admin/etudiants/{id}/affecter` | `admin/etudiants/affectation` |
| `/admin/enseignants` (+ `nouveau`, `{id}/modifier`, `{id}/supprimer`) | idem | `admin/enseignants/*` |
| `/admin/entreprises` (+ idem) | idem | `admin/entreprises/*` |
| `/admin/stages` (+ idem, `?statut=`) | idem | `admin/stages/*` |
| | `/admin/stages/{id}/statut` | redirection |

### Enseignant : `/enseignant/{enseignantId}`
| GET | POST | Vue |
|---|---|---|
| `/tableau-de-bord` | | `enseignant/tableau-de-bord` (graphiques, étapes à valider, prochaine réunion) |
| `/etudiants` | | `enseignant/etudiants` (étudiants affectés) |
| `/stages` | | `enseignant/stages` (stages encadrés) |
| `/reunions` | | `enseignant/reunions` (prochaines réunions) |
| `/stages/{stageId}?onglet=` | | `enseignant/suivi` (onglets : `etapes`, `reunions`, `observations`, `avancements`, `livrables`) |
| | `/stages/{stageId}/reunions` | planifier |
| | `/reunions/{id}/compte-rendu` | compte rendu |
| | `/reunions/{id}/modifier` | modifier (déplacer) une réunion planifiée |
| | `/reunions/{id}/annuler` | annuler |
| | `/stages/{stageId}/observations` | ajouter |
| | `/stages/{stageId}/etapes` | créer une étape |
| | `/etapes/{id}/validation` | valider / rejeter |

### Étudiant : `/etudiant/{etudiantId}`
| GET | POST | Vue |
|---|---|---|
| `/stage` | | `etudiant/stage` (infos, étapes, observations de l'encadrant) |
| `/avancements` | `/avancements` | `etudiant/avancements` |
| `/livrables` | `/livrables` | `etudiant/livrables` |
| | `/livrables/{id}/supprimer` | redirection |
| | `/etapes/{id}/soumettre` | redirection |

## 8. Git et GitHub

- `main` : branche commune. Personne ne pousse directement dessus après le commit initial.
- Une branche par personne : `feature/metier` (Chaima), `feature/ssr` (Eya), `feature/rest` (Firas).
- On pousse souvent sur sa branche. On ouvre une Pull Request vers `main`, un autre membre la relit, puis on fusionne.
- Toute PR qui touche `dto/`, `service/`, `exception/` (le contrat) ou ce fichier est relue **par les trois**.
- Après chaque fusion : `git switch main && git pull && git switch <ma-branche> && git merge main`.
- Messages de commit courts : `feat(rest): endpoints des stages`, `fix(metier): transition de statut`.
