# Diagramme de classes – Kinly V1

Étape 6 de la feuille de route. Source : [`diagramme-de-classes.puml`](diagramme-de-classes.puml) (PlantUML), image générée : [`diagramme-de-classes.svg`](diagramme-de-classes.svg).

![Diagramme de classes](diagramme-de-classes.svg)

Ce diagramme décrit le **domaine** (les entités métier), pas encore les classes techniques (contrôleurs, services, DTO).

## Décision principale : utilisateurs, enfants et animaux

**Problème.** Un foyer contient des utilisateurs qui ont un rôle, mais aussi des enfants et des animaux sans compte. Le cahier des charges demande aussi de ne pas bloquer le cas d'un enfant qui crée un compte plus tard.

**Options étudiées.**

| Option | Principe | Limite |
| --- | --- | --- |
| A. Héritage | `Personne` abstraite, filles `Utilisateur`, `Enfant`, `Animal` | Un enfant qui crée un compte devrait changer de classe : un objet (et une ligne en base) ne change pas de type. |
| B. Composition | `Personne` possède 0 ou 1 `Compte` | Il faut vérifier par programme qu'une personne a un compte avant certaines actions. |
| C. Deux listes | Membres avec compte d'un côté, membres sans compte de l'autre | L'enfant doit être supprimé puis recréé : tous ses liens (rappels, futurs événements) cassent. Deux types de participants à gérer partout. |

**Choix : B, composition.** On applique le principe « préférer la composition à l'héritage ». Une `Personne` existe dans le foyer, qu'elle ait un compte ou non. Le jour où un enfant crée son compte, on **ajoute** un `Compte` à sa `Personne` existante : son identité et tous ses liens restent intacts, sans migration. Ce choix prépare aussi la suite (planning, événements) : un événement pourra concerner n'importe quelle `Personne`, avec ou sans compte.

## Les autres choix

**Le rôle est porté par `Appartenance`** (classe d'association entre `Personne` et `Foyer`). Une même personne peut être propriétaire d'un foyer et simple membre d'un autre (RG11). Le rôle est vide pour une personne sans compte (RG10).

**Les droits sont centralisés dans l'énumération `Role`** (`peutInviter()`, `peutModifierTousLesRappels()`…). Le tableau des droits du cahier des charges est écrit à un seul endroit, testable, au lieu d'être dispersé en `if` dans les services.

**Compte séparé de Personne.** Les données sensibles (e-mail, mot de passe haché) sont isolées : une personne sans compte n'a aucun champ d'authentification vide.

**Compositions** (losange plein) : un `Compte` n'existe pas sans sa `Personne`, un `Rappel` n'existe pas sans son `Foyer`. Supprimer le foyer supprime ses rappels.

## Règles de gestion visibles dans le modèle

| Règle | Où |
| --- | --- |
| RG1 : e-mail unique | `Compte.email {unique}` |
| RG2 : mot de passe haché | `Compte.motDePasseHache` |
| RG3 : code utilisateur unique | `Compte.codeUtilisateur {unique}` |
| RG6 : un seul propriétaire | Contrainte sur `Appartenance` (note) |
| RG10 : pas de rôle sans compte | `Appartenance.role [0..1]` |
| RG11 : plusieurs foyers, rôles différents | `Personne 1 — 0..* Appartenance` |
| RG14 : une seule invitation en attente | Contrainte sur `Invitation` (note) |
| RG15 : statuts d'invitation | `StatutInvitation` |
| RG18 : un rappel a un foyer et un auteur | `Rappel` → `Foyer` (1), `Rappel` → `Personne` (1) |

Les autres règles (RG4, RG5, RG7, RG8, RG9, RG12, RG13, RG16, RG17, RG19, RG20) sont du comportement : elles seront vérifiées dans les services de l'API et couvertes par des tests.

## Points laissés au modèle de données (étape 8)

- Comment garantir en base RG6 (un seul propriétaire) et RG14 (une seule invitation en attente) ?
- Que deviennent les rappels d'une personne qui quitte le foyer ? (question ouverte du cahier des charges)
