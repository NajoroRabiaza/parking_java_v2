package org.example.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Dashboard - Écran principal après connexion
 * Affiche le menu de navigation et les statistiques
 */
public class DashboardView {

    private Stage stage;
    private String username;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     * @param username Le nom de l'utilisateur connecté
     */
    public DashboardView(Stage stage, String username) {
        this.stage = stage;
        this.username = username;
        initializeUI();
    }

    /**
     * Initialise l'interface graphique
     */
    private void initializeUI() {
        // Layout principal
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));

        // === EN-TÊTE ===
        VBox header = createHeader();
        mainLayout.setTop(header);

        // === MENU CENTRAL ===
        VBox menuCenter = createMenu();
        mainLayout.setCenter(menuCenter);

        // === PIED DE PAGE ===
        Label footerLabel = new Label("© 2026 - Système de Gestion de Parking");
        footerLabel.setFont(Font.font("Arial", 12));
        footerLabel.setTextFill(Color.GRAY);
        BorderPane.setAlignment(footerLabel, Pos.CENTER);
        mainLayout.setBottom(footerLabel);

        // Créer la scène
        Scene scene = new Scene(mainLayout, 700, 600);
        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Dashboard");
        stage.show();
    }

    /**
     * Crée l'en-tête du dashboard
     * @return VBox contenant l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 0, 30, 0));

        // Titre
        Label titleLabel = new Label("Tableau de Bord");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.DARKBLUE);

        // Message de bienvenue
        Label welcomeLabel = new Label("Bienvenue, " + username + " !");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        welcomeLabel.setTextFill(Color.GRAY);

        header.getChildren().addAll(titleLabel, welcomeLabel);

        return header;
    }

    /**
     * Crée le menu principal avec les boutons de navigation
     * @return VBox contenant le menu
     */
    private VBox createMenu() {
        VBox menu = new VBox(20);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));

        // Bouton Gestion des Véhicules
        Button btnVehicules = createMenuButton(
                "🚗 Gestion des Véhicules",
                "Enregistrer entrées/sorties, consulter la liste",
                "#2196F3"
        );
        btnVehicules.setOnAction(e -> openVehiculesView());

        // Bouton Gestion des Places
        Button btnPlaces = createMenuButton(
                "🅿️ Gestion des Places",
                "Gérer les places de parking",
                "#4CAF50"
        );
        btnPlaces.setOnAction(e -> openPlacesView());

        // Bouton Gestion des Clients
        Button btnClients = createMenuButton(
                "👤 Gestion des Clients",
                "Gérer les clients et abonnements",
                "#FF9800"
        );
        btnClients.setOnAction(e -> openClientsView());

        // Bouton Statistiques
        Button btnStats = createMenuButton(
                "📊 Statistiques",
                "Voir les statistiques et rapports",
                "#9C27B0"
        );
        btnStats.setOnAction(e -> openStatsView());

        // Bouton Déconnexion
        Button btnLogout = createMenuButton(
                "🚪 Déconnexion",
                "Se déconnecter de l'application",
                "#F44336"
        );
        btnLogout.setOnAction(e -> logout());

        menu.getChildren().addAll(
                btnVehicules,
                btnPlaces,
                btnClients,
                btnStats,
                btnLogout
        );

        return menu;
    }

    /**
     * Crée un bouton de menu stylisé
     * @param title Titre du bouton
     * @param description Description du bouton
     * @param color Couleur du bouton
     * @return Button stylisé
     */
    private Button createMenuButton(String title, String description, String color) {
        Button button = new Button(title + "\n" + description);
        button.setPrefWidth(400);
        button.setPrefHeight(70);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        // Effet au survol
        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: derive(" + color + ", -10%);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 16px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: " + color + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 16px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        return button;
    }

    /**
     * Ouvre l'écran de gestion des véhicules
     */
    private void openVehiculesView() {
        // TODO: Créer VehiculeView
        System.out.println("Ouverture de la gestion des véhicules...");
        // new VehiculeView(stage);
    }

    /**
     * Ouvre l'écran de gestion des places
     */
    private void openPlacesView() {
        // TODO: Créer PlaceView
        System.out.println("Ouverture de la gestion des places...");
        // new PlaceView(stage);
    }

    /**
     * Ouvre l'écran de gestion des clients
     */
    private void openClientsView() {
        // TODO: Créer ClientView
        System.out.println("Ouverture de la gestion des clients...");
        // new ClientView(stage);
    }

    /**
     * Ouvre l'écran des statistiques
     */
    private void openStatsView() {
        // TODO: Créer StatsView
        System.out.println("Ouverture des statistiques...");
        // new StatsView(stage);
    }

    /**
     * Déconnexion - Retour à l'écran de login
     */
    private void logout() {
        System.out.println("Déconnexion de " + username);
        new LoginView(stage);
    }
}