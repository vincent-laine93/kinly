# Feuille de route V1 – Appli de gestion de foyer

Nov 27, 2026 · @Will

## Architecture retenue

Un seul dépôt Git, deux applications : une API REST Spring Boot (le backend) et un client JavaFX (le frontend). Le client ne parle jamais à la base de données : il appelle l'API en HTTP, et seule l'API accède à la base. La future appli mobile utilisera la même API.

- **API** : contrôleurs REST, services (règles de gestion), repositories JPA, entités. Les droits (RG) sont vérifiés ici.
- **Client JavaFX** : écrans FXML, contrôleurs d'écran, et une couche qui appelle l'API.
- **Entre les deux** : des DTO en JSON, et un jeton d'authentification (JWT) envoyé à chaque requête.

Règle pour chaque fonctionnalité de la phase 3 : d'abord l'API avec ses tests, puis l'écran JavaFX, puis un commit sur une branche, puis une fusion dans `main` quand les tests passent.

## Phase 0 : outils et dépôt Git

- [x] 1\. Installer ou vérifier les outils sur le Mac : JDK (une version LTS), Maven, IntelliJ, Git, Docker Desktop, et un outil pour tester l'API (Postman ou Bruno). À toi de choisir la version du JDK et de justifier pourquoi.
- [x] 2\. Créer le dépôt sur GitHub avec un README minimal et un `.gitignore` Java/Maven/IntelliJ, puis le cloner dans `Projet Perso/Java`.
- [x] 3\. Mettre le cahier des charges et la feuille de route dans un dossier `docs/` du dépôt.
- [x] 4\. Fixer tes règles Git : `main` toujours stable, une branche par fonctionnalité (`feature/inscription`), des messages de commit clairs.

## Phase 1 : conception

On ne code rien avant d'avoir fini cette phase. C'est toi qui produis les schémas, je relis et je te challenge.

- [x] 5\. Diagramme de cas d'utilisation à partir des fonctionnalités F1 à F20.
- [x] 6\. Diagramme de classes : comptes, personnes, foyers, appartenances, invitations, rappels. C'est ici qu'on règle la question Membre / Enfant / Animal.
- [x] 7\. Choisir la base de données et écrire la justification en quelques lignes (par exemple MySQL ou PostgreSQL).
- [x] 8\. Modèle logique des données (tables, clés, contraintes d'unicité pour RG1, RG3, RG14).
- [ ] 9\. Contrat de l'API : la liste des routes REST, avec pour chacune la méthode, l'URL, ce qu'elle reçoit, ce qu'elle renvoie et les codes d'erreur (400, 401, 403, 404, 409).
- [ ] 10\. Maquettes des écrans JavaFX, sur papier ou dans Figma : connexion, inscription, mes foyers, détail d'un foyer, invitations, rappels.

## Phase 2 : mise en place technique

Objectif de la phase : un squelette qui démarre, se teste et communique de bout en bout, sans aucune fonctionnalité métier.

- [ ] 11\. Créer un projet Maven multi-modules : un parent, un module `api` (Spring Boot) et un module `client` (JavaFX). Question pour toi : où mettre les DTO que les deux partagent ?
- [ ] 12\. Lancer la base avec `docker-compose`, et sortir les mots de passe de la configuration (variables d'environnement, fichier non versionné).
- [ ] 13\. Créer le schéma avec des scripts de migration versionnés (Flyway ou Liquibase) plutôt qu'avec la génération automatique de JPA.
- [ ] 14\. Squelette de l'API : une route `/health`, une gestion d'erreurs commune qui renvoie toujours le même format JSON, et un premier test qui passe.
- [ ] 15\. Squelette du client : une fenêtre, la navigation entre écrans, et un appel à `/health` qui affiche « API connectée ».
- [ ] 16\. Intégration continue avec GitHub Actions : compilation et tests à chaque push.

## Phase 3 : fonctionnalités une par une

Chaque étape suit le même cycle : API, tests des règles concernées, écran JavaFX, fusion dans `main`. L'ordre va du socle vers ce qui en dépend.

- [ ] 17\. Inscription avec mot de passe haché (BCrypt) et code utilisateur généré (F1, RG1, RG2, RG3)
- [ ] 18\. Connexion et déconnexion avec jeton JWT (Spring Security) (F2, F3, RG4)
- [ ] 19\. Voir mon profil et mon code utilisateur (F4)
- [ ] 20\. Créer un foyer et lister mes foyers avec mon rôle (F5, F6, RG5, RG6, RG11)
- [ ] 21\. Ajouter et retirer un enfant ou un animal (F11, RG10)
- [ ] 22\. Inviter par code, voir, accepter ou refuser ses invitations (F9, F10, RG12 à RG17)
- [ ] 23\. Nommer ou retirer un gestionnaire, retirer ou exclure un membre (F12, F13, F14, RG7, RG9)
- [ ] 24\. Transférer la propriété et quitter un foyer (F7, F8, RG8)
- [ ] 25\. Créer, voir, modifier et supprimer des rappels selon les droits (F15 à F18, RG18 à RG20)

Avant l'étape 17, règle la question ouverte du cahier des charges sur le format du code utilisateur.

## Phase 4 : interface, finition et sortie de la V1

- [ ] 26\. Harmoniser l'interface : une feuille CSS commune, des couleurs et une typographie fixes, un écran d'accueil qui donne envie (F19).
- [ ] 27\. Ajouter les onglets Calendrier et Messagerie, vides (F20).
- [ ] 28\. Gérer les erreurs côté client : API injoignable, session expirée (401), action interdite (403), avec des messages compréhensibles.
- [ ] 29\. Vérifier que chaque règle RG1 à RG20 a au moins un test, mesurer la couverture (JaCoCo), découper les classes trop longues.
- [ ] 30\. Compléter le README : but du projet, architecture, technologies, installation, lancement de l'API et du client, lancement des tests, captures d'écran.
- [ ] 31\. Publier la version : un tag `v1.0.0` et une release GitHub avec la liste des fonctionnalités.
