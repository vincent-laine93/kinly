# Contrat de l'API REST – Kinly V1

Étape 9 de la feuille de route. Ce contrat est écrit **avant** le code : l'API et le client JavaFX (puis l'appli mobile) s'appuient dessus pour parler le même langage.

## Conventions générales

- **Préfixe** : toutes les routes commencent par `/api`.
- **Format** : JSON en entrée et en sortie, en UTF-8. Les dates suivent la norme ISO 8601 (`2026-12-24T18:30:00+01:00`).
- **Noms** : ressources au pluriel, en minuscules, avec des tirets (`/membres-sans-compte`). Champs JSON en `camelCase`.
- **Authentification** : un jeton JWT obtenu à la connexion, envoyé à chaque requête dans l'en-tête `Authorization: Bearer <jeton>`. Toutes les routes l'exigent, sauf `/api/health`, `/api/auth/inscription` et `/api/auth/connexion`.
- **Utilisateur courant** : il est toujours déduit du jeton, jamais d'un paramètre. Un client ne peut pas dire « je suis la personne 12 ».
- **Droits** : vérifiés dans les services de l'API (RG7, RG9, RG19, RG20…), jamais seulement dans l'interface.

## Codes de réponse

| Code | Signification | Exemple |
| --- | --- | --- |
| `200 OK` | Lecture ou modification réussie | Lister ses foyers |
| `201 Created` | Ressource créée (en-tête `Location` vers elle) | Créer un rappel |
| `204 No Content` | Suppression réussie, rien à renvoyer | Retirer un membre |
| `400 Bad Request` | Données invalides (champ manquant, format) | Mot de passe trop court |
| `401 Unauthorized` | Pas de jeton, jeton invalide ou expiré | Session expirée |
| `403 Forbidden` | Connecté, mais pas le droit | Un membre veut inviter |
| `404 Not Found` | La ressource n'existe pas, ou on n'a pas à savoir qu'elle existe | Foyer inconnu |
| `409 Conflict` | La requête est valide mais contredit l'état actuel | E-mail déjà utilisé |

## Format d'erreur commun

Toutes les erreurs ont le même format, celui de la norme **RFC 9457** (*Problem Details*), géré nativement par Spring (`ProblemDetail`). On y ajoute un champ `code` stable, que le client utilise pour afficher le bon message, et la liste des champs invalides pour les erreurs 400.

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Une invitation est déjà en attente pour cette personne.",
  "instance": "/api/foyers/4/invitations",
  "code": "INVITATION_DEJA_EN_ATTENTE"
}
```

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Certains champs sont invalides.",
  "code": "VALIDATION",
  "erreurs": [
    { "champ": "email", "message": "doit être une adresse e-mail valide" }
  ]
}
```

## Vue d'ensemble

| Méthode | URL | Fonctionnalité | Qui |
| --- | --- | --- | --- |
| `GET` | `/api/health` | État de l'API | Tous |
| `POST` | `/api/auth/inscription` | F1 | Visiteur |
| `POST` | `/api/auth/connexion` | F2 | Visiteur |
| `GET` | `/api/moi` | F4 | Utilisateur |
| `GET` | `/api/foyers` | F6 | Utilisateur |
| `POST` | `/api/foyers` | F5 | Utilisateur |
| `GET` | `/api/foyers/{foyerId}` | F16 | Membre |
| `POST` | `/api/foyers/{foyerId}/transfert` | F8 | Propriétaire |
| `DELETE` | `/api/foyers/{foyerId}/membres/moi` | F7 | Membre |
| `POST` | `/api/foyers/{foyerId}/membres-sans-compte` | F11 | Gestionnaire |
| `PUT` | `/api/foyers/{foyerId}/membres/{personneId}/role` | F13 | Propriétaire |
| `DELETE` | `/api/foyers/{foyerId}/membres/{personneId}` | F11, F12, F14 | Gestionnaire |
| `POST` | `/api/foyers/{foyerId}/invitations` | F9 | Gestionnaire |
| `GET` | `/api/invitations` | F10 | Utilisateur |
| `POST` | `/api/invitations/{invitationId}/acceptation` | F10 | Invité |
| `POST` | `/api/invitations/{invitationId}/refus` | F10 | Invité |
| `GET` | `/api/foyers/{foyerId}/rappels` | F16 | Membre |
| `POST` | `/api/foyers/{foyerId}/rappels` | F15 | Membre |
| `PUT` | `/api/foyers/{foyerId}/rappels/{rappelId}` | F17, F18 | Auteur ou Gestionnaire |
| `DELETE` | `/api/foyers/{foyerId}/rappels/{rappelId}` | F17, F18 | Auteur ou Gestionnaire |

« Gestionnaire » inclut le propriétaire, et « Membre » inclut les deux autres rôles, comme dans le [diagramme de cas d'utilisation](cas-utilisation.md).

## Décisions de conception

**1. Pas de route de déconnexion (F3).** Le JWT est *sans état* : le serveur ne garde aucune session. Se déconnecter, c'est **supprimer le jeton côté client**. Contrepartie : un jeton volé reste valable jusqu'à son expiration, d'où une durée de vie courte (1 heure). Une liste de révocation pourra être ajoutée plus tard si besoin.

**2. Un foyer dont on n'est pas membre renvoie `404`, pas `403`.** Un `403` confirmerait que le foyer n°57 existe : on ne divulgue pas l'existence de données qui ne nous concernent pas. Le `403` est réservé au cas « tu es membre, mais ton rôle ne le permet pas ».

**3. Les réponses aux invitations sont des actions (`/acceptation`, `/refus`).** L'alternative serait `PATCH /api/invitations/{id}` avec `{"statut": "ACCEPTEE"}`. Mais accepter n'est pas un simple changement de champ : cela crée aussi une appartenance (RG17), dans une transaction. Une route par action rend l'intention explicite et évite qu'un client tente `{"statut": "EN_ATTENTE"}`.

**4. Les routes sont imbriquées sous le foyer** quand la ressource n'existe pas sans lui (`/foyers/{id}/rappels`). Les invitations reçues font exception : on les consulte depuis son propre compte, tous foyers confondus (`/api/invitations`).

**5. On expose des DTO, jamais les entités JPA.** Le mot de passe haché ou les relations internes ne sortent jamais de l'API. Les DTO décrits ci-dessous sont ceux que le client reçoit.

## Détail des routes

### Authentification et profil

#### `POST /api/auth/inscription` (F1, RG1, RG2, RG3)

Requête :
```json
{ "prenom": "Paul", "nom": "Martin", "email": "paul@mail.fr", "motDePasse": "••••••••••" }
```

Réponse `201` :
```json
{ "id": 12, "prenom": "Paul", "nom": "Martin", "email": "paul@mail.fr", "codeUtilisateur": "K7P2-9QXM" }
```

| Erreur | `code` | Cas |
| --- | --- | --- |
| `400` | `VALIDATION` | Champ manquant, e-mail invalide, mot de passe de moins de 10 caractères |
| `409` | `EMAIL_DEJA_UTILISE` | RG1 |

#### `POST /api/auth/connexion` (F2, RG4)

Requête : `{ "email": "paul@mail.fr", "motDePasse": "••••••••••" }`

Réponse `200` :
```json
{ "jeton": "eyJhbGciOi...", "type": "Bearer", "expireLe": "2026-12-02T19:00:00+01:00" }
```

| Erreur | `code` | Cas |
| --- | --- | --- |
| `400` | `VALIDATION` | Champ manquant |
| `401` | `IDENTIFIANTS_INVALIDES` | E-mail inconnu **ou** mauvais mot de passe : même message dans les deux cas (RG4) |

#### `GET /api/moi` (F4)

Réponse `200` : même format que la réponse d'inscription, avec le `codeUtilisateur`.

Erreur : `401`.

### Foyers

#### `GET /api/foyers` (F6, RG11)

Réponse `200` :
```json
[
  { "id": 4, "nom": "Appart Paul", "monRole": "PROPRIETAIRE", "nombreMembres": 2 },
  { "id": 7, "nom": "Famille Martin", "monRole": "MEMBRE", "nombreMembres": 6 }
]
```

#### `POST /api/foyers` (F5, RG5)

Requête : `{ "nom": "Appart Paul" }`

Réponse `201` : `{ "id": 4, "nom": "Appart Paul", "monRole": "PROPRIETAIRE", "nombreMembres": 1 }`

Erreur : `400 VALIDATION` (nom vide ou de plus de 100 caractères).

#### `GET /api/foyers/{foyerId}` (F16)

Réponse `200` :
```json
{
  "id": 7,
  "nom": "Famille Martin",
  "monRole": "MEMBRE",
  "membres": [
    { "personneId": 3, "prenom": "Anne", "nom": "Martin", "type": "ADULTE", "role": "PROPRIETAIRE", "aUnCompte": true },
    { "personneId": 12, "prenom": "Paul", "nom": "Martin", "type": "ADULTE", "role": "MEMBRE", "aUnCompte": true },
    { "personneId": 15, "prenom": "Lucas", "nom": "Martin", "type": "ENFANT", "role": null, "aUnCompte": false },
    { "personneId": 16, "prenom": "Pixel", "nom": null, "type": "ANIMAL", "role": null, "aUnCompte": false }
  ]
}
```

Erreur : `404 FOYER_INTROUVABLE` (inexistant ou pas membre).

#### `POST /api/foyers/{foyerId}/transfert` (F8, RG6, RG8)

Requête : `{ "nouveauProprietaireId": 12 }`

Réponse `200` : le foyer, comme `GET /api/foyers/{foyerId}`. L'ancien propriétaire devient gestionnaire (RG8).

| Erreur | `code` | Cas |
| --- | --- | --- |
| `403` | `ACTION_INTERDITE` | Pas propriétaire |
| `404` | `FOYER_INTROUVABLE`, `MEMBRE_INTROUVABLE` | |
| `409` | `MEMBRE_SANS_COMPTE` | La cible est un enfant ou un animal |

#### `DELETE /api/foyers/{foyerId}/membres/moi` (F7, RG8)

Réponse `204`. Les rappels de la personne restent dans le foyer.

| Erreur | `code` | Cas |
| --- | --- | --- |
| `404` | `FOYER_INTROUVABLE` | |
| `409` | `PROPRIETAIRE_DOIT_TRANSFERER` | RG8 |

### Membres et rôles

#### `POST /api/foyers/{foyerId}/membres-sans-compte` (F11, RG10)

Requête : `{ "prenom": "Lucas", "nom": "Martin", "dateNaissance": "2018-05-14", "type": "ENFANT" }` (`type` : `ENFANT` ou `ANIMAL`)

Réponse `201` : le membre, au format de la liste `membres` ci-dessus.

Erreurs : `400 VALIDATION`, `403 ACTION_INTERDITE` (simple membre), `404 FOYER_INTROUVABLE`.

#### `PUT /api/foyers/{foyerId}/membres/{personneId}/role` (F13)

Requête : `{ "role": "GESTIONNAIRE" }` (`GESTIONNAIRE` ou `MEMBRE` : le rôle propriétaire passe uniquement par le transfert)

Réponse `200` : le membre mis à jour.

| Erreur | `code` | Cas |
| --- | --- | --- |
| `400` | `VALIDATION` | Rôle inconnu ou `PROPRIETAIRE` |
| `403` | `ACTION_INTERDITE` | Pas propriétaire |
| `404` | `FOYER_INTROUVABLE`, `MEMBRE_INTROUVABLE` | |
| `409` | `MEMBRE_SANS_COMPTE` | RG10 |

#### `DELETE /api/foyers/{foyerId}/membres/{personneId}` (F11, F12, F14, RG7, RG9)

Retire un enfant, un animal, un simple membre, ou exclut un membre. Réponse `204`. Un enfant ou un animal retiré de son dernier foyer est supprimé.

| Erreur | `code` | Cas |
| --- | --- | --- |
| `403` | `ACTION_INTERDITE` | Simple membre ; gestionnaire qui vise un gestionnaire (RG9) ; quiconque vise le propriétaire (RG7) |
| `404` | `FOYER_INTROUVABLE`, `MEMBRE_INTROUVABLE` | |

### Invitations

#### `POST /api/foyers/{foyerId}/invitations` (F9, RG12, RG13, RG14)

Requête : `{ "codeUtilisateur": "K7P2-9QXM" }`

Réponse `201` :
```json
{ "id": 31, "foyer": { "id": 7, "nom": "Famille Martin" }, "invite": { "prenom": "Paul", "nom": "Martin" }, "statut": "EN_ATTENTE", "dateEnvoi": "2026-12-02T17:20:00+01:00" }
```

| Erreur | `code` | Cas |
| --- | --- | --- |
| `400` | `VALIDATION` | Code vide |
| `403` | `ACTION_INTERDITE` | Simple membre |
| `404` | `CODE_UTILISATEUR_INCONNU` | RG12 |
| `409` | `DEJA_MEMBRE` | RG13 |
| `409` | `INVITATION_DEJA_EN_ATTENTE` | RG14 |

#### `GET /api/invitations` (F10)

Paramètre facultatif : `?statut=EN_ATTENTE` (par défaut).

Réponse `200` :
```json
[
  { "id": 31, "foyer": { "id": 7, "nom": "Famille Martin" }, "invitePar": { "prenom": "Anne", "nom": "Martin" }, "statut": "EN_ATTENTE", "dateEnvoi": "2026-12-02T17:20:00+01:00" }
]
```

#### `POST /api/invitations/{invitationId}/acceptation` (F10, RG17)

Réponse `200` : le foyer rejoint, au format de `GET /api/foyers` (avec `"monRole": "MEMBRE"`).

#### `POST /api/invitations/{invitationId}/refus` (F10)

Réponse `204`.

Erreurs communes aux deux : `404 INVITATION_INTROUVABLE` (inexistante ou adressée à quelqu'un d'autre), `409 INVITATION_DEJA_TRAITEE`.

### Rappels

Format d'un rappel :
```json
{
  "id": 88,
  "titre": "Rendez-vous dentiste",
  "description": "Lucas, cabinet du Dr Roux",
  "dateHeure": "2026-12-10T16:30:00+01:00",
  "auteur": { "personneId": 12, "prenom": "Paul" },
  "modifiable": true
}
```

`modifiable` indique au client s'il doit afficher les boutons Modifier et Supprimer. L'API revérifie quand même les droits à chaque requête.

#### `GET /api/foyers/{foyerId}/rappels` (F16)

Paramètres facultatifs : `?depuis=2026-12-01T00:00:00Z&jusqua=2026-12-31T23:59:59Z`. Tri par `dateHeure` croissante.

Réponse `200` : une liste de rappels. Erreur : `404 FOYER_INTROUVABLE`.

#### `POST /api/foyers/{foyerId}/rappels` (F15, RG18)

Requête : `{ "titre": "Rendez-vous dentiste", "description": "…", "dateHeure": "2026-12-10T16:30:00+01:00" }`

Réponse `201` : le rappel. Erreurs : `400 VALIDATION`, `404 FOYER_INTROUVABLE`.

#### `PUT /api/foyers/{foyerId}/rappels/{rappelId}` (F17, F18, RG19, RG20)

Requête et réponse `200` : comme la création.

#### `DELETE /api/foyers/{foyerId}/rappels/{rappelId}` (F17, F18, RG19, RG20)

Réponse `204`.

Erreurs communes : `400 VALIDATION` (modification), `403 ACTION_INTERDITE` (simple membre qui vise le rappel d'un autre, RG19), `404 FOYER_INTROUVABLE`, `404 RAPPEL_INTROUVABLE`.

## Suite

Ce contrat sera transformé en documentation interactive **OpenAPI / Swagger UI** (springdoc-openapi), générée à partir du code, pendant la phase 2. Le format du `codeUtilisateur` (ici `K7P2-9QXM` à titre d'exemple) sera fixé avant l'étape 17.
