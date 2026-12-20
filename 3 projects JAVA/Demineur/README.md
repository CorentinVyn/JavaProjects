# Démineur : édition « Pouvoirs »

Pour le 3ᵉ projet JavaFX (sujet au choix), j'ai choisi de faire un **démineur avec des pouvoirs et une jauge de combo**. C'est un jeu accessible pour mon niveau en Java, qui m'a quand même permis d'aller un peu plus loin que le démineur classique.

Les règles de base restent les mêmes. Le **système de combo** et les deux **pouvoirs** (sonar et bouclier) rendent les parties plus dynamiques, et j'ai ajouté pas mal d'animations (ondes de choc, particules, tremblements d'écran…).

---

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Règles du jeu](#règles-du-jeu)
- [Commandes](#commandes)
- [Installation et lancement](#installation-et-lancement)
- [Structure du projet](#structure-du-projet)
- [Choix techniques](#choix-techniques)

---

## Fonctionnalités

- Trois niveaux de difficulté :

  | Niveau | Grille  | Mines |
  |--------|---------|-------|
  | Facile | 9 × 9   | 10    |
  | Normal | 12 × 12 | 22    |
  | Expert | 16 × 16 | 45    |

- **Premier clic toujours sûr** : les mines sont placées *après* le premier clic, jamais sur la case cliquée ni sur ses 8 voisines.
- **Révélation en cascade** des zones vides.
- Compteur de mines restantes et chronomètre.
- **Jauge de combo** qui se remplit quand on joue et qui se vide si on reste inactif.
- **Pouvoirs** achetables avec la jauge : *Sonar* et *Bouclier*.
- Animations : apparition des cases, chute des drapeaux, explosions en chaîne, feu d'artifice à la victoire.

## Règles du jeu

Le but est de découvrir toutes les cases qui ne contiennent pas de mine. Chaque chiffre indique le nombre de mines parmi les 8 cases voisines.

### La jauge de combo (0 à 100)

| Action                        | Gain       |
|-------------------------------|------------|
| Découvrir une case            | +10        |
| Déclencher une cascade        | +18        |
| Poser un drapeau (1 fois/case)| +3         |

Après **5 secondes sans action**, la jauge commence à se vider, il faut donc garder le rythme.

### Les pouvoirs

- **Sonar (coût : 45)** : on choisit une case, et le jeu affiche le **nombre de mines cachées dans la zone 5 × 5** autour d'elle. Le sonar ne révèle aucune case : c'est au joueur de faire la déduction. Le résultat reste affiché sur le plateau sous forme de trace. Il est utilisable seulement après le premier clic.
- **Bouclier (coût : 75)** : stocke une charge. Si on clique sur une mine, le bouclier absorbe l'explosion et la mine est automatiquement marquée d'un drapeau. Les charges se cumulent.

## Commandes

| Touche / clic   | Action                                    |
|-----------------|-------------------------------------------|
| Clic gauche     | Découvrir une case (ou viser avec le sonar)|
| Clic droit      | Poser / retirer un drapeau (ou annuler le sonar) |
| `F2`            | Nouvelle partie                           |
| `Échap`         | Annuler le sonar, sinon quitter le jeu    |

## Installation et lancement

### Prérequis

- **JDK 17** ou plus récent
- **Maven 3** (JavaFX 21 est récupéré automatiquement comme dépendance)

### Avec Maven

```bash
git clone <url-du-depot>
cd Demineur
mvn clean javafx:run
```

### Depuis un IDE (VS Code, IntelliJ…)

Lancer la classe `com.corentin.view.Lanceur`.
Elle sert uniquement à appeler `Application.launch(...)` : lancer directement une classe qui hérite de `Application` provoque souvent l'erreur *« JavaFX runtime components are missing »* quand on n'utilise pas les modules Java.

## Structure du projet

```
Demineur/
├── pom.xml
└── src/main/
    ├── java/com/corentin/
    │   ├── model/                 # Logique du jeu (aucune dépendance à JavaFX)
    │   │   ├── Board.java         # Plateau : placement des mines, révélation, victoire
    │   │   └── Cell.java          # Une case : mine, révélée, drapeau, nb de voisines
    │   └── view/                  # Interface graphique JavaFX
    │       ├── DemineurApp.java   # Fenêtre, gestion de la partie, pouvoirs, effets
    │       ├── CellView.java      # Affichage et animations d'une case
    │       ├── Icons.java         # Dessin vectoriel du drapeau, de la mine, de la croix
    │       └── Lanceur.java       # Point d'entrée pour l'IDE
    └── resources/com/corentin/view/
        └── demineur.css           # Thème graphique
```

## Choix techniques

- **Séparation modèle / vue** : le package `model` ne connaît pas JavaFX. `Board` peut donc être réutilisé (ou testé) sans interface graphique. La vue interroge le modèle et se met à jour en fonction du résultat de chaque action (`RevealResult` : `IGNORED`, `REVEAL`, `CASCADE`, `MINE`).
- **Cascade itérative** : la révélation des zones vides utilise une pile (`List`) plutôt qu'une fonction récursive, pour éviter un `StackOverflowError` sur les grandes grilles.
- **`Random` injectable** : `Board` accepte un `Random` dans son constructeur, ce qui permet d'obtenir une partie reproductible avec une graine fixe.
- **Icônes dessinées en code** (`Icons.java`) avec des formes JavaFX : pas d'images à charger et un rendu net quelle que soit la taille des cases.
- **Style en CSS** : couleurs, survol et états des cases sont gérés dans `demineur.css` via des classes de style (`hidden`, `revealed`, `exploded`…).
- **Particules** : gérées dans un `AnimationTimer` avec une limite (700) pour ne pas faire chuter les performances.

---

*Corentin Vyncke, ESGI3 AL*
