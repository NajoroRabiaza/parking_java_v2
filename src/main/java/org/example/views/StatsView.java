package org.example.views;

import org.example.dao.UserDAO;
import org.example.enums.UserRole;
import org.example.enums.VehicleType;
import org.example.models.User;
import org.example.services.ParkingService;
import org.example.utils.SessionManager;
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
import java.util.List;

/**
 * Interface des statistiques et rapports
 * Toutes les données viennent de la vraie BDD via ParkingService et UserDAO
 */
public class StatsView {

    private Stage stage;

    // labels pour afficher les vraies stats
    // on les déclare ici pour pouvoir les remplir dans loadStatistics()
    private Label totalPlacesLabel;
    private Label placesLibresLabel;
    private Label placesOccupeesLabel;
    private Label tauxOccupationLabel;
    private Label vehiculesGaresLabel;
    private Label vehiculesTotalLabel;
    private Label totalUsersLabel;
    private Label adminsLabel;
    private Label usersLabel;
    
    // labels pour la repartition des vehicules par type
    private Label voituresLabel;
    private Label motosLabel;
    private Label camionsLabel;

    public StatsView(Stage stage) {
        this.stage = stage;
        initializeUI();
        // on charge les vraies données depuis la BDD
        loadStatistics();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));

        mainLayout.setTop(createHeader());
        mainLayout.setCenter(createCenterContent());

        Scene scene = new Scene(mainLayout, 1000, 580);
        stage.setScene(scene);
        stage.setTitle("Statistiques et Rapports");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(12);
        header.setPadding(new Insets(0, 0, 25, 0));

        Label titleLabel = new Label("Statistiques et Rapports");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.PURPLE);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
        Label dateLabel = new Label("Données en temps réel - " + today);
        dateLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
        dateLabel.setTextFill(Color.GRAY);

        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        Button btnRefresh = new Button("↻ Actualiser");
        btnRefresh.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> loadStatistics());

        HBox headerTop = new HBox(15);
        headerTop.setAlignment(Pos.CENTER_LEFT);
        headerTop.getChildren().addAll(btnBack, btnRefresh, titleLabel);

        header.getChildren().addAll(headerTop, dateLabel);
        return header;
    }

    private VBox createCenterContent() {
        VBox content = new VBox(25);
        content.setAlignment(Pos.TOP_CENTER);

        // grand taux d'occupation au centre
        VBox vueEnsemble = new VBox(8);
        vueEnsemble.setAlignment(Pos.CENTER);

        Label sectionTitle = new Label("Taux d'occupation du parking");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        sectionTitle.setTextFill(Color.DARKBLUE);

        tauxOccupationLabel = new Label("...");
        tauxOccupationLabel.setFont(Font.font("Arial", FontWeight.BOLD, 52));

        vueEnsemble.getChildren().addAll(sectionTitle, tauxOccupationLabel);

        // les 3 cartes de stats
        content.getChildren().addAll(vueEnsemble, createCardsSection());
        return content;
    }

    /**
     * Crée les 3 cartes : Places, Véhicules, Utilisateurs
     * Les labels sont initialisés ici et remplis dans loadStatistics()
     */
    private HBox createCardsSection() {
        HBox section = new HBox(25);
        section.setAlignment(Pos.CENTER);

        // === CARTE 1 : PLACES ===
        totalPlacesLabel    = new Label("...");
        placesLibresLabel   = new Label("...");
        placesOccupeesLabel = new Label("...");

        VBox card1 = buildCard(
                "Places de Parking", "#4CAF50",
                "Total",    totalPlacesLabel,
                "Libres",   placesLibresLabel,
                "Occupees", placesOccupeesLabel
        );

        // === CARTE 2 : VEHICULES PAR TYPE ===
        voituresLabel = new Label("...");
        motosLabel    = new Label("...");
        camionsLabel  = new Label("...");

        VBox card2 = buildCard(
                "Vehicules gares", "#2196F3",
                "Voitures", voituresLabel,
                "Motos",    motosLabel,
                "Camions",  camionsLabel
        );

        // === CARTE 3 : UTILISATEURS ===
        totalUsersLabel = new Label("...");
        adminsLabel     = new Label("...");
        usersLabel      = new Label("...");

        VBox card3 = buildCard(
                "Utilisateurs", "#FF9800",
                "Total",         totalUsersLabel,
                "Admins",        adminsLabel,
                "Utilisateurs",  usersLabel
        );

        section.getChildren().addAll(card1, card2, card3);
        return section;
    }

    /**
     * Construit une carte de statistique avec 3 lignes
     */
    private VBox buildCard(String title, String color,
                           String lbl1, Label val1,
                           String lbl2, Label val2,
                           String lbl3, Label val3) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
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

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(color));

        card.getChildren().addAll(titleLabel, statLine(lbl1, val1), statLine(lbl2, val2), statLine(lbl3, val3));
        return card;
    }

    /**
     * Une ligne de stat = un label texte + un label valeur en gros
     */
    private VBox statLine(String labelText, Label valueLabel) {
        VBox line = new VBox(2);
        line.setAlignment(Pos.CENTER);

        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Arial", 13));
        lbl.setTextFill(Color.GRAY);

        // style commun pour toutes les valeurs
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        valueLabel.setTextFill(Color.DARKBLUE);

        line.getChildren().addAll(lbl, valueLabel);
        return line;
    }

    /**
     * Charge les statistiques depuis la BDD et met a jour tous les labels.
     * Utilise ParkingService.getStatistics() pour les places et vehicules
     * afin d'eviter les appels DAO multiples depuis la vue.
     * UserDAO.getUserCountByRole() remplace le comptage manuel par boucle.
     */
    private void loadStatistics() {
        try {
            ParkingService service = new ParkingService();
            UserDAO userDAO = new UserDAO();

            int[] stats = service.getStatistics();
            int total   = stats[0];
            int libres  = stats[1];
            int occupes = stats[2];

            double taux = total > 0 ? (occupes * 100.0 / total) : 0;

            totalPlacesLabel.setText(String.valueOf(total));
            placesLibresLabel.setText(String.valueOf(libres));
            placesOccupeesLabel.setText(String.valueOf(occupes));

            tauxOccupationLabel.setText(String.format("%.0f%%", taux));
            if (taux < 50) {
                tauxOccupationLabel.setTextFill(Color.GREEN);
            } else if (taux < 80) {
                tauxOccupationLabel.setTextFill(Color.ORANGE);
            } else {
                tauxOccupationLabel.setTextFill(Color.RED);
            }

            // repartition des vehicules actuellement gares par type
            int voitures = service.getVehicleDAO()
                    .getCurrentlyParkedCountByType(VehicleType.VOITURE);
            int motos    = service.getVehicleDAO()
                    .getCurrentlyParkedCountByType(VehicleType.MOTO);
            int camions  = service.getVehicleDAO()
                    .getCurrentlyParkedCountByType(VehicleType.CAMION);

            voituresLabel.setText(String.valueOf(voitures));
            motosLabel.setText(String.valueOf(motos));
            camionsLabel.setText(String.valueOf(camions));

            int nbAdmins = userDAO.getUserCountByRole(UserRole.ADMIN);
            int nbUsers  = userDAO.getUserCountByRole(UserRole.USER);

            totalUsersLabel.setText(String.valueOf(nbAdmins + nbUsers));
            adminsLabel.setText(String.valueOf(nbAdmins));
            usersLabel.setText(String.valueOf(nbUsers));

        } catch (Exception e) {
            System.err.println("[ERREUR] Chargement statistiques : " + e.getMessage());
        }
    }

    private void backToDashboard() {
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }
}