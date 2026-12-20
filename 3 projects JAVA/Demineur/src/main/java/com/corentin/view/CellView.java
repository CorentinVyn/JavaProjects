package com.corentin.view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Une case du plateau, dessinee et animee */
final class CellView extends StackPane {

  enum State { HIDDEN, FLAG, NUMBER, MINE, EXPLODED, WRONG_FLAG }

  private final double size;
  private State state = State.HIDDEN;

  // Cree une case cachee de la taille donnee
  CellView(double size) {
    this.size = size;
    setPrefSize(size, size);
    setMinSize(size, size);
    setMaxSize(size, size);
    getStyleClass().addAll("cell", "hidden");
  }

  // Renvoie ce que la case affiche actuellement
  State getState() {
    return state;
  }

  // Remet la case a l'etat cache
  void showHidden() {
    if (state == State.HIDDEN) {
      return;
    }
    state = State.HIDDEN;
    setTileClass("hidden");
    getChildren().clear();
  }

  // Affiche un drapeau, avec une petite chute si animated est vrai
  void showFlag(boolean animated) {
    if (state == State.FLAG) {
      return;
    }
    state = State.FLAG;
    setTileClass("hidden");
    Node flag = Icons.flag(size);
    getChildren().setAll(flag);
    if (animated) {
      TranslateTransition drop = new TranslateTransition(Duration.millis(180), flag);
      drop.setFromY(-size * 0.35);
      drop.setToY(0);
      drop.setInterpolator(Interpolator.EASE_OUT);
      FadeTransition fade = new FadeTransition(Duration.millis(180), flag);
      fade.setFromValue(0);
      fade.setToValue(1);
      new ParallelTransition(drop, fade).play();
    }
  }

  // Decouvre la case et affiche son chiffre apres un delai
  void showNumber(int adjacentMines, Duration delay) {
    if (state == State.NUMBER) {
      return;
    }
    state = State.NUMBER;
    later(delay, () -> {
      setTileClass("revealed");
      getChildren().clear();
      if (adjacentMines > 0) {
        Label label = new Label(String.valueOf(adjacentMines));
        label.getStyleClass().addAll("num", "n" + adjacentMines);
        label.setStyle("-fx-font-size: " + Math.round(size * 0.52) + "px;");
        label.setMouseTransparent(true);
        getChildren().add(label);
      }
      pop(0.7);
    });
  }

  // Affiche une mine, en rouge si c'est celle qui a explose
  void showMine(boolean exploded, Duration delay) {
    State target = exploded ? State.EXPLODED : State.MINE;
    if (state == target) {
      return;
    }
    state = target;
    later(delay, () -> {
      setTileClass(exploded ? "exploded" : "mine");
      Node mine = Icons.mine(size);
      getChildren().setAll(mine);
      ScaleTransition grow = new ScaleTransition(Duration.millis(220), mine);
      grow.setFromX(0.2);
      grow.setFromY(0.2);
      grow.setToX(1);
      grow.setToY(1);
      grow.setInterpolator(Interpolator.EASE_OUT);
      grow.play();
    });
  }

  // Affiche un drapeau barre quand il n'y avait pas de mine
  void showWrongFlag(Duration delay) {
    state = State.WRONG_FLAG;
    later(delay, () -> {
      setTileClass("wrong");
      Node flag = Icons.flag(size);
      flag.setOpacity(0.55);
      getChildren().setAll(flag, Icons.cross(size));
      pop(0.8);
    });
  }

  // Petit effet de zoom quand la case change
  void pop(double from) {
    ScaleTransition scale = new ScaleTransition(Duration.millis(170), this);
    scale.setFromX(from);
    scale.setFromY(from);
    scale.setToX(1);
    scale.setToY(1);
    scale.setInterpolator(Interpolator.EASE_OUT);
    scale.play();
  }

  // Change la classe CSS qui donne l'apparence de la case
  private void setTileClass(String styleClass) {
    getStyleClass().removeAll("hidden", "revealed", "mine", "exploded", "wrong");
    getStyleClass().add(styleClass);
  }

  // Execute une action apres un delai (ou tout de suite si pas de delai)
  private static void later(Duration delay, Runnable action) {
    if (delay == null || delay.lessThanOrEqualTo(Duration.ZERO)) {
      action.run();
      return;
    }
    PauseTransition pause = new PauseTransition(delay);
    pause.setOnFinished(event -> action.run());
    pause.play();
  }
}
