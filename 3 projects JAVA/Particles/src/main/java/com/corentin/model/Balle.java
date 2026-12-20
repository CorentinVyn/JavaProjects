package com.corentin.model;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Balle {
    private double vx, vy;
    private double x, y;
    public static final double rayon = 3;
    private Color couleur;
    private Circle cercle;
    public Balle(double x, double y, double vx, double vy, double rayon, Color couleur) {
        this.vx = vx;
        this.vy = vy;
        this.x = x;
        this.y = y;
        this.couleur = couleur;
        this.cercle = new Circle(x, y, rayon);
        this.cercle.setFill(couleur);
    }

    public void update() {
        x += vx;
        y += vy;
        if (x - rayon < 0 || x + rayon > 1900) {
            vx = -vx;
        }
        if (y - rayon < 0 || y + rayon > 1000) {
            vy = -vy;
        }
        cercle.setCenterX(x);
        cercle.setCenterY(y);
    }

    public void collision(Balle autre) {
        double dx = autre.x - this.x;
        double dy = autre.y - this.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance < rayon + autre.rayon) {
            double tmpVx = vx;
            double tmpVy = vy;
            vx = autre.vx;
            vy = autre.vy;
            autre.vx = tmpVx;
            autre.vy = tmpVy;
        }

  
    }

    public Circle getCercle() {
        return cercle;
    }
}
