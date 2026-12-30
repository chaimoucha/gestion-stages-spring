# Gestion des stages et du suivi des étudiants

Mini-projet **Architectures logicielles évoluées : Framework Spring**
IIT, classe 3ARSI, A.U. 2026/2027, enseignant : Mohamed Zayani

Application Spring Boot qui permet à un établissement universitaire de gérer les étudiants en stage,
les entreprises d'accueil, les enseignants encadrants et le suivi des stages
(réunions, observations, étapes de progression, avancements, livrables).

L'application propose deux interfaces sur la même couche métier :

- **SSR** : pages HTML générées par le serveur avec Thymeleaf
- **CSR** : page unique en JavaScript, qui utilise l'API REST

## Équipe

| Membre | GitHub | Rôle | Branche |
|---|---|---|---|
| **Chaima Tounsi** | [@chaimoucha](https://github.com/chaimoucha) | Métier et persistance : entités JPA, repositories, services, données de démonstration, Docker, tests de persistance et métier | `feature/metier` |
| **Eya Medhaffar** | [@eya-medhaffar](https://github.com/eya-medhaffar) | SSR et interface web : contrôleurs MVC, pages Thymeleaf, formulaires, tableaux de bord, Spring Security | `feature/ssr` |
| **Firas Trabelsi** | [@firas-tra](https://github.com/firas-tra) | API REST et CSR : contrôleurs REST, gestion des erreurs, client JavaScript, sécurité et tests de l'API | `feature/rest` |

## Fonctionnalités

| Rôle | Fonctionnalités |
|---|---|
| **Administrateur** | Gérer les étudiants, enseignants, entreprises et stages, affecter un encadrant, changer le statut d'un stage, consulter les statistiques |
| **Enseignant** | Consulter ses étudiants et leurs stages, planifier les réunions, ajouter des observations, valider ou rejeter une étape |
| **Étudiant** | Consulter son stage et les observations, soumettre une étape, déclarer un avancement, déposer un livrable (lien) |

## Technologies

| Domaine | Outils |
|---|---|
| Langage et framework | Java 23, Spring Boot 3.4.1 (Web, Data JPA, Validation, Security) |
| Interface SSR | Thymeleaf, Bootstrap 5, Chart.js |
| Interface CSR | JavaScript sans framework, API `fetch` |
| Base de données | MySQL (XAMPP en développement, MySQL 8 sous Docker), H2 (tests uniquement) |
| Tests et outils | JUnit 5, MockMvc, Postman, Lombok, Maven |
| Déploiement | Docker, Docker Compose |

## Démarrage

Prérequis : Java 23, Maven et Git, puis XAMPP (option 1) ou Docker (option 2).

```bash
git clone https://github.com/chaimoucha/gestion-stages-spring.git
cd gestion-stages-spring
```

### Option 1 : en local avec XAMPP

1. Démarrer **MySQL** dans XAMPP (port 3306, utilisateur `root` sans mot de passe).
2. Lancer l'application depuis l'IDE (classe `GestionStagesApplication`), ou :

   ```bash
   mvn spring-boot:run
   ```

La base `stagesdb` et ses tables sont créées automatiquement, puis remplies avec des données de démonstration.

### Option 2 : avec Docker

```bash
mvn clean package -DskipTests
docker compose up --build --remove-orphans
```

Trois conteneurs démarrent :

| Conteneur | Contenu | Port sur le PC |
|---|---|---|
| `stages-mysql` | Base MySQL 8 | 3307 |
| `stages-ssr` | Pages Thymeleaf (profil `ssr`) | 8080 |
| `stages-rest` | API REST et client CSR (profil `rest`) | 8081 |

Les deux conteneurs Spring utilisent le même code et la même base. Le profil Spring choisit la partie démarrée.

| Commande | Effet |
|---|---|
| `docker compose down` | Arrête l'application et garde les données (volume `mysql-data`) |
| `docker compose down -v` | Arrête l'application et **efface** les données |

Une seule des deux options peut tourner à la fois, car elles utilisent toutes les deux le port 8080.

## Accès

| Interface | Avec Docker | En local avec XAMPP |
|---|---|---|
| Application SSR | http://localhost:8080 | http://localhost:8080 |
| Client CSR | http://localhost:8081/csr/index.html | http://localhost:8080/csr/index.html |
| API REST | http://localhost:8081/api | http://localhost:8080/api |

Avec Docker, chaque partie a sa propre connexion : il faut se connecter une fois sur 8080 et une fois sur 8081.

### Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | `admin@iit.tn` | `Admin123!` |
| Enseignant | `mohamed.zayani@iit.tn` | `Prof123!` |
| Enseignante | `sana.benali@iit.tn` | `Prof123!` |
| Étudiante avec stage | `amira.trabelsi@iit.tn` | `Etud123!` |
| Étudiant sans stage | `ahmed.masmoudi@iit.tn` | `Etud123!` |

Ces comptes servent uniquement à la démonstration.

### Utiliser l'API avec Postman

L'API demande une connexion. Dans Postman : **Authorization > Basic Auth**, avec un des comptes ci-dessus.
En ligne de commande :

```bash
curl -u 'admin@iit.tn:Admin123!' http://localhost:8081/api/etudiants
```

| Code | Signification |
|---|---|
| 200, 201, 204 | Succès, création, suppression |
| 400 | Données invalides |
| 401 | Non connecté |
| 403 | Accès interdit |
| 404 | Ressource introuvable |
| 409 | Règle métier non respectée |

## Sécurité

Les mesures suivent l'OWASP Top 10:2025 :

- droits par rôle, et chaque utilisateur n'accède qu'à ses propres données
- mots de passe hachés avec BCrypt
- compte bloqué 15 minutes après 5 échecs de connexion
- session expirée après 5 minutes d'inactivité
- protection CSRF, Content-Security-Policy et empreintes SRI sur les fichiers du CDN
- journal des connexions, des échecs et des accès refusés

## Tests

```bash
mvn test
```

**109 tests** automatiques, sur une base H2 en mémoire (ni MySQL ni Docker nécessaires) :

| Niveau | Tests | Ce qui est vérifié |
|---|---|---|
| Persistance | 6 | Contraintes d'unicité, requêtes, statistiques |
| Métier | 9 | Un seul stage par étudiant, dates, transitions de statut, encadrant |
| API REST | 83 | Codes HTTP, JSON, validation, erreurs |
| Sécurité de l'API | 7 | Codes 401 et 403, droits par rôle, jeton CSRF |
| Séparation SSR et REST | 4 | Chaque conteneur ne répond que pour sa partie |

## Organisation du code

```text
src/main/java/tn/iit/gestionstages
├── config        sécurité, données de démonstration
├── domain        entités JPA et énumérations
├── dto           objets échangés avec les interfaces
├── exception     exceptions métier
├── repository    accès aux données (Spring Data JPA)
├── service       interfaces métier et implémentations (impl)
└── web
    ├── mvc       contrôleurs SSR (Thymeleaf)
    └── rest      contrôleurs REST (JSON)

src/main/resources
├── templates     pages Thymeleaf
└── static        styles, scripts et client CSR (csr)
```

## Travail en équipe

Chaque membre travaille sur sa branche, puis ouvre une Pull Request vers `main`.

Le contrat partagé entre les trois membres (interfaces de service, DTO, endpoints REST, routes Thymeleaf,
règles Git) est décrit dans [`CONTRAT.md`](CONTRAT.md).
