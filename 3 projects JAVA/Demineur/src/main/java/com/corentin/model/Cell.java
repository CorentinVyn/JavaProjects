package com.corentin.model;

public class Cell {
  private boolean mine;
  private boolean revealed;
  private boolean flagged;
  private int adjacentMines;

  // Indique si la case contient une mine
  public boolean isMine() {
    return mine;
  }

  // Place ou retire une mine sur la case
  public void setMine(boolean mine) {
    this.mine = mine;
  }

  // Indique si la case est decouverte
  public boolean isRevealed() {
    return revealed;
  }

  // Marque la case comme decouverte ou non
  public void setRevealed(boolean revealed) {
    this.revealed = revealed;
  }

  // Indique si la case porte un drapeau
  public boolean isFlagged() {
    return flagged;
  }

  // Pose ou enleve le drapeau
  public void setFlagged(boolean flagged) {
    this.flagged = flagged;
  }

  // Renvoie le nombre de mines voisines
  public int getAdjacentMines() {
    return adjacentMines;
  }

  // Enregistre le nombre de mines voisines
  public void setAdjacentMines(int adjacentMines) {
    this.adjacentMines = adjacentMines;
  }
}
