# Kinly

Kinly est une application pour organiser la vie de ses foyers : seul, en famille ou en vacances. On y gère ses foyers, leurs membres (avec ou sans compte, comme un enfant ou un animal), les rôles de chacun, les invitations et les rappels.

> 🚧 Projet en cours de développement : version 1 (application de bureau).

## Architecture

Un seul dépôt, deux applications qui communiquent en HTTP/JSON :

```
┌────────────────────┐    HTTP / JSON    ┌─────────────────────────┐
│ client (JavaFX)    │ ────────────────▶ │ api (Spring Boot)       │ ──▶ Base de données
│ écrans, affichage  │ ◀──────────────── │ règles métier, sécurité │
└────────────────────┘                   └─────────────────────────┘
```

| Module | Rôle |
| --- | --- |
| `api` | API REST Spring Boot : règles de gestion, droits, accès à la base de données. |
| `client` | Client de bureau JavaFX : écrans et appels à l'API. Il ne touche jamais la base. |

Ce découpage permettra d'ajouter plus tard une application mobile qui utilisera la même API.

## Technologies

- Java 25 (LTS)
- Spring Boot 4.2
- JavaFX 25
- Maven (multi-modules, avec Maven Wrapper)

## Prérequis

- JDK 25 installé (`java -version` doit afficher 25)
- Pas besoin d'installer Maven : le projet fournit `./mvnw`

## Lancer le projet

Depuis la racine du dépôt :

1. Lancer l'API (port 8080) :
   ```bash
   ./mvnw -pl api spring-boot:run
   ```
   Vérification : http://localhost:8080/api/health

2. Dans un autre terminal, lancer le client :
   ```bash
   ./mvnw -pl client javafx:run
   ```

## Lancer les tests

```bash
./mvnw test
```

## Méthode de travail

Le projet suit un fonctionnement d'équipe en entreprise :

- une issue GitHub par tâche, suivie dans un tableau *GitHub Projects* ;
- une branche par tâche (`feature/17-inscription`, `fix/42-...`) et jamais de commit direct sur `main` ;
- des Pull Requests relues et testées avant chaque fusion ;
- des messages de commit au format [Conventional Commits](https://www.conventionalcommits.org/fr/) ;
- des versions numérotées selon le [versionnage sémantique](https://semver.org/lang/fr/).

Le détail est dans [CONTRIBUTING.md](CONTRIBUTING.md).

## Documentation

- [Cahier des charges](docs/Cahier%20des%20charges%20-%20Appli%20de%20gestion%20de%20foyer%20(V1).md)
- [Feuille de route](docs/Feuille%20de%20route%20V1%20-%20Appli%20de%20gestion%20de%20foyer.md)
