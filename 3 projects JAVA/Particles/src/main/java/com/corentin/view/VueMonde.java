package com.corentin.view;

import com.corentin.model.Monde;
import com.corentin.model.Particule;
import com.corentin.model.Particule.Couleur;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Dessine le monde sur un Canvas. Elle lit le modèle mais ne décide rien.
 */
public class VueMonde {

    private static final Color FOND = Color.rgb(15, 15, 25);

    private final Monde monde;
    private final Canvas canvas;

    public VueMonde(Monde monde) {
        this.monde = monde;
        this.canvas = new Canvas(monde.getLargeur(), monde.getHauteur());
    }

    public void dessiner() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(FOND);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (Particule p : monde.getParticules()) {
            gc.setFill(versJavaFX(p.getCouleur()));
            double r = p.getRayon();
            gc.fillOval(p.getX() - r, p.getY() - r, 2 * r, 2 * r);
        }
    }

    /** Convertit notre Couleur (modèle) en Color JavaFX (vue). */
    private Color versJavaFX(Couleur c) {
        return Color.color(c.rouge(), c.vert(), c.bleu());
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
