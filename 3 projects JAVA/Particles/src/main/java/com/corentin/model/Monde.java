package com.corentin.model;

import com.corentin.model.Particule.Couleur;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Le monde : un rectangle qui contient toutes les particules.
 * C'est lui qui fait avancer la simulation, pas à pas.
 */
public class Monde {

    // constantes : static final, donc non modifiables (règle 5 respectée)
    private static final int NOMBRE_PARTICULES = 150;
    private static final double RAYON = 8;
    private static final double VITESSE = 150; // pixels par seconde
    private static final int ESSAIS_MAX = 100_000;

    private final double largeur;
    private final double hauteur;
    private final List<Particule> particules = new ArrayList<>();
    private boolean enPause = false;

    /** Monde par défaut : 150 particules de couleurs vives tirées au hasard. */
    public Monde(double largeur, double hauteur) {
        this(largeur, hauteur, NOMBRE_PARTICULES, new Random(),
                r -> new Couleur(0.3 + 0.7 * r.nextDouble(),
                                 0.3 + 0.7 * r.nextDouble(),
                                 0.3 + 0.7 * r.nextDouble()));
    }

    public Monde(double largeur, double hauteur, int nombre, Random random, ChoixCouleur choixCouleur) {
        this.largeur = largeur;
        this.hauteur = hauteur;

        int essais = 0;
        while (particules.size() < nombre) {
            essais++;
            if (essais > ESSAIS_MAX) {
                throw new IllegalArgumentException("Pas assez de place pour " + nombre + " particules");
            }

            double x = RAYON + random.nextDouble() * (largeur - 2 * RAYON);
            double y = RAYON + random.nextDouble() * (hauteur - 2 * RAYON);
            double angle = random.nextDouble() * 2 * Math.PI;
            double vx = VITESSE * Math.cos(angle);
            double vy = VITESSE * Math.sin(angle);
            Particule nouvelle = new Particule(x, y, vx, vy, RAYON, choixCouleur.choisir(random));

            // on ne la garde que si elle ne touche aucune particule déjà placée
            if (particules.stream().noneMatch(nouvelle::touche)) {
                particules.add(nouvelle);
            }
        }
    }

    /** Fait avancer la simulation de dt secondes (sauf si elle est en pause). */
    public void pas(double dt) {
        if (enPause) {
            return;
        }

        particules.forEach(p -> p.avancer(dt));

        // chaque paire n'est testée qu'une seule fois (j commence à i + 1)
        for (int i = 0; i < particules.size(); i++) {
            for (int j = i + 1; j < particules.size(); j++) {
                particules.get(i).rebondirContre(particules.get(j));
            }
        }

        // en dernier, pour être sûr que tout le monde reste dans l'écran
        particules.forEach(p -> p.rebondirSurLesBords(largeur, hauteur));
    }

    public void basculerPause() {
        enPause = !enPause;
    }

    public boolean estEnPause() {
        return enPause;
    }

    /** Somme des carrés des vitesses : doit rester constante si les rebonds sont justes. */
    public double energieTotale() {
        return particules.stream()
                .mapToDouble(Particule::vitesseAuCarre)
                .sum();
    }

    /** Liste en lecture seule : la vue peut la lire mais pas ajouter ou retirer de particules. */
    public List<Particule> getParticules() {
        return Collections.unmodifiableList(particules);
    }

    public double getLargeur() {
        return largeur;
    }

    public double getHauteur() {
        return hauteur;
    }
}
