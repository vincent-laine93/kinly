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
- PostgreSQL (base de données, voir le [choix justifié](docs/conception/choix-base-de-donnees.md))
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

## Gestion de projet

Le projet est mené comme en entreprise, même s'il est développé par une seule personne.

### Méthode : Kanban, par phases

Le travail est découpé en cinq phases, chacune représentée par un jalon (*milestone*) GitHub avec une date cible :

| Phase | Contenu |
| --- | --- |
| 0. Outils et dépôt | Environnement, dépôt, règles Git, suivi de projet |
| 1. Conception | Cas d'utilisation, diagramme de classes, choix de la base, modèle de données, contrat d'API, maquettes |
| 2. Mise en place technique | Squelette qui démarre, se teste et communique de bout en bout |
| 3. Fonctionnalités | Une fonctionnalité à la fois : API, tests, écran JavaFX |
| 4. Finition et V1 | Interface, gestion des erreurs, couverture de tests, release `v1.0.0` |

Chaque tâche est une **issue** avec un objectif et des **critères d'acceptation** (ce qui doit être vrai pour qu'elle soit terminée). Les issues sont suivies dans un tableau **GitHub Projects** en Kanban : `À faire` → `En cours` → `En revue` → `Terminé`. Les issues d'une phase sont créées au démarrage de cette phase, comme un backlog que l'on affine au fur et à mesure.

👉 [Tableau de suivi du projet](https://github.com/users/vincent-laine93/projects/2) · [Jalons](https://github.com/vincent-laine93/kinly/milestones)

### Cycle d'une tâche : GitHub Flow

```
Issue  →  branche  →  commits  →  Pull Request  →  relecture + tests  →  squash merge dans main
```

- une branche par issue, nommée `type/numero-description` (`feature/17-inscription`, `docs/2-suivi-de-projet`) ;
- jamais de commit direct sur `main`, qui est protégée et reste toujours stable ;
- des Pull Requests relues et testées avant chaque fusion, qui ferment leur issue (`Closes #17`) ;
- des messages de commit au format [Conventional Commits](https://www.conventionalcommits.org/fr/) ;
- des versions numérotées selon le [versionnage sémantique](https://semver.org/lang/fr/).

### Outils

| Besoin | Outil |
| --- | --- |
| Code source et versions | Git, GitHub |
| Suivi des tâches | GitHub Issues, Milestones, GitHub Projects (Kanban) |
| Gestion du dépôt en ligne de commande | GitHub CLI (`gh`) |
| Conception | PlantUML (UML), maquettes |
| Développement | IntelliJ IDEA, Scene Builder |
| Tests de l'API | Bruno |

Le détail des règles est dans [CONTRIBUTING.md](CONTRIBUTING.md).

## Documentation

- [Cahier des charges](docs/Cahier%20des%20charges%20-%20Appli%20de%20gestion%20de%20foyer%20(V1).md)
- [Feuille de route](docs/Feuille%20de%20route%20V1%20-%20Appli%20de%20gestion%20de%20foyer.md)
- Conception : [cas d'utilisation](docs/conception/cas-utilisation.md), [diagramme de classes](docs/conception/diagramme-de-classes.md), [choix de la base de données](docs/conception/choix-base-de-donnees.md), [modèle de données](docs/conception/modele-de-donnees.md), [contrat d'API](docs/conception/contrat-api.md), [maquettes](docs/maquettes/README.md)
