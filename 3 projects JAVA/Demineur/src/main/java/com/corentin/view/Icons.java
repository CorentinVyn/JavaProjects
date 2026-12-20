package com.corentin.view;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Dessins vectoriels du jeu : drapeau, bombe, croix */
final class Icons {

  // Constructeur prive : la classe ne sert qu'a fournir des dessins
  private Icons() {
  }

  /** Un drapeau rouge sur un mat avec son socle */
  static Node flag(double cellSize) {
    double b = cellSize * 0.64;
    Pane pane = new Pane();
    pane.setPrefSize(b, b);
    pane.setMinSize(b, b);
    pane.setMaxSize(b, b);

    Rectangle base = new Rectangle(b * 0.2, b * 0.86, b * 0.6, b * 0.1);
    base.setArcWidth(b * 0.08);
    base.setArcHeight(b * 0.08);
    base.setFill(Color.web("#c3cad8"));

    Rectangle foot = new Rectangle(b * 0.36, b * 0.77, b * 0.3, b * 0.1);
    foot.setArcWidth(b * 0.06);
    foot.setArcHeight(b * 0.06);
    foot.setFill(Color.web("#8f99ad"));

    Rectangle pole = new Rectangle(b * 0.5, b * 0.04, b * 0.07, b * 0.76);
    pole.setArcWidth(b * 0.05);
    pole.setArcHeight(b * 0.05);
    pole.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#ffffff")), new Stop(1, Color.web("#b9c1d0"))));

    Polygon cloth = new Polygon(
        b * 0.53, b * 0.05,
        b * 0.53, b * 0.52,
        b * 0.05, b * 0.29);
    cloth.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#ff7586")), new Stop(1, Color.web("#d3172f"))));
    cloth.setStroke(Color.web("#9e1024"));
    cloth.setStrokeWidth(Math.max(1, b * 0.025));
    cloth.setStrokeLineJoin(StrokeLineJoin.ROUND);

    pane.getChildren().addAll(base, foot, cloth, pole);
    pane.setEffect(new DropShadow(b * 0.1, 0, b * 0.04, Color.rgb(0, 0, 0, 0.45)));
    pane.setMouseTransparent(true);
    return pane;
  }

  /** Une bombe noire avec ses pointes et un reflet */
  static Node mine(double cellSize) {
    double r = cellSize * 0.2;
    Group group = new Group();

    for (int angle = 0; angle < 180; angle += 45) {
      Line spike = new Line(-r * 1.5, 0, r * 1.5, 0);
      spike.setRotate(angle);
      spike.setStroke(Color.web("#0b0e14"));
      spike.setStrokeWidth(r * 0.32);
      spike.setStrokeLineCap(StrokeLineCap.ROUND);
      group.getChildren().add(spike);
    }

    Circle body = new Circle(r);
    body.setFill(new RadialGradient(0, 0, 0.35, 0.35, 0.8, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.web("#8a93a6")),
        new Stop(0.45, Color.web("#2a2f3a")),
        new Stop(1, Color.web("#05070a"))));

    Circle shine = new Circle(-r * 0.36, -r * 0.38, r * 0.22, Color.rgb(255, 255, 255, 0.85));

    group.getChildren().addAll(body, shine);
    group.setMouseTransparent(true);
    return group;
  }

  /** Une croix rouge (pour les drapeaux mal places) */
  static Node cross(double cellSize) {
    double h = cellSize * 0.3;
    Group group = new Group();
    for (int sign : new int[] { 1, -1 }) {
      Line line = new Line(-h, -h * sign, h, h * sign);
      line.setStroke(Color.web("#ff3b52"));
      line.setStrokeWidth(cellSize * 0.08);
      line.setStrokeLineCap(StrokeLineCap.ROUND);
      group.getChildren().add(line);
    }
    group.setEffect(new DropShadow(cellSize * 0.08, Color.rgb(0, 0, 0, 0.6)));
    group.setMouseTransparent(true);
    return group;
  }
}
