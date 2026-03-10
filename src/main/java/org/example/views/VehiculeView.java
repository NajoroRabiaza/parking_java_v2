package org.example.views;

import org.example.models.Car;
import org.example.models.Moto;
import org.example.models.Camion;
import org.example.models.Vehicle;
import org.example.models.ParkingSpot;
import org.example.services.ParkingService;
import org.example.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Interface de gestion des véhicules
 * Reliée au ParkingService pour les vraies opérations BDD
 * - Entrée : ParkingService.entrerVehicule() - trouve une place libre et enregistre
 * - Sortie  : ParkingService.sortirVehicule() - enregistre la sortie et libère la place
 * - Recherche : VehicleDAO.searchByPlate()
 */
public class VehiculeView {

    private Stage stage;

    // le service qui gère la logique métier (entrée/sortie véhicules)
    private ParkingService parkingService;

    // champs du formulaire
    private TextField plaqueField;
    private TextField proprietaireField;
    private ComboBox<String> typeComboBox;

    // tableau
    private TableView<VehiculeData> tableView;
    private ObservableList<VehiculeData> vehiculesList;
    private TextField searchField;

    private Label messageLabel;
    private Label statsLabel;

    public VehiculeView(Stage stage) {
        this.stage = stage;
        this.vehiculesList = FXCollections.observableArrayList();
        this.parkingService = new ParkingService();
        initializeUI();
        // on charge les vrais véhicules depuis la BDD au démarrage
        loadFromDatabase();
        updateStats();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        mainLayout.setTop(createHeader());

        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(createFormSection(), createTableSection());
        HBox.setHgrow(createTableSection(), Priority.ALWAYS);
        mainLayout.setCenter(centerLayout);

        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Véhicules");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(8);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("🚗 Gestion des Véhicules");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKBLUE);

        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        statsLabel = new Label();
        statsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        statsLabel.setTextFill(Color.DARKBLUE);

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));

        HBox headerTop = new HBox(20);
        headerTop.setAlignment(Pos.CENTER_LEFT);
        headerTop.getChildren().addAll(btnBack, titleLabel);

        header.getChildren().addAll(headerTop, statsLabel, messageLabel);
        return header;
    }

    private VBox createFormSection() {
        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 10;");
        formBox.setPrefWidth(340);

        Label formTitle = new Label("Enregistrer une entrée");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // plaque = plateNumber dans le backend
        Label lblPlaque = new Label("Plaque d'immatriculation * :");
        plaqueField = new TextField();
        plaqueField.setPromptText("Ex: AB-123-CD");

        // propriétaire = ownerName dans le backend
        Label lblProp = new Label("Propriétaire * :");
        proprietaireField = new TextField();
        proprietaireField.setPromptText("Nom du propriétaire");

        // les 3 types qui correspondent aux sous-classes : Car, Moto, Camion
        Label lblType = new Label("Type de véhicule * :");
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Voiture", "Moto", "Camion");
        typeComboBox.setPromptText("Sélectionner un type");
        typeComboBox.setPrefWidth(290);

        Label infoPlace = new Label("ℹ️ La place sera assignée automatiquement");
        infoPlace.setFont(Font.font("Arial", 11));
        infoPlace.setTextFill(Color.GRAY);

        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("🚗 Faire entrer");
        btnAdd.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(135);
        btnAdd.setOnAction(e -> addVehicule());

        Button btnClear = new Button("🔄 Effacer");
        btnClear.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnClear.setPrefWidth(115);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle,
                new Separator(),
                lblPlaque, plaqueField,
                lblProp, proprietaireField,
                lblType, typeComboBox,
                infoPlace,
                new Label(""),
                buttonBox
        );

        return formBox;
    }

    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Véhicules actuellement garés");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // barre de recherche
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("🔍 Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Rechercher par plaque...");
        searchField.setPrefWidth(280);
        // la recherche appelle la BDD directement quand on tape
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchVehicule(newVal));

        searchBox.getChildren().addAll(lblSearch, searchField);

        // tableau
        tableView = new TableView<>();
        tableView.setItems(vehiculesList);

        // on n'affiche pas l'id mais on en a besoin pour sortirVehicule()
        TableColumn<VehiculeData, String> colPlaque = new TableColumn<>("Plaque");
        colPlaque.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colPlaque.setPrefWidth(140);

        TableColumn<VehiculeData, String> colProp = new TableColumn<>("Propriétaire");
        colProp.setCellValueFactory(new PropertyValueFactory<>("proprietaire"));
        colProp.setPrefWidth(160);

        TableColumn<VehiculeData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(100);

        TableColumn<VehiculeData, String> colPlace = new TableColumn<>("Place assignée");
        colPlace.setCellValueFactory(new PropertyValueFactory<>("place"));
        colPlace.setPrefWidth(120);

        TableColumn<VehiculeData, String> colHeure = new TableColumn<>("Heure d'entrée");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureEntree"));
        colHeure.setPrefWidth(160);

        tableView.getColumns().addAll(colPlaque, colProp, colType, colPlace, colHeure);

        // boutons d'action
        HBox actionButtons = new HBox(10);

        Button btnSortir = new Button("🚗 Faire sortir");
        btnSortir.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSortir.setOnAction(e -> faireSortir());

        Button btnRefresh = new Button("↻ Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> {
            loadFromDatabase();
            updateStats();
            showInfoMessage("🔄 Tableau rechargé depuis la BDD");
        });

        actionButtons.getChildren().addAll(btnSortir, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableBox;
    }

    /**
     * Enregistre l'entrée d'un véhicule dans le parking
     * Crée le bon objet (Car/Moto/Camion) et appelle ParkingService.entrerVehicule()
     * Le service trouve une place libre et met tout à jour en BDD
     */
    private void addVehicule() {
        String plaque = plaqueField.getText().trim().toUpperCase();
        String proprietaire = proprietaireField.getText().trim();
        String type = typeComboBox.getValue();

        // validations
        if (plaque.isEmpty() || proprietaire.isEmpty() || type == null) {
            showErrorMessage("❌ Veuillez remplir tous les champs obligatoires (*)");
            return;
        }
        if (plaque.length() < 4) {
            showErrorMessage("❌ La plaque doit contenir au moins 4 caractères");
            return;
        }

        // on crée le bon type de véhicule selon le choix
        // polymorphisme - Car, Moto ou Camion
        Vehicle vehicle;
        switch (type) {
            case "Moto":   vehicle = new Moto(plaque, proprietaire);   break;
            case "Camion": vehicle = new Camion(plaque, proprietaire); break;
            default:       vehicle = new Car(plaque, proprietaire);    break;
        }

        // le service trouve automatiquement la première place libre
        ParkingSpot placeLibre = parkingService.trouverPlaceLibre();
        if (placeLibre == null) {
            showErrorMessage("❌ Parking complet ! Aucune place disponible.");
            return;
        }

        // on entre le véhicule - le service fait tout : add vehicle + occupySpot
        boolean succes = parkingService.entrerVehicule(vehicle, placeLibre.getId());

        if (succes) {
            showSuccessMessage("✅ " + plaque + " garé à la place " + placeLibre.getSpotNumber());
            clearForm();
            loadFromDatabase();
            updateStats();
        } else {
            showErrorMessage("❌ Erreur lors de l'enregistrement. Vérifiez la plaque.");
        }
    }

    /**
     * Enregistre la sortie du véhicule sélectionné
     * Appelle ParkingService.sortirVehicule() qui marque exit_time et libère la place
     */
    private void faireSortir() {
        VehiculeData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un véhicule à faire sortir");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de sortie");
        alert.setHeaderText("Enregistrer la sortie ?");
        alert.setContentText("Véhicule : " + selected.getImmatriculation() + "\nPlace : " + selected.getPlace());

        if (alert.showAndWait().get() == ButtonType.OK) {
            // on utilise l'id BDD du véhicule pour appeler sortirVehicule()
            boolean succes = parkingService.sortirVehicule(selected.getId());

            if (succes) {
                showSuccessMessage("✅ Sortie de " + selected.getImmatriculation() + " enregistrée - place libérée");
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("❌ Erreur lors de la sortie");
            }
        }
    }

    /**
     * Recherche dans la BDD par plaque
     * Si champ vide, recharge tout
     */
    private void searchVehicule(String query) {
        if (query.isEmpty()) {
            loadFromDatabase();
            return;
        }

        // on cherche dans la BDD avec LIKE %query%
        List<Vehicle> resultats = parkingService.getVehicleDAO().searchByPlate(query);
        vehiculesList.clear();

        for (Vehicle v : resultats) {
            // on récupère le numéro de place depuis l'id
            String spotNumber = getSpotNumber(v.getParkingSpotId());
            vehiculesList.add(convertToVehiculeData(v, spotNumber));
        }
    }

    /**
     * Charge les véhicules actuellement garés depuis la BDD
     * On utilise getCurrentlyParked() = WHERE exit_time IS NULL
     */
    private void loadFromDatabase() {
        List<Vehicle> vehiculesGares = parkingService.getVehicleDAO().getCurrentlyParked();
        vehiculesList.clear();

        for (Vehicle v : vehiculesGares) {
            String spotNumber = getSpotNumber(v.getParkingSpotId());
            vehiculesList.add(convertToVehiculeData(v, spotNumber));
        }
    }

    /**
     * Convertit un Vehicle (backend) en VehiculeData (pour le tableau)
     */
    private VehiculeData convertToVehiculeData(Vehicle v, String spotNumber) {
        String heureEntree = v.getEntryTime() != null
                ? v.getEntryTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";
        return new VehiculeData(
                v.getId(),
                v.getPlateNumber(),
                v.getOwnerName(),
                v.getVehicleType().name(),
                spotNumber,
                heureEntree
        );
    }

    /**
     * Récupère le numéro de place à partir de l'id
     * (on a l'id dans Vehicle.parkingSpotId mais pas le numéro affiché genre "P01")
     */
    private String getSpotNumber(int spotId) {
        if (spotId <= 0) return "-";
        ParkingSpot spot = parkingService.getSpotDAO().getById(spotId);
        return spot != null ? spot.getSpotNumber() : "?";
    }

    /**
     * Met à jour le compteur en haut
     */
    private void updateStats() {
        int gares = parkingService.getVehicleDAO().getCurrentlyParked().size();
        int libres = parkingService.getSpotDAO().getAvailableSpotsCount();
        statsLabel.setText("🚗 Véhicules garés : " + gares + "  |  🅿️ Places libres : " + libres);
    }

    private void clearForm() {
        plaqueField.clear();
        proprietaireField.clear();
        typeComboBox.setValue(null);
    }

    private void backToDashboard() {
        // on utilise le SessionManager pour avoir le vrai username
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }

    private void showSuccessMessage(String msg) { messageLabel.setText(msg); messageLabel.setTextFill(Color.GREEN); }
    private void showErrorMessage(String msg)   { messageLabel.setText(msg); messageLabel.setTextFill(Color.RED); }
    private void showInfoMessage(String msg)    { messageLabel.setText(msg); messageLabel.setTextFill(Color.BLUE); }

    /**
     * Classe interne pour le TableView
     * Contient un id (pour appeler sortirVehicule) et les champs affichés
     */
    public static class VehiculeData {
        private int id; // id en BDD - nécessaire pour sortirVehicule(id)
        private String immatriculation;
        private String proprietaire;
        private String type;
        private String place;
        private String heureEntree;

        public VehiculeData(int id, String immatriculation, String proprietaire,
                            String type, String place, String heureEntree) {
            this.id = id;
            this.immatriculation = immatriculation;
            this.proprietaire = proprietaire;
            this.type = type;
            this.place = place;
            this.heureEntree = heureEntree;
        }

        public int getId()               { return id; }
        public String getImmatriculation() { return immatriculation; }
        public String getProprietaire()  { return proprietaire; }
        public String getType()          { return type; }
        public String getPlace()         { return place; }
        public String getHeureEntree()   { return heureEntree; }
    }
}