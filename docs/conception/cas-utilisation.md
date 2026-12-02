# Cas d'utilisation – Kinly V1

Étape 5 de la feuille de route. Source : [`cas-utilisation.puml`](cas-utilisation.puml) (PlantUML), image générée : [`cas-utilisation.svg`](cas-utilisation.svg).

![Diagramme de cas d'utilisation](cas-utilisation.svg)

## Acteurs

| Acteur | Qui est-ce ? |
| --- | --- |
| Visiteur | Personne sans compte, ou pas encore connectée. |
| Utilisateur | Personne connectée, même si elle n'appartient encore à aucun foyer. |
| Membre | Utilisateur qui appartient à un foyer donné. |
| Gestionnaire | Membre qui aide à gérer le foyer. |
| Propriétaire | Gestionnaire qui a créé le foyer ou en a reçu la propriété. Un seul par foyer. |

## Choix de conception

**Une chaîne de généralisations.** Utilisateur ← Membre ← Gestionnaire ← Propriétaire : chaque acteur hérite de tous les cas d'utilisation de l'acteur qu'il spécialise, comme `extends` en Java. Le tableau des droits du cahier des charges est cumulatif, et cette chaîne évite de relier trois fois le même cas (par exemple « Créer un rappel ») à trois acteurs.

**Le rôle dépend du foyer.** Membre, Gestionnaire et Propriétaire ne sont pas des types de personnes mais des rôles dans un foyer (RG11). La même personne peut être Propriétaire de son foyer et simple Membre du foyer familial. Ce point sera traduit dans le diagramme de classes par une classe d'appartenance qui porte le rôle.

**Utilisateur distinct de Membre.** Plusieurs actions ne dépendent d'aucun foyer : se déconnecter, voir son profil, créer un foyer, lister ses foyers, répondre à ses invitations. Un utilisateur qui vient de s'inscrire peut les faire sans être membre de quoi que ce soit.

**L'enfant et l'animal ne sont pas des acteurs.** Ils apparaissent dans le système (on les ajoute à un foyer) mais n'agissent jamais dessus (RG10).

**F19 et F20 ne sont pas des cas d'utilisation.** « Une interface claire et agréable » est une exigence de qualité, et les onglets Calendrier et Messagerie restent vides en V1 : aucun des deux ne décrit une action de l'utilisateur qui produit un résultat dans le système.

**La connexion est une condition préalable.** Tous les cas à partir de l'acteur Utilisateur supposent d'être connecté. On ne trace pas de lien `<<include>>` vers « Se connecter » depuis chaque cas : cela alourdirait le schéma sans rien apprendre de plus.

**Règles visibles ailleurs.** Les règles de gestion fines (RG7 : le propriétaire ne peut pas être exclu, RG9 : un gestionnaire ne retire pas un autre gestionnaire, RG19 et RG20 sur les rappels) ne se dessinent pas dans ce diagramme. Elles seront vérifiées dans la couche service de l'API et couvertes par des tests. Seule RG8 figure en note, car elle conditionne « Quitter le foyer » pour le propriétaire.

## Générer l'image

Avec le plugin *PlantUML Integration* d'IntelliJ, ou en ligne de commande :

```bash
java -jar plantuml.jar -tsvg docs/conception/cas-utilisation.puml
```
