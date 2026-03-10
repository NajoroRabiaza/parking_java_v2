package org.example.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dashboard - Écran principal après connexion
 * Affiche le menu de navigation moderne avec statistiques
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
        // Layout principal avec dégradé de fond
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #f5f7fa, #c3cfe2);");

        // === EN-TÊTE ===
        VBox header = createHeader();
        mainLayout.setTop(header);

        // === STATISTIQUES RAPIDES ===
        HBox quickStats = createQuickStats();

        // === MENU CENTRAL ===
        GridPane menuGrid = createMenuGrid();

        // Conteneur central
        VBox centerContainer = new VBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.getChildren().addAll(quickStats, menuGrid);

        mainLayout.setCenter(centerContainer);

        // === PIED DE PAGE ===
        HBox footer = createFooter();
        mainLayout.setBottom(footer);

        // Créer la scène
        Scene scene = new Scene(mainLayout, 900, 650);
        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Dashboard");
        stage.show();
    }

    /**
     * Crée l'en-tête moderne
     */
    private VBox createHeader() {
        VBox header = new VBox(3);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 15, 0));

        // Titre principal
        Label titleLabel = new Label("🅿️ PARKING MANAGER");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        titleLabel.setStyle(
                "-fx-text-fill: linear-gradient(to right, #667eea, #764ba2);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        // Message de bienvenue
        Label welcomeLabel = new Label("Bienvenue, " + username + " !");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        welcomeLabel.setTextFill(Color.web("#2c3e50"));

        // Date et heure
        String dateTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy - HH:mm")
        );
        Label dateLabel = new Label(dateTime);
        dateLabel.setFont(Font.font("Arial", 12));
        dateLabel.setTextFill(Color.web("#7f8c8d"));

        header.getChildren().addAll(titleLabel, welcomeLabel, dateLabel);

        return header;
    }

    /**
     * Crée les statistiques rapides (sans revenus)
     */
    private HBox createQuickStats() {
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(5));

        // Stat 1 - Places libres
        VBox stat1 = createStatBox("27", "Places Libres", "#27ae60", "🅿️");

        // Stat 2 - Véhicules
        VBox stat2 = createStatBox("23", "Véhicules", "#3498db", "🚗");

        // Stat 3 - Taux d'occupation
        VBox stat3 = createStatBox("46%", "Occupation", "#e74c3c", "📊");

        statsBox.getChildren().addAll(stat1, stat2, stat3);

        return statsBox;
    }

    /**
     * Crée une boîte de statistique
     */
    private VBox createStatBox(String value, String label, String color, String icon) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15, 25, 15, 25));
        box.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 3);"
        );
        box.setPrefWidth(160);

        // Icône
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(28));

        // Valeur
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));

        // Label
        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        textLabel.setTextFill(Color.web("#7f8c8d"));

        box.getChildren().addAll(iconLabel, valueLabel, textLabel);

        return box;
    }

    /**
     * Crée la grille de menu (2x2)
     */
    private GridPane createMenuGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(10));

        // Carte 1 - Véhicules
        VBox card1 = createMenuCard(
                "🚗",
                "Gestion des Véhicules",
                "Enregistrer les entrées et sorties",
                "#3498db",
                () -> openVehiculesView()
        );

        // Carte 2 - Places
        VBox card2 = createMenuCard(
                "🅿️",
                "Gestion des Places",
                "Gérer les places de parking",
                "#27ae60",
                () -> openPlacesView()
        );

        // Carte 3 - Clients
        VBox card3 = createMenuCard(
                "👤",
                "Gestion des Clients",
                "Gérer les clients et abonnements",
                "#e67e22",
                () -> openClientsView()
        );

        // Carte 4 - Statistiques
        VBox card4 = createMenuCard(
                "📊",
                "Statistiques",
                "Voir les rapports détaillés",
                "#9b59b6",
                () -> openStatsView()
        );

        // Positionner dans la grille
        grid.add(card1, 0, 0);
        grid.add(card2, 1, 0);
        grid.add(card3, 0, 1);
        grid.add(card4, 1, 1);

        return grid;
    }

    /**
     * Crée une carte de menu moderne (taille réduite)
     */
    private VBox createMenuCard(String icon, String title, String description,
                                String color, Runnable action) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefSize(210, 160);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);" +
                        "-fx-cursor: hand;"
        );

        // Icône
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(40));

        // Titre
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(color));
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        // Description
        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 11));
        descLabel.setTextFill(Color.web("#7f8c8d"));
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);

        card.getChildren().addAll(iconLabel, titleLabel, descLabel);

        // Effet hover
        card.setOnMouseEntered(e -> {
            card.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-background-radius: 15;" +
                            "-fx-border-color: " + color + ";" +
                            "-fx-border-width: 3;" +
                            "-fx-border-radius: 15;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 8);" +
                            "-fx-cursor: hand;" +
                            "-fx-scale-x: 1.05;" +
                            "-fx-scale-y: 1.05;"
            );
            titleLabel.setTextFill(Color.WHITE);
            descLabel.setTextFill(Color.web("#ecf0f1"));
        });

        card.setOnMouseExited(e -> {
            card.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 15;" +
                            "-fx-border-color: " + color + ";" +
                            "-fx-border-width: 3;" +
                            "-fx-border-radius: 15;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);" +
                            "-fx-cursor: hand;"
            );
            titleLabel.setTextFill(Color.web(color));
            descLabel.setTextFill(Color.web("#7f8c8d"));
        });

        // Action au clic
        card.setOnMouseClicked(e -> action.run());

        return card;
    }

    /**
     * Crée le pied de page
     */
    private HBox createFooter() {
        HBox footer = new HBox(20);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15, 0, 5, 0));

        // Bouton déconnexion
        Button btnLogout = new Button("🚪 Déconnexion");
        btnLogout.setStyle(
                "-fx-background-color: #e74c3c;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 20;" +
                        "-fx-cursor: hand;"
        );
        btnLogout.setOnAction(e -> logout());

        // Effet hover
        btnLogout.setOnMouseEntered(e ->
                btnLogout.setStyle(
                        "-fx-background-color: #c0392b;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 20;" +
                                "-fx-cursor: hand;"
                )
        );
        btnLogout.setOnMouseExited(e ->
                btnLogout.setStyle(
                        "-fx-background-color: #e74c3c;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 20;" +
                                "-fx-cursor: hand;"
                )
        );

        // Copyright
        Label copyrightLabel = new Label("© 2026 - Système de Gestion de Parking");
        copyrightLabel.setFont(Font.font("Arial", 11));
        copyrightLabel.setTextFill(Color.web("#95a5a6"));

        footer.getChildren().addAll(btnLogout, copyrightLabel);

        return footer;
    }

    /**
     * Ouvre l'écran de gestion des véhicules
     */
    private void openVehiculesView() {
        new VehiculeView(stage);
    }

    /**
     * Ouvre l'écran de gestion des places
     */
    private void openPlacesView() {
        new PlaceView(stage);
    }

    /**
     * Ouvre l'écran de gestion des clients
     */
    private void openClientsView() {
        new ClientView(stage);
    }

    /**
     * Ouvre l'écran des statistiques
     */
    private void openStatsView() {
        new StatsView(stage);
    }

    /**
     * Déconnexion - Retour à l'écran de login
     */
    private void logout() {
        System.out.println("Déconnexion de " + username);
        new LoginView(stage);
    }
}