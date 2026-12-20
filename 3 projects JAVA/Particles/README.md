# Particules

150 particules colorées se déplacent en plein écran, rebondissent sur les bords et entre elles.

- Lancer : `mvn javafx:run`
- Tests : `mvn test`
- Espace : pause / reprise — Échap : quitter

## Classes

### Paquetage `model` (aucun import JavaFX)

- **`Particule`** : une position, une vitesse, un rayon et une couleur ; sait avancer, rebondir sur les bords et rebondir contre une autre particule.
- **`Particule.Couleur`** : un record (rouge, vert, bleu) entre 0 et 1, rangé dans `Particule` car il ne sert qu'à elle ; il évite que le modèle utilise `javafx.scene.paint.Color`.
- **`Monde`** : contient la liste des particules, les crée à des endroits libres et fait avancer la simulation d'un pas.
- **`ChoixCouleur`** : interface fonctionnelle qui choisit la couleur d'une nouvelle particule ; on la passe au `Monde` sous forme de lambda.

### Paquetage `view`

- **`ParticulesApp`** : l'application JavaFX ; ouvre la fenêtre en plein écran, gère le clavier et lance la boucle d'animation.
- **`VueMonde`** : dessine le `Monde` sur un `Canvas`, en convertissant chaque `Couleur` en `Color` JavaFX.

### Tests

- **`ModeleTest`** : vérifie les critères de validation (particules toujours dans l'écran, vitesses échangées, énergie conservée) sans ouvrir de fenêtre.

## Choix de conception

- **Modèle et vue séparés** : la vue connaît le modèle, jamais l'inverse. Le modèle peut donc être testé sans fenêtre (voir `ModeleTest`).
- **Une particule ne se dessine pas** : elle ne contient que des nombres. La vue lit `getX()`, `getY()`, `getRayon()` et `getCouleur()` pour dessiner.
- **Un `Canvas` plutôt que des `Circle`** : on redessine tout à chaque image. Ça évite de garder un lien entre chaque particule et un objet JavaFX, et la vue reste courte.
- **Temps réel** : les vitesses sont en pixels par seconde et `Monde.pas(dt)` reçoit le temps écoulé, donc la vitesse ne dépend pas du nombre d'images par seconde.
- **Choc élastique de masses égales** : on échange seulement la partie de la vitesse dans l'axe des deux centres. La somme des carrés des vitesses est donc conservée. On écarte aussi les particules qui se chevauchent pour qu'elles ne restent pas collées.
- **Encapsulation** : tous les attributs sont privés ; `getParticules()` renvoie une liste en lecture seule ; les seules variables `static` sont des constantes `final`.
- **Streams et lambdas** : `noneMatch` pour vérifier qu'une place est libre, `mapToDouble(...).sum()` pour l'énergie, et une lambda pour `ChoixCouleur`.
- **La pause est dans le modèle** : c'est le `Monde` qui décide de ne pas avancer ; la vue ne fait que transmettre l'appui sur la touche.
