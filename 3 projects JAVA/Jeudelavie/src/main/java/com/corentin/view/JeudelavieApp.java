package com.corentin.view;

import java.util.Map;

import com.corentin.model.Contenu;
import com.corentin.model.Mer;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class JeudelavieApp extends Application {

  private static final int TAILLE_CASE = 10;
  private static final double LARGEUR_PANNEAU = 400;
  private static final double DUREE_TOUR_MS = 100; // 10 tours par seconde

  // la couleur de chaque contenu, comme ca pas besoin de if sur le type
  private static final Map<Contenu, Color> COULEURS = Map.of(
      Contenu.VIDE, Color.DARKBLUE,
      Contenu.THON, Color.LIMEGREEN,
      Contenu.REQUIN, Color.RED);

  private Mer mer;
  private Canvas canvas;
  private PanneauStats panneau;
  private Timeline timeline;

  @Override
  public void start(Stage stage) {
    Rectangle2D ecran = Screen.getPrimary().getBounds();

    // la mer prend toute la place qui reste a gauche du panneau
    int colonnes = (int) ((ecran.getWidth() - LARGEUR_PANNEAU) / TAILLE_CASE);
    int lignes = (int) (ecran.getHeight() / TAILLE_CASE);
    mer = new Mer(lignes, colonnes);

    canvas = new Canvas(colonnes * TAILLE_CASE, lignes * TAILLE_CASE);
    panneau = new PanneauStats(LARGEUR_PANNEAU);

    HBox racine = new HBox(canvas, panneau);
    racine.setStyle("-fx-background-color: black;");
    Scene scene = new Scene(racine);

    // Espace = pause / reprise, Echap = quitter
    scene.setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.SPACE) {
        pauseOuReprise();
      } else if (e.getCode() == KeyCode.ESCAPE) {
        Platform.exit();
      }
    });

    timeline = new Timeline(new KeyFrame(Duration.millis(DUREE_TOUR_MS), e -> unTour()));
    timeline.setCycleCount(Animation.INDEFINITE);

    stage.setTitle("Jeu de la vie - Thons et Requins");
    stage.setScene(scene);
    stage.setFullScreenExitHint("");
    stage.setFullScreen(true);
    stage.show();

    dessiner();
    panneau.mettreAJour(mer);
    timeline.play();
  }

  private void unTour() {
    mer.tour();
    dessiner();
    panneau.mettreAJour(mer);
  }

  private void pauseOuReprise() {
    if (timeline.getStatus() == Animation.Status.RUNNING) {
      timeline.pause();
    } else {
      timeline.play();
    }
  }

  private void dessiner() {
    GraphicsContext gc = canvas.getGraphicsContext2D();
    for (int l = 0; l < mer.getLignes(); l++) {
      for (int c = 0; c < mer.getColonnes(); c++) {
        gc.setFill(COULEURS.get(mer.getContenu(l, c)));
        gc.fillRect(c * TAILLE_CASE, l * TAILLE_CASE, TAILLE_CASE, TAILLE_CASE);
      }
    }
  }

  public static void main(String[] args) {
    launch(args);
  }
}
