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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Interface des statistiques et rapports
 * Affiche les données globales du parking
 */
public class StatsView {

    private Stage stage;

    // Labels pour les statistiques
    private Label totalPlacesLabel;
    private Label placesLibresLabel;
    private Label placesOccupeesLabel;
    private Label tauxOccupationLabel;
    private Label vehiculesLabel;
    private Label clientsLabel;
    private Label abonnesLabel;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     */
    public StatsView(Stage stage) {
        this.stage = stage;
        initializeUI();
        loadStatistics();
    }

    /**
     * Initialise l'interface graphique
     */
    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));

        // === EN-TÊTE ===
        VBox header = createHeader();
        mainLayout.setTop(header);

        // === CONTENU CENTRAL ===
        VBox centerContent = createCenterContent();
        mainLayout.setCenter(centerContent);

        // Créer la scène
        Scene scene = new Scene(mainLayout, 1000, 550);
        stage.setScene(scene);
        stage.setTitle("Statistiques et Rapports");
        stage.show();
    }

    /**
     * Crée l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(15);
        header.setPadding(new Insets(0, 0, 30, 0));

        // Titre
        Label titleLabel = new Label("📊 Statistiques et Rapports");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.PURPLE);

        // Sous-titre avec date
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
        Label dateLabel = new Label("Données du " + today);
        dateLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        dateLabel.setTextFill(Color.GRAY);

        // Bouton retour
        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        HBox headerTop = new HBox(20);
        headerTop.setAlignment(Pos.CENTER_LEFT);
        headerTop.getChildren().addAll(btnBack, titleLabel);

        header.getChildren().addAll(headerTop, dateLabel);

        return header;
    }

    /**
     * Crée le contenu central avec toutes les stats
     */
    private VBox createCenterContent() {
        VBox content = new VBox(30);
        content.setAlignment(Pos.TOP_CENTER);

        // Section 1 : Vue d'ensemble
        VBox vueEnsemble = createVueEnsembleSection();

        // Section 2 : Détails parking
        HBox detailsParking = createDetailsParkingSection();

        content.getChildren().addAll(vueEnsemble, detailsParking);

        return content;
    }

    /**
     * Crée la section vue d'ensemble
     */
    private VBox createVueEnsembleSection() {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);

        Label sectionTitle = new Label("📈 Vue d'ensemble");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        sectionTitle.setTextFill(Color.DARKBLUE);

        // Taux d'occupation
        tauxOccupationLabel = new Label();
        tauxOccupationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 48));

        Label tauxLabel = new Label("Taux d'occupation du parking");
        tauxLabel.setFont(Font.font("Arial", 18));
        tauxLabel.setTextFill(Color.GRAY);

        section.getChildren().addAll(sectionTitle, tauxOccupationLabel, tauxLabel);

        return section;
    }

    /**
     * Crée la section détails parking
     */
    private HBox createDetailsParkingSection() {
        HBox section = new HBox(30);
        section.setAlignment(Pos.CENTER);

        // Carte Places
        VBox placesCard = createStatCard(
                "🅿️ Places de Parking",
                "#4CAF50",
                "Total", "0",
                "Libres", "0",
                "Occupées", "0"
        );
        totalPlacesLabel = (Label) ((VBox) placesCard.getChildren().get(1)).getChildren().get(1);
        placesLibresLabel = (Label) ((VBox) placesCard.getChildren().get(2)).getChildren().get(1);
        placesOccupeesLabel = (Label) ((VBox) placesCard.getChildren().get(3)).getChildren().get(1);

        // Carte Véhicules
        VBox vehiculesCard = createStatCard(
                "🚗 Véhicules",
                "#2196F3",
                "Actuellement", "0",
                "Entrées du jour", "0",
                "Sorties du jour", "0"
        );
        vehiculesLabel = (Label) ((VBox) vehiculesCard.getChildren().get(1)).getChildren().get(1);

        // Carte Clients
        VBox clientsCard = createStatCard(
                "👤 Clients",
                "#FF9800",
                "Total", "0",
                "Abonnés actifs", "0",
                "Occasionnels", "0"
        );
        clientsLabel = (Label) ((VBox) clientsCard.getChildren().get(1)).getChildren().get(1);
        abonnesLabel = (Label) ((VBox) clientsCard.getChildren().get(2)).getChildren().get(1);

        section.getChildren().addAll(placesCard, vehiculesCard, clientsCard);

        return section;
    }

    /**
     * Crée une carte de statistique
     */
    private VBox createStatCard(String title, String color, String label1, String value1,
                                String label2, String value2, String label3, String value3) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(25));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-width: 3;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);"
        );
        card.setPrefWidth(280);
        card.setAlignment(Pos.CENTER);

        // Titre
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.web(color));

        // Stats
        VBox stat1 = createStatLine(label1, value1);
        VBox stat2 = createStatLine(label2, value2);
        VBox stat3 = createStatLine(label3, value3);

        card.getChildren().addAll(titleLabel, stat1, stat2, stat3);

        return card;
    }

    /**
     * Crée une ligne de statistique
     */
    private VBox createStatLine(String label, String value) {
        VBox line = new VBox(3);
        line.setAlignment(Pos.CENTER);

        Label labelWidget = new Label(label);
        labelWidget.setFont(Font.font("Arial", 14));
        labelWidget.setTextFill(Color.GRAY);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.DARKBLUE);

        line.getChildren().addAll(labelWidget, valueLabel);

        return line;
    }

    /**
     * Charge les statistiques
     * TON BINÔME récupérera les vraies données depuis la BDD
     */
    private void loadStatistics() {
        // DONNÉES DE TEST (simulation)
        // Ton binôme remplacera par de vraies requêtes SQL

        // Places
        int totalPlaces = 50;
        int placesOccupees = 23;
        int placesLibres = totalPlaces - placesOccupees;
        double tauxOccupation = (placesOccupees * 100.0) / totalPlaces;

        totalPlacesLabel.setText(String.valueOf(totalPlaces));
        placesLibresLabel.setText(String.valueOf(placesLibres));
        placesOccupeesLabel.setText(String.valueOf(placesOccupees));

        // Taux d'occupation avec couleur
        tauxOccupationLabel.setText(String.format("%.0f%%", tauxOccupation));
        if (tauxOccupation < 50) {
            tauxOccupationLabel.setTextFill(Color.GREEN);
        } else if (tauxOccupation < 80) {
            tauxOccupationLabel.setTextFill(Color.ORANGE);
        } else {
            tauxOccupationLabel.setTextFill(Color.RED);
        }

        // Véhicules
        vehiculesLabel.setText("23");

        // Clients
        clientsLabel.setText("45");
        abonnesLabel.setText("32");
    }

    /**
     * Retour au dashboard
     */
    private void backToDashboard() {
        new DashboardView(stage, "admin");
    }
}