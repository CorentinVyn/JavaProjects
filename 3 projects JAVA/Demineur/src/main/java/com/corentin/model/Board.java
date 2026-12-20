package com.corentin.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board {
  private final int rows;
  private final int columns;
  private final int mineCount;
  private final Cell[][] cells;
  private final Random random;
  private boolean initialized;
  private boolean lost;

  // Cree un plateau vide avec un generateur aleatoire par defaut
  public Board(int rows, int columns, int mineCount) {
    this(rows, columns, mineCount, new Random());
  }

  // Cree un plateau vide en utilisant le generateur aleatoire donne
  public Board(int rows, int columns, int mineCount, Random random) {
    this.rows = rows;
    this.columns = columns;
    this.mineCount = mineCount;
    this.random = random;
    this.cells = new Cell[rows][columns];
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        cells[row][column] = new Cell();
      }
    }
  }

  // Place les mines au premier clic, jamais autour de la case cliquee
  public void initialize(int safeRow, int safeColumn) {
    if (initialized) {
      return;
    }

    List<int[]> candidates = new ArrayList<>();
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        if (Math.abs(row - safeRow) <= 1 && Math.abs(column - safeColumn) <= 1) {
          continue;
        }
        candidates.add(new int[] { row, column });
      }
    }

    int minesToPlace = Math.min(mineCount, candidates.size());
    for (int i = 0; i < minesToPlace; i++) {
      int index = random.nextInt(candidates.size());
      int[] position = candidates.remove(index);
      cells[position[0]][position[1]].setMine(true);
    }

    calculateAdjacentMines();
    initialized = true;
  }

  // Calcule pour chaque case le nombre de mines voisines
  private void calculateAdjacentMines() {
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        if (cells[row][column].isMine()) {
          continue;
        }
        int count = 0;
        for (int[] position : neighbours(row, column)) {
          if (cells[position[0]][position[1]].isMine()) {
            count++;
          }
        }
        cells[row][column].setAdjacentMines(count);
      }
    }
  }

  // Decouvre une case et indique ce qui s'est passe
  public RevealResult reveal(int row, int column) {
    if (lost || row < 0 || row >= rows || column < 0 || column >= columns) {
      return RevealResult.IGNORED;
    }
    if (!initialized) {
      initialize(row, column);
    }

    Cell cell = cells[row][column];
    if (cell.isRevealed() || cell.isFlagged()) {
      return RevealResult.IGNORED;
    }
    if (cell.isMine()) {
      return RevealResult.MINE;
    }

    int revealedCount = revealArea(row, column);
    return revealedCount == 1 ? RevealResult.REVEAL : RevealResult.CASCADE;
  }

  // Decouvre une zone vide en cascade et renvoie le nombre de cases ouvertes
  private int revealArea(int row, int column) {
    Cell start = cells[row][column];
    if (start.isRevealed() || start.isFlagged() || start.isMine()) {
      return 0;
    }

    int count = 0;
    List<int[]> pending = new ArrayList<>();
    pending.add(new int[] { row, column });
    while (!pending.isEmpty()) {
      int[] position = pending.remove(pending.size() - 1);
      int currentRow = position[0];
      int currentColumn = position[1];
      Cell cell = cells[currentRow][currentColumn];
      if (cell.isRevealed() || cell.isFlagged() || cell.isMine()) {
        continue;
      }

      cell.setRevealed(true);
      count++;
      if (cell.getAdjacentMines() == 0) {
        for (int[] neighbour : neighbours(currentRow, currentColumn)) {
          if (!cells[neighbour[0]][neighbour[1]].isRevealed()
              && !cells[neighbour[0]][neighbour[1]].isFlagged()) {
            pending.add(neighbour);
          }
        }
      }
    }
    return count;
  }

  // Pose ou retire un drapeau sur une case cachee
  public boolean toggleFlag(int row, int column) {
    if (lost || row < 0 || row >= rows || column < 0 || column >= columns) {
      return false;
    }
    Cell cell = cells[row][column];
    if (cell.isRevealed()) {
      return false;
    }
    cell.setFlagged(!cell.isFlagged());
    return true;
  }

  // Verifie si toutes les cases sans mine sont decouvertes
  public boolean isWon() {
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        Cell cell = cells[row][column];
        if (!cell.isMine() && !cell.isRevealed()) {
          return false;
        }
      }
    }
    return true;
  }

  // Affiche toutes les mines quand la partie est perdue
  public void revealMines() {
    lost = true;
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        if (cells[row][column].isMine()) {
          cells[row][column].setRevealed(true);
        }
      }
    }
  }

  // Renvoie les positions des cases voisines qui sont dans la grille
  private List<int[]> neighbours(int row, int column) {
    List<int[]> neighbours = new ArrayList<>();
    for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
      for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
        if (rowOffset == 0 && columnOffset == 0) {
          continue;
        }
        int neighbourRow = row + rowOffset;
        int neighbourColumn = column + columnOffset;
        if (neighbourRow >= 0 && neighbourRow < rows
            && neighbourColumn >= 0 && neighbourColumn < columns) {
          neighbours.add(new int[] { neighbourRow, neighbourColumn });
        }
      }
    }
    return neighbours;
  }

  // Renvoie le nombre de lignes
  public int getRows() {
    return rows;
  }

  // Renvoie le nombre de colonnes
  public int getColumns() {
    return columns;
  }

  // Renvoie le nombre total de mines
  public int getMineCount() {
    return mineCount;
  }

  // Renvoie la case a la position donnee
  public Cell getCell(int row, int column) {
    return cells[row][column];
  }

  // Indique si les mines ont deja ete placees
  public boolean isInitialized() {
    return initialized;
  }

  /** Nombre de mines dans le carre de rayon donne autour de (row, column) */
  public int countMinesAround(int row, int column, int radius) {
    int count = 0;
    for (int r = Math.max(0, row - radius); r <= Math.min(rows - 1, row + radius); r++) {
      for (int c = Math.max(0, column - radius); c <= Math.min(columns - 1, column + radius); c++) {
        if (cells[r][c].isMine()) {
          count++;
        }
      }
    }
    return count;
  }

  // Indique si la partie est perdue
  public boolean isLost() {
    return lost;
  }

  public enum RevealResult {
    IGNORED,
    REVEAL,
    CASCADE,
    MINE
  }
}
