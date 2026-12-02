# Modèle logique des données – Kinly V1

Étape 8 de la feuille de route. Traduction du [diagramme de classes](diagramme-de-classes.md) en tables PostgreSQL ([choix de la base](choix-base-de-donnees.md)). Source : [`modele-de-donnees.puml`](modele-de-donnees.puml).

![Modèle logique des données](modele-de-donnees.svg)

Notation : `||` = exactement un, `o|` = zéro ou un, `o{` = zéro ou plusieurs, `|{` = un ou plusieurs. Un `*` devant une colonne indique `NOT NULL`.

## Passage des classes aux tables

| Classe | Table | Remarque |
| --- | --- | --- |
| `Personne` | `personne` | `type` stocké en texte avec une contrainte `CHECK`. |
| `Compte` | `compte` | La clé étrangère est côté `compte` (`personne_id UNIQUE`) : c'est le côté optionnel de la relation 1 – 0..1. |
| `Foyer` | `foyer` | |
| `Appartenance` | `appartenance` | Table de jointure enrichie entre `personne` et `foyer`. |
| `Invitation` | `invitation` | Deux clés étrangères vers `personne` : l'invité et celui qui invite. |
| `Rappel` | `rappel` | |
| Énumérations | Colonnes `VARCHAR` + `CHECK` | Plus simple à faire évoluer qu'un type `ENUM` PostgreSQL, et c'est ce que produit `@Enumerated(EnumType.STRING)` côté JPA. |

## Conventions

- Noms en `snake_case`, au singulier, sans accents.
- Clés primaires `id BIGINT GENERATED ALWAYS AS IDENTITY` : un identifiant technique, jamais un identifiant métier (on ne prend ni l'e-mail ni le code utilisateur comme clé, ils pourraient changer).
- Dates avec fuseau horaire : `TIMESTAMPTZ`.
- Clés étrangères nommées `<table>_id`.

## Règles de gestion garanties par la base

| Règle | Contrainte |
| --- | --- |
| RG1 : e-mail unique | Index unique sur `lower(email)` : `Paul@mail.fr` et `paul@mail.fr` sont le même compte. |
| RG3 : code utilisateur unique | `UNIQUE (code_utilisateur)` |
| RG6 : un seul propriétaire par foyer | Index unique partiel `(foyer_id) WHERE role = 'PROPRIETAIRE'` : impossible d'en avoir deux. « Au moins un » est garanti par le service (création du foyer et transfert dans la même transaction). |
| RG11 : une appartenance par couple | `UNIQUE (personne_id, foyer_id)` |
| RG14 : une seule invitation en attente | Index unique partiel `(foyer_id, invite_id) WHERE statut = 'EN_ATTENTE'` |
| RG15 : statuts d'invitation | `CHECK (statut IN ('EN_ATTENTE', 'ACCEPTEE', 'REFUSEE'))` |
| Cohérence d'une invitation | `CHECK ((statut = 'EN_ATTENTE') = (date_reponse IS NULL))` et `CHECK (invite_id <> invite_par_id)` |

Les règles qui dépendent de plusieurs tables (RG10 : pas de rôle sans compte, RG13 : déjà membre) restent vérifiées dans les services Java.

## Suppressions (`ON DELETE`)

| Lien | Comportement | Pourquoi |
| --- | --- | --- |
| `compte` → `personne` | `CASCADE` | Un compte n'existe pas sans sa personne (composition). |
| `appartenance`, `invitation`, `rappel` → `foyer` | `CASCADE` | Supprimer un foyer supprime tout son contenu. |
| `appartenance` → `personne` | `CASCADE` | |
| `rappel.auteur_id`, `invitation.*_id` → `personne` | `RESTRICT` | On ne supprime pas une personne qui a écrit des rappels ou reçu des invitations. |

## Question ouverte réglée : les rappels d'un membre qui part

Le cahier des charges demandait : que deviennent les rappels d'un membre qui quitte le foyer ? **Ils sont conservés.** Quitter un foyer supprime seulement l'**appartenance** : la `personne` existe toujours, donc `rappel.auteur_id` reste valide et le foyer garde l'historique (« Rappel créé par Paul »). C'est un bénéfice direct du choix Personne + Compte.

## Ébauche du script SQL

Le script définitif sera la première migration Flyway (étape 13, `V1__schema_initial.sql`).

```sql
CREATE TABLE personne (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    prenom         VARCHAR(50) NOT NULL,
    nom            VARCHAR(50),
    date_naissance DATE,
    type           VARCHAR(10) NOT NULL CHECK (type IN ('ADULTE', 'ENFANT', 'ANIMAL'))
);

CREATE TABLE compte (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    personne_id        BIGINT NOT NULL UNIQUE REFERENCES personne (id) ON DELETE CASCADE,
    email              VARCHAR(255) NOT NULL,
    mot_de_passe_hache VARCHAR(100) NOT NULL,
    code_utilisateur   VARCHAR(12) NOT NULL UNIQUE,
    date_creation      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX compte_email_unique ON compte (lower(email));

CREATE TABLE foyer (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    date_creation TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE appartenance (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    personne_id  BIGINT NOT NULL REFERENCES personne (id) ON DELETE CASCADE,
    foyer_id     BIGINT NOT NULL REFERENCES foyer (id) ON DELETE CASCADE,
    role         VARCHAR(12) CHECK (role IN ('PROPRIETAIRE', 'GESTIONNAIRE', 'MEMBRE')),
    date_arrivee TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (personne_id, foyer_id)
);
CREATE UNIQUE INDEX appartenance_un_proprietaire
    ON appartenance (foyer_id) WHERE role = 'PROPRIETAIRE';

CREATE TABLE invitation (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    foyer_id      BIGINT NOT NULL REFERENCES foyer (id) ON DELETE CASCADE,
    invite_id     BIGINT NOT NULL REFERENCES personne (id) ON DELETE RESTRICT,
    invite_par_id BIGINT NOT NULL REFERENCES personne (id) ON DELETE RESTRICT,
    statut        VARCHAR(10) NOT NULL DEFAULT 'EN_ATTENTE'
                  CHECK (statut IN ('EN_ATTENTE', 'ACCEPTEE', 'REFUSEE')),
    date_envoi    TIMESTAMPTZ NOT NULL DEFAULT now(),
    date_reponse  TIMESTAMPTZ,
    CHECK (invite_id <> invite_par_id),
    CHECK ((statut = 'EN_ATTENTE') = (date_reponse IS NULL))
);
CREATE UNIQUE INDEX invitation_une_en_attente
    ON invitation (foyer_id, invite_id) WHERE statut = 'EN_ATTENTE';

CREATE TABLE rappel (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    foyer_id      BIGINT NOT NULL REFERENCES foyer (id) ON DELETE CASCADE,
    auteur_id     BIGINT NOT NULL REFERENCES personne (id) ON DELETE RESTRICT,
    titre         VARCHAR(100) NOT NULL,
    description   TEXT,
    date_heure    TIMESTAMPTZ NOT NULL,
    date_creation TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX rappel_foyer_date ON rappel (foyer_id, date_heure);
```

L'index `rappel_foyer_date` accélère la requête la plus fréquente : « les rappels de ce foyer, triés par date ».

## Point encore ouvert

Le format de `code_utilisateur` (longueur, caractères) sera fixé avant l'étape 17 ; `VARCHAR(12)` laisse de la marge.
