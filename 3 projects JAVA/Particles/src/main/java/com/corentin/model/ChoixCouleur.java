package com.corentin.model;

import com.corentin.model.Particule.Couleur;
import java.util.Random;

/**
 * Interface fonctionnelle : une façon de choisir la couleur d'une nouvelle particule.
 * On peut la donner au Monde sous forme de lambda.
 */
@FunctionalInterface
public interface ChoixCouleur {
    Couleur choisir(Random random);
}
