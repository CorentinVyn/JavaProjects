package com.corentin.view;

import com.corentin.model.Contenu;
import com.corentin.model.Mer;

import javafx.geometry.Insets;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// Le panneau de droite : les nombres et le graphique
public class PanneauStats extends VBox {

  private static final int NB_TOURS_GRAPHIQUE = 300;

  private final Label labelTour = new Label();
  private final Label labelThons = new Label();
  private final Label labelRequins = new Label();
  private final Label labelVides = new Label();

  private final XYChart.Series<Number, Number> serieThons = new XYChart.Series<>();
  private final XYChart.Series<Number, Number> serieRequins = new XYChart.Series<>();

  public PanneauStats(double largeur) {
    setPrefWidth(largeur);
    setSpacing(10);
    setPadding(new Insets(20));
    setStyle("-fx-background-color: #1e1e1e;");

    for (Label l : new Label[] { labelTour, labelThons, labelRequins, labelVides }) {
      l.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
    }

    NumberAxis axeX = new NumberAxis();
    axeX.setForceZeroInRange(false);
    axeX.setLabel("Tour");
    NumberAxis axeY = new NumberAxis();
    axeY.setLabel("Population");

    LineChart<Number, Number> graphique = new LineChart<>(axeX, axeY);
    graphique.setAnimated(false);
    graphique.setCreateSymbols(false);
    graphique.setLegendVisible(false);
    graphique.setPrefHeight(500);
    graphique.getData().add(serieThons);
    graphique.getData().add(serieRequins);

    // memes couleurs que sur la mer (vert et rouge)
    graphique.setStyle("CHART_COLOR_1: limegreen; CHART_COLOR_2: red;");

    getChildren().addAll(labelTour, labelThons, labelRequins, labelVides, graphique);
  }

  public void mettreAJour(Mer mer) {
    int tour = mer.getNumeroTour();
    long thons = mer.compter(Contenu.THON);
    long requins = mer.compter(Contenu.REQUIN);
    long vides = mer.compter(Contenu.VIDE);

    labelTour.setText("Tour : " + tour);
    labelThons.setText("Thons : " + thons);
    labelRequins.setText("Requins : " + requins);
    labelVides.setText("Cases vides : " + vides);

    ajouterPoint(serieThons, tour, thons);
    ajouterPoint(serieRequins, tour, requins);
  }

  private void ajouterPoint(XYChart.Series<Number, Number> serie, int tour, long valeur) {
    serie.getData().add(new XYChart.Data<>(tour, valeur));
    // on garde seulement les 300 derniers tours
    if (serie.getData().size() > NB_TOURS_GRAPHIQUE) {
      serie.getData().remove(0);
    }
  }
}
