package org.example.views;

import org.example.services.ParkingService;
import org.example.utils.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dashboard - Ecran principal apres connexion
 * Relie au SessionManager et ParkingService pour afficher les vraies donnees
 */
public class DashboardView {

    private Stage stage;
    private String username;

    // le label de l'heure est un attribut de classe
    // pour pouvoir le mettre a jour depuis la Timeline
    private Label dateLabel;

    public DashboardView(Stage stage, String username) {
        this.stage = stage;
        this.username = username;
        initializeUI();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #f5f7fa, #c3cfe2);");

        mainLayout.setTop(createHeader());
        mainLayout.setCenter(createCenter());
        mainLayout.setBottom(createFooter());

        Scene scene = new Scene(mainLayout, 900, 650);
        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Dashboard");
        stage.show();

        // horloge en temps reel : on met a jour le label toutes les secondes
        startClock();
    }

    private VBox createHeader() {
        VBox header = new VBox(3);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("PARKING MASTER");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        titleLabel.setStyle(
                "-fx-text-fill: linear-gradient(to right, #667eea, #764ba2);" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );

        // badge ADMIN si l'utilisateur est admin
        String roleLabel = SessionManager.getInstance().estAdmin() ? "  [ADMIN]" : "";
        Label welcomeLabel = new Label("Bienvenue, " + username + roleLabel + " !");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        welcomeLabel.setTextFill(Color.web("#2c3e50"));

        // on cree le label de date/heure ici
        // il sera mis a jour par startClock()
        dateLabel = new Label(getCurrentDateTimeStr());
        dateLabel.setFont(Font.font("Arial", 12));
        dateLabel.setTextFill(Color.web("#7f8c8d"));

        header.getChildren().addAll(titleLabel, welcomeLabel, dateLabel);
        return header;
    }

    /**
     * Lance une horloge qui met a jour le label de date toutes les secondes
     * Timeline = une boucle JavaFX qui tourne en arriere-plan
     */
    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            dateLabel.setText(getCurrentDateTimeStr());
        }));
        clock.setCycleCount(Timeline.INDEFINITE); // boucle infinie
        clock.play();
    }

    private String getCurrentDateTimeStr() {
        return LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy - HH:mm:ss")
        );
    }

    /**
     * Les stats rapides reliees a la vraie BDD
     * On utilise ParkingService pour recuperer les vraies valeurs
     */
    private HBox createQuickStats() {
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(5));

        int libres = 0;
        int vehiculesGares = 0;
        int taux = 0;

        try {
            ParkingService service = new ParkingService();
            int total = service.getSpotDAO().getTotalSpots();
            libres = service.getSpotDAO().getAvailableSpotsCount();
            vehiculesGares = service.getVehicleDAO().getCurrentlyParked().size();
            int occupes = total - libres;
            taux = total > 0 ? (occupes * 100 / total) : 0;
        } catch (Exception e) {
            System.out.println("Erreur chargement stats dashboard : " + e.getMessage());
        }

        // couleur du taux selon l'occupation
        String tauxCouleur = taux < 50 ? "#27ae60" : (taux < 80 ? "#e67e22" : "#e74c3c");

        // on passe maintenant une icone a chaque stat box
        VBox stat1 = createStatBox(String.valueOf(libres),    "Places Libres",    "#27ae60", "P");
        VBox stat2 = createStatBox(String.valueOf(vehiculesGares), "Vehicules Gares", "#3498db", "V");
        VBox stat3 = createStatBox(taux + "%",                "Occupation",       tauxCouleur, "%");

        statsBox.getChildren().addAll(stat1, stat2, stat3);
        return statsBox;
    }

    /**
     * Cree une carte de stat avec une icone, une valeur et un label
     * @param value  la valeur numerique a afficher en grand
     * @param label  le texte descriptif en dessous
     * @param color  la couleur de la valeur
     * @param icon   l'icone affichee en haut de la carte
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

        // icone en haut (lettre ou symbole)
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        iconLabel.setTextFill(Color.web(color));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));

        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        textLabel.setTextFill(Color.web("#7f8c8d"));

        box.getChildren().addAll(iconLabel, valueLabel, textLabel);
        return box;
    }

    private VBox createCenter() {
        VBox centerContainer = new VBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.getChildren().addAll(createQuickStats(), createMenuGrid());
        return centerContainer;
    }

    private GridPane createMenuGrid() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(10));

        // on passe maintenant une icone en premier parametre a chaque carte
        VBox card1 = createMenuCard("Vehicules",  "Gestion des Vehicules", "Enregistrer entrees et sorties", "#3498db", () -> new VehiculeView(stage));
        VBox card2 = createMenuCard("Places",     "Gestion des Places",    "Gerer les places de parking",    "#27ae60", () -> new PlaceView(stage));
        VBox card3 = createMenuCard("Clients",    "Gestion des Clients",   "Gerer les clients et abonnements","#e67e22", () -> new ClientView(stage));
        VBox card4 = createMenuCard("Stats",      "Statistiques",          "Voir les rapports detailles",    "#9b59b6", () -> new StatsView(stage));

        grid.add(card1, 0, 0);
        grid.add(card2, 1, 0);
        grid.add(card3, 0, 1);
        grid.add(card4, 1, 1);

        return grid;
    }

    /**
     * Cree une carte de menu cliquable avec effet hover
     * @param icon        texte court affiche en haut (ex: "Vehicules")
     * @param title       titre de la section
     * @param description sous-titre gris
     * @param color       couleur principale de la carte
     * @param action      ce qui se passe quand on clique
     */
    private VBox createMenuCard(String icon, String title, String description, String color, Runnable action) {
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

        // icone (label texte court en haut)
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        iconLabel.setTextFill(Color.web(color));
        iconLabel.setStyle(
                "-fx-background-color: " + color + "22;" + // couleur avec transparence
                "-fx-background-radius: 8;" +
                "-fx-padding: 5 10 5 10;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web(color));
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 11));
        descLabel.setTextFill(Color.web("#7f8c8d"));
        descLabel.setWrapText(true);
        descLabel.setAlignment(Pos.CENTER);

        card.getChildren().addAll(iconLabel, titleLabel, descLabel);

        // effet hover : la carte se colorie quand on passe la souris dessus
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
            iconLabel.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.25);" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 5 10 5 10;"
            );
            iconLabel.setTextFill(Color.WHITE);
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
            iconLabel.setStyle(
                    "-fx-background-color: " + color + "22;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 5 10 5 10;"
            );
            iconLabel.setTextFill(Color.web(color));
        });

        card.setOnMouseClicked(e -> action.run());
        return card;
    }

    private HBox createFooter() {
        HBox footer = new HBox(20);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(15, 0, 5, 0));

        Button btnLogout = new Button("Deconnexion");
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

        btnLogout.setOnMouseEntered(e -> btnLogout.setStyle(
                "-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 13px;" +
                "-fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 20; -fx-cursor: hand;"
        ));
        btnLogout.setOnMouseExited(e -> btnLogout.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 13px;" +
                "-fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 20; -fx-cursor: hand;"
        ));

        Label copyrightLabel = new Label("2026 - Systeme de Gestion de Parking");
        copyrightLabel.setFont(Font.font("Arial", 11));
        copyrightLabel.setTextFill(Color.web("#95a5a6"));

        footer.getChildren().addAll(btnLogout, copyrightLabel);
        return footer;
    }

    /**
     * Deconnexion - on vide le SessionManager et on retourne au login
     */
    private void logout() {
        SessionManager.getInstance().deconnecter();
        new LoginView(stage);
    }
}
