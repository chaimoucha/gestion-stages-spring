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

Java 21, Spring Boot 3.4 (Web, Data JPA, Validation, Thymeleaf), H2 (développement), PostgreSQL (Docker), Lombok, Docker / Docker Compose.

## Démarrage

```bash
mvn spring-boot:run
```

- Application SSR : http://localhost:8080
- API REST : http://localhost:8080/api
- Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:stagesdb`)

## Organisation

Le contrat partagé entre les trois membres (interfaces de service, DTO, endpoints REST, routes Thymeleaf,
règles Git) est décrit dans [`CONTRAT.md`](CONTRAT.md).
