package com.corentin.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

public class Mer {

  private static final double PROPORTION_THONS = 0.30;
  private static final double PROPORTION_REQUINS = 0.03;

  private final int lignes;
  private final int colonnes;
  private final Animal[][] grille;
  private final Random random = new Random();
  private int numeroTour = 0;

  public Mer(int lignes, int colonnes) {
    this.lignes = lignes;
    this.colonnes = colonnes;
    this.grille = new Animal[lignes][colonnes]; 
    peupler();
  }

  // on melange toutes les cases et on donne les premieres aux thons, les suivantes aux requins
  private void peupler() {
    List<Position> cases = new ArrayList<>();
    for (int l = 0; l < lignes; l++) {
      for (int c = 0; c < colonnes; c++) {
        cases.add(new Position(l, c));
      }
    }
    Collections.shuffle(cases, random);

    int nbThons = (int) (cases.size() * PROPORTION_THONS);
    int nbRequins = (int) (cases.size() * PROPORTION_REQUINS);

    for (int i = 0; i < nbThons; i++) {
      placer(new Thon(), cases.get(i));
    }
    for (int i = nbThons; i < nbThons + nbRequins; i++) {
      placer(new Requin(), cases.get(i));
    }
  }

  // ---------- un tour de jeu ----------

  public void tour() {
    // on fait la liste des animaux AVANT de commencer
    // comme ca les bebes et les animaux qui ont bougé ne jouent pas deux fois
    List<Animal> animaux = new ArrayList<>();
    for (int l = 0; l < lignes; l++) {
      for (int c = 0; c < colonnes; c++) {
        if (grille[l][c] != null) {
          animaux.add(grille[l][c]);
        }
      }
    }
    Collections.shuffle(animaux, random);

    for (Animal a : animaux) {
      if (a.estVivant()) {
        a.agir(this);
      }
    }
    numeroTour++;
  }

  // ---------- les voisines (la mer n'a pas de bord) ----------

  public List<Position> voisines(Position p) {
    int l = p.ligne();
    int c = p.colonne();
    List<Position> res = new ArrayList<>();
    res.add(new Position((l - 1 + lignes) % lignes, c)); // haut
    res.add(new Position((l + 1) % lignes, c)); // bas
    res.add(new Position(l, (c - 1 + colonnes) % colonnes)); // gauche
    res.add(new Position(l, (c + 1) % colonnes)); // droite
    return res;
  }

  public List<Position> voisinesVides(Position p) {
    return voisines(p).stream()
        .filter(v -> occupant(v) == null)
        .toList();
  }

  public List<Position> voisinesAvecProie(Position p) {
    return voisines(p).stream()
        .filter(v -> occupant(v) != null && occupant(v).estUneProie())
        .toList();
  }

  // ---------- modification de la grille (seulement dans le package model) ----------

  void deplacer(Animal a, Position dest) {
    Animal mange = occupant(dest);
    if (mange != null) {
      mange.mourir(); // le requin mange le thon
    }
    Position ancienne = a.getPosition();
    grille[ancienne.ligne()][ancienne.colonne()] = null;
    placer(a, dest);
  }

  void placer(Animal a, Position p) {
    grille[p.ligne()][p.colonne()] = a;
    a.setPosition(p);
  }

  void retirer(Animal a) {
    a.mourir();
    Position p = a.getPosition();
    grille[p.ligne()][p.colonne()] = null;
  }

  private Animal occupant(Position p) {
    return grille[p.ligne()][p.colonne()];
  }

  Random getRandom() {
    return random;
  }

  // ---------- ce que la vue peut lire ----------

  public Contenu getContenu(int ligne, int colonne) {
    Animal a = grille[ligne][colonne];
    if (a == null) {
      return Contenu.VIDE;
    }
    return a.getContenu();
  }

  public long compter(Contenu contenu) {
    return IntStream.range(0, lignes * colonnes)
        .mapToObj(i -> getContenu(i / colonnes, i % colonnes))
        .filter(x -> x == contenu)
        .count();
  }

  public int getNumeroTour() {
    return numeroTour;
  }

  public int getLignes() {
    return lignes;
  }

  public int getColonnes() {
    return colonnes;
  }

  public int getNombreCases() {
    return lignes * colonnes;
  }
}
