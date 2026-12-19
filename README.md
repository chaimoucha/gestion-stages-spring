# Gestion des stages et du suivi des étudiants

Mini-projet **Architectures logicielles évoluées : Framework Spring**
IIT, A.U. 2026/2027, enseignant : Mohamed Zayani

Application Spring Boot qui permet à un établissement universitaire de gérer les étudiants en stage,
les entreprises d'accueil, les enseignants encadrants et le suivi des stages
(réunions, observations, étapes de progression, avancement, livrables).

## Équipe

| Membre | GitHub | Rôle | Branche |
|---|---|---|---|
| **Chaima** | [@chaimoucha](https://github.com/chaimoucha) | Métier, persistance et intégration : entités JPA, repositories, services, Docker, tests de persistance | `feature/metier` |
| **Eya** | [@eya-medhaffar](https://github.com/eya-medhaffar) | SSR et interface web : contrôleurs MVC, pages Thymeleaf, formulaires, navigation | `feature/ssr` |
| **Firas** | [@firas-tra](https://github.com/firas-tra) | API REST et CSR : contrôleurs REST, DTO, interface CSR, appels HTTP | `feature/rest` |

## Technologies

Java 23, Spring Boot 3.4 (Web, Data JPA, Validation, Thymeleaf), MySQL (XAMPP en développement, MySQL 8 sous Docker),
H2 (tests uniquement), Lombok, JUnit 5, Docker / Docker Compose.

## Démarrage

### Option 1 : en local avec XAMPP

1. Démarrer **MySQL** dans XAMPP (port 3306, utilisateur `root` sans mot de passe).
2. Lancer l'application depuis l'IDE, ou :
   ```bash
   mvn spring-boot:run
   ```
   La base `stagesdb` et ses tables sont créées automatiquement, puis remplies avec des données de démonstration.

### Option 2 : avec Docker

```bash
mvn clean package -DskipTests
docker compose up --build
```

Deux conteneurs démarrent : `stages-mysql` (MySQL 8, port 3307 sur le PC) et `stages-app` (port 8080).
Arrêt : `docker compose down` (les données restent dans le volume `mysql-data`).

### Accès

- Application SSR : http://localhost:8080
- API REST : http://localhost:8080/api

## Tests

```bash
mvn test
```

15 tests (`@DataJpaTest`, base H2 en mémoire) : persistance des repositories et règles métier des services.

## Organisation

Le contrat partagé entre les trois membres (interfaces de service, DTO, endpoints REST, routes Thymeleaf,
règles Git) est décrit dans [`CONTRAT.md`](CONTRAT.md).
