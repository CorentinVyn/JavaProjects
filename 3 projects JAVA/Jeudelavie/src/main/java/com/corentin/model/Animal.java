package com.corentin.model;

import java.util.List;

public abstract class Animal {

  private Position position;
  private int toursDepuisRepro = 0;
  private boolean vivant = true;

  // Un tour d'un animal : il choisit une case, il bouge, et peut-etre il se reproduit
  public void agir(Mer mer) {
    toursDepuisRepro++;
    Position depart = position;
    Position cible = choisirDestination(mer);

    if (cible != null) {
      mer.deplacer(this, cible);

      // il se reproduit seulement s'il vient de bouger
      if (toursDepuisRepro >= getDelaiReproduction()) {
        mer.placer(creerBebe(), depart);
        toursDepuisRepro = 0;
      }
    }

    finDeTour(mer);
  }

  // choisit une case parmi la liste, ou null si la liste est vide
  protected Position auHasard(Mer mer, List<Position> cases) {
    if (cases.isEmpty()) {
      return null;
    }
    return cases.get(mer.getRandom().nextInt(cases.size()));
  }

  protected abstract Position choisirDestination(Mer mer);

  protected abstract int getDelaiReproduction();

  protected abstract Animal creerBebe();

  public abstract boolean estUneProie();

  public abstract Contenu getContenu();

  // par defaut il ne se passe rien a la fin du tour (le requin redefinit ca)
  protected void finDeTour(Mer mer) {
  }

  // pas public : seule la Mer (meme package) peut changer la position ou tuer un animal
  Position getPosition() {
    return position;
  }

  void setPosition(Position position) {
    this.position = position;
  }

  boolean estVivant() {
    return vivant;
  }

  void mourir() {
    vivant = false;
  }
}
