# Cahier des charges – Appli de gestion de foyer (V1)

Nov 27, 2026 · @Will

## 1. Contexte et objectif

L'application permet à chacun, seul, en famille ou en vacances, d'organiser la vie de ses foyers au même endroit. La V1 est une application de bureau Java qui couvre les comptes, les foyers, les membres, les rôles, les invitations et les rappels.

Une personne peut appartenir à plusieurs foyers et avoir un rôle différent dans chacun. Exemple : elle gère son propre foyer et n'est que simple membre du foyer familial. Un foyer peut aussi contenir des membres sans compte, comme des enfants ou des animaux.

Le projet sert aussi de vitrine technique : code propre, testé, sécurisé et documenté, publié sur GitHub.

## 2. Acteurs et rôles

Le rôle n'est pas porté par la personne mais par son appartenance à un foyer. Les membres sans compte n'ont pas de rôle.

| Action | Propriétaire | Gestionnaire | Membre |
| --- | --- | --- | --- |
| Voir le foyer, ses membres et ses rappels | Oui | Oui | Oui |
| Créer un rappel | Oui | Oui | Oui |
| Modifier ou supprimer ses propres rappels | Oui | Oui | Oui |
| Modifier ou supprimer les rappels des autres | Oui | Oui | Non |
| Inviter un utilisateur | Oui | Oui | Non |
| Ajouter ou retirer un enfant ou un animal | Oui | Oui | Non |
| Retirer un simple membre | Oui | Oui | Non |
| Nommer ou retirer un gestionnaire | Oui | Non | Non |
| Exclure n'importe quel membre | Oui | Non | Non |
| Transférer le rôle de propriétaire | Oui | Non | Non |
| Quitter le foyer | Après transfert | Oui | Oui |

- **Visiteur** : personne sans compte qui ouvre l'application. Il peut seulement créer un compte ou se connecter.
- **Propriétaire** : créateur du foyer. Il y en a un seul par foyer et il ne peut pas être exclu.
- **Gestionnaire** : aide le propriétaire à faire vivre le foyer.
- **Membre** : participe au foyer sans le gérer.
- **Membre sans compte** (enfant, animal) : apparaît dans le foyer mais ne se connecte pas.

## 3. Fonctionnalités de la V1

Chaque fonctionnalité est écrite sous la forme « En tant que…, je veux… afin de… ». L'ordre correspond à l'ordre de développement conseillé.

**Compte**

- [ ] F1. En tant que visiteur, je veux créer un compte (nom, prénom, e-mail, mot de passe) afin d'utiliser l'application.
- [ ] F2. En tant que visiteur, je veux me connecter avec mon e-mail et mon mot de passe afin d'accéder à mes foyers.
- [ ] F3. En tant qu'utilisateur, je veux me déconnecter afin de protéger mon compte sur un poste partagé.
- [ ] F4. En tant qu'utilisateur, je veux voir mon code utilisateur afin de le donner à quelqu'un qui veut m'inviter.

**Foyers**

- [ ] F5. En tant qu'utilisateur, je veux créer un foyer afin d'en devenir propriétaire.
- [ ] F6. En tant qu'utilisateur, je veux voir la liste de mes foyers avec mon rôle dans chacun afin de passer de l'un à l'autre.
- [ ] F7. En tant que membre, je veux quitter un foyer afin de ne plus en faire partie.
- [ ] F8. En tant que propriétaire, je veux transférer mon rôle à un autre membre avec compte afin de pouvoir quitter le foyer.

**Invitations**

- [ ] F9. En tant que gestionnaire, je veux inviter un utilisateur grâce à son code afin qu'il rejoigne le foyer.
- [ ] F10. En tant qu'utilisateur, je veux voir mes invitations dans un onglet Invitations afin de les accepter ou de les refuser.

**Membres et rôles**

- [ ] F11. En tant que gestionnaire, je veux ajouter un enfant ou un animal afin qu'il apparaisse dans le foyer.
- [ ] F12. En tant que gestionnaire, je veux retirer un simple membre afin de garder le foyer à jour.
- [ ] F13. En tant que propriétaire, je veux nommer ou retirer un gestionnaire afin de partager la gestion.
- [ ] F14. En tant que propriétaire, je veux exclure n'importe quel membre afin de garder le contrôle de mon foyer.

**Rappels**

- [ ] F15. En tant que membre, je veux créer un rappel (titre, description, date et heure) afin que le foyer n'oublie rien.
- [ ] F16. En tant que membre, je veux voir les rappels du foyer afin de savoir ce qui arrive.
- [ ] F17. En tant qu'auteur d'un rappel, je veux le modifier ou le supprimer afin de le corriger.
- [ ] F18. En tant que gestionnaire, je veux modifier ou supprimer n'importe quel rappel du foyer afin de le garder propre.

**Interface**

- [ ] F19. En tant qu'utilisateur, je veux une interface claire et agréable afin d'avoir envie d'utiliser l'application.
- [ ] F20. En tant qu'utilisateur, je veux voir les onglets Calendrier et Messagerie, vides pour l'instant, afin de savoir ce qui arrive ensuite.

## 4. Règles de gestion

Chaque règle est numérotée pour pouvoir lui associer au moins un test.

**Comptes**

- RG1. L'adresse e-mail est unique : deux comptes ne peuvent pas avoir la même.
- RG2. Le mot de passe n'est jamais stocké en clair. Il est haché avec un algorithme adapté (par exemple BCrypt).
- RG3. Chaque utilisateur reçoit un code utilisateur unique à la création de son compte. Le format et le mode de génération restent à définir (voir Questions ouvertes).
- RG4. Un échec de connexion affiche un message générique qui ne dit pas si c'est l'e-mail ou le mot de passe qui est faux.

**Foyers et rôles**

- RG5. Le créateur d'un foyer en devient automatiquement le propriétaire.
- RG6. Un foyer a toujours exactement un propriétaire.
- RG7. Le propriétaire ne peut pas être exclu.
- RG8. Le propriétaire ne peut pas quitter le foyer tant qu'il n'a pas transféré son rôle à un membre avec compte. Après le transfert, il devient gestionnaire.
- RG9. Un gestionnaire peut retirer un simple membre, mais pas un autre gestionnaire.
- RG10. Les membres sans compte (enfant, animal) n'ont pas de rôle et ne peuvent rien faire dans l'application.
- RG11. Une même personne peut appartenir à plusieurs foyers, avec un rôle différent dans chacun.

**Invitations**

- RG12. On invite un utilisateur en saisissant son code utilisateur. Un code inconnu affiche une alerte.
- RG13. Si la personne est déjà membre du foyer, l'invitation est refusée et une alerte prévient celui qui invite.
- RG14. Si une invitation est déjà en attente pour cette personne dans ce foyer, aucune nouvelle invitation n'est créée et une alerte prévient celui qui invite.
- RG15. Une invitation a un statut : EN\_ATTENTE, ACCEPTEE ou REFUSEE.
- RG16. Une invitation n'expire pas. Elle reste en attente tant que la personne ne l'a ni acceptée ni refusée.
- RG17. Accepter une invitation ajoute la personne au foyer avec le rôle Membre.

**Rappels**

- RG18. Un rappel appartient à un foyer et a un auteur.
- RG19. Un membre ne peut modifier ou supprimer que ses propres rappels.
- RG20. Le propriétaire et les gestionnaires peuvent modifier ou supprimer tous les rappels du foyer.

## 5. Contraintes non fonctionnelles

- **Sécurité** : mots de passe hachés (RG2), identifiants de la base hors du code source (fichier non versionné ou variables d'environnement), droits vérifiés dans la couche service et pas seulement dans l'interface.
- **Tests** : tests unitaires dès la première fonctionnalité. Chaque règle de gestion (RG1 à RG20) a au moins un test. Les tests passent avant chaque commit sur la branche principale.
- **Qualité du code** : architecture en couches (interface, services, accès aux données, entités), classes courtes avec une seule responsabilité, nommage clair et cohérent.
- **Base de données** : choix justifié par écrit à l'étape 3 du plan, schéma créé par script et versionné avec le projet.
- **Documentation** : un README qui explique le but du projet, les technologies, comment l'installer, le lancer et lancer les tests.
- **Versionnement** : dépôt GitHub dès le début, commits petits et explicites, aucun mot de passe ni fichier généré (dossier `target`) dans le dépôt.
- **Interface** : cohérente d'un écran à l'autre, messages d'erreur compréhensibles par un utilisateur non technique.

## 6. Hors périmètre de la V1

Ces éléments ne sont volontairement pas développés en V1. Les onglets Calendrier et Messagerie existent dans l'interface mais restent vides.

- Calendrier du foyer et calendrier personnel
- Messagerie de foyer, simple puis en temps réel
- Listes de courses, tâches, dépenses partagées, stock, documents
- Rejoindre un foyer avec un code de foyer
- Rôles personnalisés par foyer
- Foyers temporaires (vacances)
- Transformer un enfant déclaré en membre avec compte
- API client-serveur et application mobile

## 7. Questions ouvertes

- [ ] Code utilisateur : quel format (longueur, chiffres et lettres) et qui le génère (l'application ou la base) ? Comment garantir qu'il reste unique ?
- [ ] Après un refus, peut-on réinviter la même personne ?
- [ ] Un membre exclu ou parti peut-il être réinvité ?
- [x] Que deviennent les rappels d'un membre qui quitte le foyer : supprimés ou conservés ? → Réglé : conservés (voir docs/conception/modele-de-donnees.md).
- [x] Comment représenter utilisateur, enfant et animal sans bloquer le cas d'un enfant qui crée un compte plus tard ? (à traiter à l'étape 2, modélisation) → Réglé : une Personne possède 0 ou 1 Compte (voir docs/conception/diagramme-de-classes.md).
