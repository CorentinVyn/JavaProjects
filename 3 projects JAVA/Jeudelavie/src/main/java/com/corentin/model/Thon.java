package com.corentin.model;

public class Thon extends Animal {

  private static final int DELAI_REPRODUCTION = 3;

  @Override
  protected Position choisirDestination(Mer mer) {
    return auHasard(mer, mer.voisinesVides(getPosition()));
  }

  @Override
  protected int getDelaiReproduction() {
    return DELAI_REPRODUCTION;
  }

  @Override
  protected Animal creerBebe() {
    return new Thon();
  }

  @Override
  public boolean estUneProie() {
    return true;
  }

  @Override
  public Contenu getContenu() {
    return Contenu.THON;
  }
}
