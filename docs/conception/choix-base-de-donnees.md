# Choix de la base de données – Kinly V1

Étape 7 de la feuille de route. Ce document suit le format d'un **ADR** (*Architecture Decision Record*) : une décision, son contexte, les options étudiées et leurs conséquences.

- **Statut** : accepté
- **Date** : 2 décembre 2026
- **Décision** : **PostgreSQL**

## Contexte

Le choix doit découler des besoins métier, du volume de données et des exigences de performance, et non de l'habitude.

Ce que le [diagramme de classes](diagramme-de-classes.md) montre des données de Kinly :

| Besoin | Constat |
| --- | --- |
| Structure | Fixe et connue d'avance : comptes, personnes, foyers, appartenances, invitations, rappels. |
| Liens | Très reliées : presque chaque entité pointe vers une autre (clés étrangères). |
| Intégrité | Contraintes d'unicité à garantir par la base : e-mail (RG1), code utilisateur (RG3), une seule invitation en attente (RG14), un seul propriétaire par foyer (RG6). |
| Transactions | Accepter une invitation = changer son statut **et** créer une appartenance. Les deux doivent réussir ensemble ou pas du tout (atomicité). |
| Volume | Faible : quelques milliers de lignes, un seul serveur. Pas de besoin de scalabilité horizontale. |
| Évolution | L'application va grandir (planning, messagerie), mais par ajout de tables et de colonnes : c'est le rôle des scripts de migration (Flyway), pas un besoin de schéma flexible. |

## Étape 1 : relationnel ou NoSQL ?

Le NoSQL privilégie la vitesse, la scalabilité horizontale et la flexibilité du schéma, en relâchant une partie de la cohérence. Kinly a besoin de l'inverse : un schéma stable, beaucoup de jointures, des contraintes d'intégrité et des transactions **ACID**. Aucune des familles NoSQL ne correspond à un besoin réel de la V1 :

| Famille | Cas d'usage typique | Pertinent pour Kinly V1 ? |
| --- | --- | --- |
| Clé-valeur (Redis) | Cache, sessions | Non : l'authentification par JWT est sans état. |
| Document (MongoDB) | Catalogues, CMS, données de forme variable | Non : toutes les données ont la même forme. |
| Colonnes larges (Cassandra) | Séries temporelles, logs massifs | Non : volume faible. |
| Graphe (Neo4j) | Réseaux sociaux, recommandation | Non : les relations restent simples (personne – foyer). |

Sur un serveur unique, une base relationnelle garantit à la fois cohérence et disponibilité (système « CA » au sens du théorème CAP) : la tolérance au partitionnement n'est pas un sujet ici.

**→ Base relationnelle.**

## Étape 2 : quel moteur relationnel ?

| Critère | MySQL | MariaDB | PostgreSQL |
| --- | --- | --- | --- |
| Respect du standard SQL | Bon | Bon | Très bon, réputé strict |
| Index unique partiel (RG14) | Non | Non | **Oui** |
| Contraintes `CHECK` | Oui (depuis 8.0.16) | Oui | Oui |
| Spring Boot, Flyway, Docker | Oui | Oui | Oui |
| Licence | GPL, propriété d'Oracle | GPL, communautaire | PostgreSQL License (très permissive), communautaire |
| Déjà utilisé par Vincent | Oui (GestTravaux) | Non | Non |
| Extensions pour la suite | Limitées | Limitées | Nombreuses (PostGIS pour la géolocalisation…) |

**Le critère décisif est RG14** : « une seule invitation EN_ATTENTE par foyer et par invité », alors qu'on peut garder plusieurs invitations REFUSÉES pour le même couple. C'est une unicité **conditionnelle**. PostgreSQL la garantit directement :

```sql
CREATE UNIQUE INDEX une_invitation_en_attente
    ON invitation (foyer_id, invite_id)
    WHERE statut = 'EN_ATTENTE';
```

Avec MySQL ou MariaDB, il faudrait une astuce (colonne calculée qui vaut `NULL` hors attente) ou une vérification uniquement en Java, qui laisse passer des doublons si deux requêtes arrivent en même temps. Le même mécanisme servira pour RG6 (un seul `PROPRIETAIRE` par foyer).

## Décision

**PostgreSQL**, parce que :

1. les données de Kinly sont structurées, très reliées et soumises à des transactions : c'est le terrain du relationnel ;
2. PostgreSQL garantit dans la base elle-même des règles de gestion que MySQL et MariaDB ne savent garantir qu'en Java (index partiels pour RG6 et RG14) ;
3. il est libre, très utilisé avec Spring Boot et offre des extensions utiles pour la suite.

Ce choix n'est pas fait par habitude : MySQL était l'option familière.

## Conséquences

- La base tourne dans un conteneur Docker (`docker-compose`, étape 12), avec des identifiants hors du code source.
- Le schéma est créé et versionné par des scripts Flyway (étape 13), pas par la génération automatique de JPA.
- Les règles RG1, RG3, RG6 et RG14 sont garanties **deux fois** : dans le service Java (pour renvoyer un message clair) et dans la base (pour qu'aucun doublon ne passe, même en cas d'accès concurrent).
- Les tests d'intégration utiliseront un vrai PostgreSQL (Testcontainers) plutôt qu'une base en mémoire comme H2, pour tester les index partiels.
- Évolution possible : si un besoin de cache ou de temps réel apparaît (messagerie), on pourra ajouter un second moteur spécialisé (Redis par exemple) : c'est la *persistance polyglotte*.
