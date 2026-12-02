# Maquettes – Kinly V1

Étape 10 de la feuille de route. Maquettes des six écrans du client JavaFX, réalisées avant le développement des écrans FXML.

Les images ci-dessous sont la référence pour développer les écrans FXML. La toile de design d'origine (navigable, privée) : https://claude.ai/artifact/4BVZ8YBUFJ7TDRAWMzT6cA

## Écrans

| Écran | Fonctionnalités | Navigation |
| --- | --- | --- |
| 1. Connexion | F2, message générique en cas d'échec (RG4) | → Mes foyers, → Inscription |
| 2. Inscription | F1, e-mail déjà utilisé (RG1), mot de passe de 10 caractères minimum | → Mes foyers, → Connexion |
| 3. Mes foyers | F5, F6 : cartes des foyers avec le rôle de l'utilisateur, bouton « Créer un foyer » | → Détail d'un foyer |
| 4. Détail d'un foyer | F7, F9, F11, F12, F13, F14 : membres avec rôle, enfants et animaux sans compte, actions selon le rôle (RG7, RG9), aperçu des rappels | → Rappels, → Mes foyers |
| 5. Invitations | F10 : invitations en attente (Accepter / Refuser), historique, alertes d'invitation (RG12, RG13, RG14) | → Mes foyers |
| 6. Rappels | F15 à F18 : liste par date, formulaire de création, boutons selon les droits (RG19, RG20) | → Détail d'un foyer |

## Aperçu

### 1. Connexion
![Connexion](1-connexion.png)

### 2. Inscription
![Inscription](2-inscription.png)

### 3. Mes foyers
![Mes foyers](3-mes-foyers.png)

### 4. Détail d'un foyer
![Détail d'un foyer](4-detail-foyer.png)

### 5. Invitations
![Invitations](5-invitations.png)

### 6. Rappels
![Rappels](6-rappels.png)

## Charte

- **Mise en page** : barre latérale fixe (Mes foyers, Invitations, Calendrier et Messagerie « Bientôt » pour F20, profil et code utilisateur pour F4) et contenu principal.
- **Couleurs** : vert canard `#0F766E` (actions principales), fond `#F7F6F2`, texte `#1F2328`, orange `#C2410C` pour les notifications, rouge `#B42318` pour les actions destructrices.
- **Typographies** : Plus Jakarta Sans (titres), Inter (texte).
- **Accessibilité** : contrastes d'au moins 4,5:1 pour le texte, zones cliquables de 44 px minimum.

Ces choix serviront de base à la feuille CSS commune de JavaFX (étape 26).
