# Règles de travail du projet Kinly

Ce projet suit les pratiques d'une équipe en entreprise, même s'il est développé par une seule personne.

## 1. Le cycle d'une tâche

```
Issue GitHub  →  branche  →  commits  →  Pull Request  →  relecture + tests  →  fusion dans main  →  suppression de la branche
```

1. **Une issue par tâche.** Chaque étape de la feuille de route devient une issue GitHub (ex. `#17 Inscription`). Elle est rangée dans le tableau du projet (*GitHub Projects*) : `À faire`, `En cours`, `En revue`, `Terminé`.
2. **Une branche par issue**, créée depuis un `main` à jour.
3. **Des petits commits**, chacun avec un message clair (voir plus bas).
4. **Une Pull Request (PR)** vers `main`, même en travaillant seul. On y relit son propre code, et l'intégration continue lance les tests.
5. **Fusion en « Squash and merge »** : la PR devient un seul commit propre sur `main`. La branche est ensuite supprimée.

## 2. La branche `main`

- `main` est **toujours stable** : elle compile, les tests passent, l'application démarre.
- On ne fait **jamais** de commit directement sur `main`. On passe toujours par une branche et une PR.
- `main` est protégée sur GitHub : fusion uniquement par Pull Request.

## 3. Nommer les branches

Format : `type/numero-description-courte` (en minuscules, mots séparés par des tirets)

| Type | Usage | Exemple |
| --- | --- | --- |
| `feature/` | nouvelle fonctionnalité | `feature/17-inscription` |
| `fix/` | correction d'un bug | `fix/42-crash-liste-foyers` |
| `docs/` | documentation uniquement | `docs/regles-git` |
| `refactor/` | réorganisation du code sans changer le comportement | `refactor/23-service-foyer` |
| `test/` | ajout ou correction de tests | `test/rg13-invitation-doublon` |
| `chore/` | configuration, dépendances, outils | `chore/maj-spring-boot` |
| `ci/` | intégration continue (GitHub Actions) | `ci/build-et-tests` |

Le numéro est celui de l'issue : il relie la branche à sa tâche.

## 4. Messages de commit : Conventional Commits

Format : `type(portée): description`

- **type** : `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `ci`, `build`, `style`
- **portée** (facultative) : le module touché, `api`, `client` ou `shared`
- **description** : en français, au présent, commence par un verbe, sans point final, 72 caractères maximum

Exemples :

```
feat(api): ajoute la route POST /api/auth/inscription
fix(client): affiche « API injoignable » quand le serveur est éteint
test(api): vérifie qu'un e-mail ne peut pas être utilisé deux fois (RG1)
docs: ajoute les règles Git au projet
chore: passe à Spring Boot 4.2.1
```

À éviter : `modif`, `fix`, `wip`, `update`, `test 2`…

Un commit fait **une seule chose**. Si le message a besoin d'un « et », c'est souvent qu'il faut deux commits.

Pour lier un commit ou une PR à une issue, on écrit `Closes #17` dans la description de la PR : l'issue se ferme toute seule à la fusion.

## 5. Versions

Les versions suivent le **versionnage sémantique** (`MAJEUR.MINEUR.CORRECTIF`) :

- `v1.0.0` : première version complète
- `v1.1.0` : nouvelle fonctionnalité
- `v1.0.1` : correction de bug

Chaque version publiée a un tag Git et une *Release* GitHub qui liste les changements.
