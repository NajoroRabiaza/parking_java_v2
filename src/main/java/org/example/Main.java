package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.views.LoginView;

/**
 * Classe principale de l'application
 * Point d'entrée du programme
 */
public class Main extends Application {

    /**
     * Méthode start() - Appelée au démarrage de l'application JavaFX
     * @param primaryStage La fenêtre principale
     */
    @Override
    public void start(Stage primaryStage) {
        // Créer et afficher l'écran de login
        new LoginView(primaryStage);
    }

    /**
     * Point d'entrée du programme
     * @param args Arguments de ligne de commande
     */
    public static void main(String[] args) {
        // Lancer l'application JavaFX
        launch(args);
    }
}