package com.corentin.model;

import java.util.List;

public class Requin extends Animal {

  private static final int DELAI_REPRODUCTION = 10;
  private static final int DUREE_FAMINE = 3;
  private int toursSansManger = 0;

  @Override
  protected Position choisirDestination(Mer mer) {
    List<Position> proies = mer.voisinesAvecProie(getPosition());

    // s'il y a un thon a cote, il va dessus et le mange
    if (!proies.isEmpty()) {
      toursSansManger = 0;
      return auHasard(mer, proies);
    }

    // sinon il nage vers une case vide
    toursSansManger++;
    return auHasard(mer, mer.voisinesVides(getPosition()));
  }

  @Override
  protected void finDeTour(Mer mer) {
    if (toursSansManger >= DUREE_FAMINE) {
      mer.retirer(this);
    }
  }

  @Override
  protected int getDelaiReproduction() {
    return DELAI_REPRODUCTION;
  }

  @Override
  protected Animal creerBebe() {
    return new Requin();
  }

  @Override
  public boolean estUneProie() {
    return false;
  }

  @Override
  public Contenu getContenu() {
    return Contenu.REQUIN;
  }
}
