package com.corentin.model;

/**
 * Une particule : une position, une vitesse (en pixels par seconde), un rayon et une couleur.
 * Elle ne sait pas se dessiner : c'est le travail de la vue.
 */
public class Particule {

    /**
     * La couleur d'une particule, indépendante de JavaFX.
     * Chaque composante est entre 0 et 1.
     * (Un record a ses attributs automatiquement privés et final.)
     */
    public record Couleur(double rouge, double vert, double bleu) {
    }

    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double rayon;
    private final Couleur couleur;

    public Particule(double x, double y, double vx, double vy, double rayon, Couleur couleur) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.rayon = rayon;
        this.couleur = couleur;
    }

    /** Déplace la particule pendant dt secondes. */
    public void avancer(double dt) {
        x += vx * dt;
        y += vy * dt;
    }

    /** Si la particule dépasse un bord, on la remet dedans et on inverse la bonne vitesse. */
    public void rebondirSurLesBords(double largeur, double hauteur) {
        if (x - rayon < 0) {
            x = rayon;
            vx = Math.abs(vx);
        } else if (x + rayon > largeur) {
            x = largeur - rayon;
            vx = -Math.abs(vx);
        }

        if (y - rayon < 0) {
            y = rayon;
            vy = Math.abs(vy);
        } else if (y + rayon > hauteur) {
            y = hauteur - rayon;
            vy = -Math.abs(vy);
        }
    }

    /** Vrai si les deux disques se chevauchent. */
    public boolean touche(Particule autre) {
        double dx = autre.x - x;
        double dy = autre.y - y;
        double sommeRayons = rayon + autre.rayon;
        // on compare les carrés pour éviter une racine carrée
        return dx * dx + dy * dy < sommeRayons * sommeRayons;
    }

    /**
     * Choc élastique entre deux particules de même masse.
     * On n'échange que la partie de la vitesse qui est dans l'axe des deux centres.
     */
    public void rebondirContre(Particule autre) {
        if (!touche(autre)) {
            return;
        }

        double dx = autre.x - x;
        double dy = autre.y - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance == 0) {
            return; // même centre : impossible de savoir dans quel sens rebondir
        }

        // vecteur unitaire qui va de this vers autre
        double nx = dx / distance;
        double ny = dy / distance;

        // on écarte les deux particules pour qu'elles ne restent pas collées
        double chevauchement = rayon + autre.rayon - distance;
        x -= nx * chevauchement / 2;
        y -= ny * chevauchement / 2;
        autre.x += nx * chevauchement / 2;
        autre.y += ny * chevauchement / 2;

        // vitesse relative projetée sur l'axe des centres
        double p = (vx - autre.vx) * nx + (vy - autre.vy) * ny;
        if (p <= 0) {
            return; // elles s'éloignent déjà l'une de l'autre
        }

        vx -= p * nx;
        vy -= p * ny;
        autre.vx += p * nx;
        autre.vy += p * ny;
    }

    /** Carré de la norme de la vitesse (sert à vérifier que l'énergie se conserve). */
    public double vitesseAuCarre() {
        return vx * vx + vy * vy;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public double getRayon() {
        return rayon;
    }

    public Couleur getCouleur() {
        return couleur;
    }
}
