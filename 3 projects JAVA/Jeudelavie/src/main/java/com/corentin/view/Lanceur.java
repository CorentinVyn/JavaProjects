package com.corentin.view;

import javafx.application.Application;

// Classe qui sert juste a lancer le jeu depuis le bouton Run de l'IDE.
// (si on lance directement une classe qui herite de Application,
// Java dit "JavaFX runtime components are missing")
public class Lanceur {

  public static void main(String[] args) {
    Application.launch(JeudelavieApp.class, args);
  }
}
