package com.corentin.view;

import com.corentin.model.Monde;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Point d'entrée JavaFX : crée la fenêtre, gère le clavier et lance la boucle d'animation.
 */
public class ParticulesApp extends Application {

    // si l'ordinateur rame, on évite un trop grand saut d'un coup
    private static final double DT_MAX = 0.05;

    private Monde monde;
    private VueMonde vue;
    private long dernierInstant = 0;

    @Override
    public void start(Stage stage) {
        Rectangle2D ecran = Screen.getPrimary().getBounds();
        monde = new Monde(ecran.getWidth(), ecran.getHeight());
        vue = new VueMonde(monde);

        Scene scene = new Scene(new Group(vue.getCanvas()));
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case SPACE -> monde.basculerPause();
                case ESCAPE -> Platform.exit();
                default -> { }
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long maintenant) {
                if (dernierInstant != 0) {
                    double dt = (maintenant - dernierInstant) / 1_000_000_000.0; // ns -> s
                    monde.pas(Math.min(dt, DT_MAX));
                }
                dernierInstant = maintenant;
                vue.dessiner();
            }
        };

        stage.setScene(scene);
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        // Échap ne doit pas juste sortir du plein écran : c'est nous qui le gérons
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.show();
        timer.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
