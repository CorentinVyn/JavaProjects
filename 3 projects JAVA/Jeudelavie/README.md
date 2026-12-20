# Jeu de la vie : thons et requins

Simulation d'une mer peuplée de thons et de requins. Les thons se déplacent et se reproduisent, les requins les chassent et meurent de faim s'ils ne mangent pas. Les deux populations montent et descendent tour à tour.

## Prérequis

- Java 17 ou plus
- Maven 3

JavaFX est téléchargé automatiquement par Maven, il n'y a rien à installer.

## Lancer le jeu

Dans ce dossier (celui qui contient le `pom.xml`) :

```
mvn javafx:run
```

Depuis un IDE, lancer la classe `com.corentin.view.Lanceur`.

### Commandes

| Touche | Action |
|---|---|
| Espace | Pause / reprise |
| Échap | Quitter |

## Ce que l'on voit

- **À gauche, la mer** : une grille de cases de 10 pixels. Bleu foncé = case vide, vert = thon, rouge = requin.
- **À droite, le panneau** : le numéro du tour, le nombre de thons, de requins et de cases vides, et un graphique des deux populations sur les 300 derniers tours.

Le jeu joue 10 tours par seconde. Au démarrage, 30 % des cases contiennent un thon et 3 % un requin, placés au hasard.

## Règles de la simulation

**La mer** n'a pas de bord : un animal qui sort à droite réapparaît à gauche, et pareil en haut et en bas. Chaque case a quatre voisines (haut, bas, gauche, droite).

**À chaque tour**, chaque animal agit une seule fois, dans un ordre tiré au hasard.

**Un thon** :
- se déplace vers une case voisine vide au hasard, ou reste sur place s'il n'y en a pas ;
- tous les 3 tours, s'il vient de se déplacer, il laisse un nouveau thon dans la case qu'il quitte.

**Un requin** :
- s'il y a un thon à côté, il va sur sa case et le mange ;
- sinon, il se déplace comme un thon ;
- s'il n'a rien mangé depuis 3 tours, il meurt ;
- tous les 10 tours, s'il vient de se déplacer, il laisse un nouveau requin derrière lui.

## Organisation du code

```
src/main/java/com/corentin/
├── model/                 la logique, sans aucun import JavaFX
│   ├── Mer.java           la grille, le placement de départ, les voisines, le tour de jeu, les comptages
│   ├── Animal.java        classe abstraite : le déroulement commun d'un tour
│   ├── Thon.java          ce qui est propre au thon
│   ├── Requin.java        ce qui est propre au requin (chasse, famine)
│   ├── Position.java      une case (ligne, colonne)
│   └── Contenu.java       VIDE, THON ou REQUIN, pour l'affichage et les statistiques
└── view/                  l'affichage JavaFX
    ├── JeudelavieApp.java la fenêtre, le dessin de la mer, la boucle de 10 tours/s, le clavier
    ├── PanneauStats.java  les nombres et le graphique
    └── Lanceur.java       point d'entrée pour lancer depuis un IDE
```

## Choix de conception

**Séparation modèle / vue.** Tout ce qui décide (déplacements, reproduction, chasse, famine, comptages) est dans `model`. La vue crée la `Mer`, lui demande de jouer un tour, puis lit le contenu de chaque case pour dessiner. Le modèle ne connaît pas la vue et peut tourner sans fenêtre.

**Polymorphisme au lieu de `instanceof`.** La mer ne demande jamais à un animal s'il est un thon ou un requin. Elle appelle `agir()` sur chacun. `Animal.agir()` contient le déroulement commun (choisir une case, bouger, se reproduire), et `Thon` et `Requin` redéfinissent seulement ce qui change : où aller, le délai de reproduction, le bébé à créer, la famine. Pour la chasse, le requin demande à ses voisins `estUneProie()`. Pour les couleurs, la vue utilise une `Map<Contenu, Color>`, sans `if` ni `switch`.

**Un animal n'agit qu'une fois par tour.** Au début de `Mer.tour()`, on fait la liste de tous les animaux présents, puis on la mélange. Un animal qui a bougé, ou un bébé né pendant le tour, n'est pas dans cette liste et ne rejoue donc pas. Un thon mangé avant son tour est marqué mort et il est sauté.

**Jamais deux animaux dans la même case.** Un animal ne va que sur une case vide. Seul le requin va sur une case occupée, et il retire d'abord le thon qu'il mange.

**Placement de départ.** Toutes les positions sont mélangées. Les premières sont données aux thons, les suivantes aux requins. Les proportions sont donc exactes et aucune case n'est utilisée deux fois.

**Encapsulation.** Tous les attributs sont privés. Les méthodes qui modifient la grille ou la position d'un animal (`deplacer`, `placer`, `retirer`, `setPosition`) ne sont visibles que dans le paquetage `model`.

## Constantes

Chaque nombre du sujet n'est écrit qu'une fois :

| Constante | Valeur | Fichier |
|---|---|---|
| `PROPORTION_THONS` | 0.30 | `Mer` |
| `PROPORTION_REQUINS` | 0.03 | `Mer` |
| `DELAI_REPRODUCTION` (thon) | 3 | `Thon` |
| `DELAI_REPRODUCTION` (requin) | 10 | `Requin` |
| `DUREE_FAMINE` | 3 | `Requin` |
| `TAILLE_CASE` | 10 px | `JeudelavieApp` |
| `DUREE_TOUR_MS` | 100 ms | `JeudelavieApp` |
| `NB_TOURS_GRAPHIQUE` | 300 | `PanneauStats` |


Corentin Vyncke ESGI3 AL