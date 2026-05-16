package org.example.views;

import org.example.dao.ClientDAO;
import org.example.models.Car;
import org.example.models.Moto;
import org.example.models.Camion;
import org.example.models.Client;
import org.example.models.Vehicle;
import org.example.models.ParkingSpot;
import org.example.services.ParkingService;
import org.example.utils.SessionManager;
import org.example.views.VehiculeView.VehiculeData;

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
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.table.TableColumn;
import javax.swing.text.TableView;
import javax.swing.text.TableView.TableCell;

/**
 * Interface de gestion des vehicules
 * Avec selection du client proprietaire lors de l'entree
 * RELATION : Client ---> Vehicle ---> ParkingSpot
 */
public class VehiculeView {

    private Stage stage;
    private ParkingService parkingService;
    private ClientDAO clientDAO;

    private TextField plaqueField;
    private TextField proprietaireField;
    private ComboBox<String> typeComboBox;

    // ComboBox pour selectionner le client proprietaire du vehicule
    // c'est la cle de la relation Client --> Vehicle
    private ComboBox<Client> clientComboBox;

    private TableView<VehiculeData> tableView;
    private ObservableList<VehiculeData> vehiculesList;
    private TextField searchField;

    private Label messageLabel;
    private Label statsLabel;

    public VehiculeView(Stage stage) {
        this.stage = stage;
        this.vehiculesList = FXCollections.observableArrayList();
        this.parkingService = new ParkingService();
        this.clientDAO = new ClientDAO();
        initializeUI();
        loadFromDatabase();
        updateStats();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));
        mainLayout.setTop(createHeader());

        VBox formSection = createFormSection();
        VBox tableSection = createTableSection();

        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(formSection, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);
        mainLayout.setCenter(centerLayout);

        Scene scene = new Scene(mainLayout, 1250, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Vehicules");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(8);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("Gestion des Vehicules");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKBLUE);

        Button btnBack = new Button("<- Retour au Dashboard");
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
        formBox.setPrefWidth(350);

        Label formTitle = new Label("Enregistrer une entree");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label lblPlaque = new Label("Plaque d'immatriculation * :");
        plaqueField = new TextField();
        plaqueField.setPromptText("Ex: AB-123-CD");

        Label lblProp = new Label("Proprietaire * :");
        proprietaireField = new TextField();
        proprietaireField.setPromptText("Nom du proprietaire");

        Label lblType = new Label("Type de vehicule * :");
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Voiture", "Moto", "Camion");
        typeComboBox.setPromptText("Selectionner un type");
        typeComboBox.setPrefWidth(300);

        // ComboBox client - lie le vehicule a un client existant
        // c'est ce lien qui cree la relation Client → Vehicle → ParkingSpot
        Label lblClient = new Label("Client (optionnel) :");
        clientComboBox = new ComboBox<>();
        clientComboBox.setPrefWidth(300);
        clientComboBox.setPromptText("-- Selectionner un client --");
        chargerClientsComboBox();

        // quand on selectionne un client, on pre-remplit le champ proprietaire
        clientComboBox.setOnAction(e -> {
            Client selected = clientComboBox.getValue();
            if (selected != null) {
                proprietaireField.setText(selected.getNomComplet());
            }
        });

        Label infoPlace = new Label("La place sera assignee automatiquement");
        infoPlace.setFont(Font.font("Arial", 11));
        infoPlace.setTextFill(Color.GRAY);

        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("Faire entrer");
        btnAdd.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(135);
        btnAdd.setOnAction(e -> addVehicule());

        Button btnClear = new Button("Effacer");
        btnClear.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnClear.setPrefWidth(115);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle, new Separator(),
                lblPlaque, plaqueField,
                lblProp, proprietaireField,
                lblType, typeComboBox,
                lblClient, clientComboBox,
                infoPlace,
                new Label(""), buttonBox
        );

        return formBox;
    }

    /**
     * Charge la liste des clients dans le ComboBox
     */
    private void chargerClientsComboBox() {
        List<Client> clients = clientDAO.getAll();
        clientComboBox.getItems().clear();
        clientComboBox.getItems().add(null); // option vide = pas de client
        clientComboBox.getItems().addAll(clients);
    }

    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Vehicules actuellement gares");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Rechercher par plaque...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, old, newVal) -> searchVehicule(newVal));

        searchBox.getChildren().addAll(lblSearch, searchField);

        tableView = new TableView<>();
        tableView.setItems(vehiculesList);

        TableColumn<VehiculeData, String> colPlaque = new TableColumn<>("Plaque");
        colPlaque.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colPlaque.setPrefWidth(120);

        TableColumn<VehiculeData, String> colProp = new TableColumn<>("Proprietaire");
        colProp.setCellValueFactory(new PropertyValueFactory<>("proprietaire"));
        colProp.setPrefWidth(140);

        // colonne Client - montre quel client est lie au vehicule
        // "-" si le vehicule n'est lie a aucun client
        TableColumn<VehiculeData, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colClient.setPrefWidth(140);
        colClient.setCellFactory(column -> new TableCell<VehiculeData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) {
                    setText("Occasionnel");
                    setStyle("-fx-text-fill: #9E9E9E;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #1565C0; -fx-font-weight: bold;");
                }
            }
        });

        // colonne Type avec badge couleur
        TableColumn<VehiculeData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(90);
        colType.setCellFactory(column -> new TableCell<VehiculeData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                switch (item) {
                    case "VOITURE": setStyle("-fx-background-color: #BBDEFB; -fx-text-fill: #1565C0; -fx-font-weight: bold;"); break;
                    case "MOTO":    setStyle("-fx-background-color: #FFE0B2; -fx-text-fill: #E65100; -fx-font-weight: bold;"); break;
                    case "CAMION":  setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #B71C1C; -fx-font-weight: bold;"); break;
                    default: setStyle(""); break;
                }
            }
        });

        TableColumn<VehiculeData, String> colPlace = new TableColumn<>("Place");
        colPlace.setCellValueFactory(new PropertyValueFactory<>("place"));
        colPlace.setPrefWidth(70);

        TableColumn<VehiculeData, String> colHeure = new TableColumn<>("Entree");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureEntree"));
        colHeure.setPrefWidth(130);

        // colonne duree de stationnement
        TableColumn<VehiculeData, String> colDuree = new TableColumn<>("Duree");
        colDuree.setCellValueFactory(new PropertyValueFactory<>("duree"));
        colDuree.setPrefWidth(90);
        colDuree.setCellFactory(column -> new TableCell<VehiculeData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) { setText(null); setStyle(""); return; }
                setText(item);
                try {
                    int h = Integer.parseInt(item.split("h")[0].trim());
                    if (h >= 8)      setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                    else if (h >= 3) setStyle("-fx-background-color: #FFF9C4; -fx-text-fill: #F57F17;");
                    else             setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                } catch (Exception ignored) { setStyle(""); }
            }
        });

        tableView.getColumns().addAll(colPlaque, colProp, colClient, colType, colPlace, colHeure, colDuree);

        HBox actionButtons = new HBox(10);

        Button btnSortir = new Button("Faire sortir");
        btnSortir.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSortir.setOnAction(e -> faireSortir());

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> { loadFromDatabase(); updateStats(); showInfoMessage("Tableau rechargé"); });

        actionButtons.getChildren().addAll(btnSortir, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return tableBox;
    }

    /**
     * Enregistre l'entree d'un vehicule dans le parking.
     * Workflow :
     *   1. Valider les champs obligatoires
     *   2. Recuperer le client selectionne (optionnel)
     *   3. Creer le bon sous-type de Vehicle via ParkingService.creerVehicule()
     *   4. Trouver automatiquement une place libre
     *   5. Appeler ParkingService.entrerVehicule() qui gere la BDD
     *   6. Rafraichir le tableau et les stats
     */
    private void addVehicule() {
        String plaque       = plaqueField.getText().trim().toUpperCase();
        String proprietaire = proprietaireField.getText().trim();
        String type         = typeComboBox.getValue();

        // validation des champs obligatoires
        if (plaque.isEmpty() || proprietaire.isEmpty() || type == null) {
            showErrorMessage("Veuillez remplir tous les champs obligatoires (*)");
            return;
        }
        if (plaque.length() < 4) {
            showErrorMessage("La plaque doit contenir au moins 4 caracteres");
            return;
        }

        // le client est optionnel : null = client occasionnel sans compte
        // si un client est selectionne, son id est lie au vehicule (relation FK)
        Client clientSelectionne = clientComboBox.getValue();
        int clientId = clientSelectionne != null ? clientSelectionne.getId() : 0;

        // on utilise la factory method de ParkingService au lieu du switch inline
        // cela centralise la creation des vehicules en un seul endroit
        Vehicle vehicle = ParkingService.creerVehicule(type, plaque, proprietaire, clientId);

        // le service trouve la premiere place libre automatiquement
        ParkingSpot placeLibre = parkingService.trouverPlaceLibre();
        if (placeLibre == null) {
            showErrorMessage("Parking complet ! Aucune place disponible.");
            return;
        }

        // entrerVehicule() fait : vehicleDAO.add() + spotDAO.occupySpot()
        boolean succes = parkingService.entrerVehicule(vehicle, placeLibre.getId());

        if (succes) {
            String msg = plaque + " gare a la place " + placeLibre.getSpotNumber();
            if (clientSelectionne != null) {
                msg += " (Client : " + clientSelectionne.getNomComplet() + ")";
            }
            showSuccessMessage(msg);
            clearForm();
            loadFromDatabase();
            updateStats();
        } else {
            showErrorMessage("Erreur lors de l'enregistrement. Verifiez la plaque.");
        }
    }

    private void faireSortir() {
        VehiculeData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez selectionner un vehicule a faire sortir");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de sortie");
        alert.setHeaderText("Enregistrer la sortie ?");
        alert.setContentText("Vehicule : " + selected.getImmatriculation()
                + "\nPlace : " + selected.getPlace()
                + "\nDuree : " + selected.getDuree());

        if (alert.showAndWait().get() == ButtonType.OK) {
            boolean succes = parkingService.sortirVehicule(selected.getId());
            if (succes) {
                showSuccessMessage(selected.getImmatriculation() + " sorti - place liberee");
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("Erreur lors de la sortie");
            }
        }
    }

    private void searchVehicule(String query) {
        if (query.isEmpty()) { loadFromDatabase(); return; }
        List<Vehicle> resultats = parkingService.getVehicleDAO().searchByPlate(query);
        vehiculesList.clear();
        for (Vehicle v : resultats) vehiculesList.add(convertToVehiculeData(v));
    }

    private void loadFromDatabase() {
        List<Vehicle> vehiculesGares = parkingService.getVehicleDAO().getCurrentlyParked();
        vehiculesList.clear();
        for (Vehicle v : vehiculesGares) vehiculesList.add(convertToVehiculeData(v));
    }

    private VehiculeData convertToVehiculeData(Vehicle v) {
        String heureEntree = v.getEntryTime() != null
                ? v.getEntryTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";

        String duree = "-";
        if (v.getEntryTime() != null && v.getExitTime() == null) {
            duree = calculerDuree(v.getEntryTime());
        }

        // on recupere le nom du client lie au vehicule
        String nomClient = "-";
        if (v.getClientId() > 0) {
            Client c = clientDAO.getById(v.getClientId());
            if (c != null) nomClient = c.getNomComplet();
        }

        String spotNumber = "-";
        if (v.getParkingSpotId() > 0) {
            ParkingSpot spot = parkingService.getSpotDAO().getById(v.getParkingSpotId());
            if (spot != null) spotNumber = spot.getSpotNumber();
        }

        return new VehiculeData(
                v.getId(), v.getPlateNumber(), v.getOwnerName(),
                v.getVehicleType().name(), spotNumber, heureEntree, duree, nomClient
        );
    }

    private String calculerDuree(LocalDateTime entree) {
        Duration duree = Duration.between(entree, LocalDateTime.now());
        long totalMinutes = duree.toMinutes();
        if (totalMinutes < 1) return "< 1min";
        long heures = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (heures == 0)      return minutes + "min";
        else if (minutes == 0) return heures + "h";
        else                  return heures + "h " + minutes + "min";
    }

    private void updateStats() {
        int gares = parkingService.getVehicleDAO().getCurrentlyParked().size();
        int libres = parkingService.getSpotDAO().getAvailableSpotsCount();
        statsLabel.setText("Vehicules gares : " + gares + "  |  Places libres : " + libres);
    }

    private void clearForm() {
        plaqueField.clear();
        proprietaireField.clear();
        typeComboBox.setValue(null);
        clientComboBox.setValue(null);
        chargerClientsComboBox();
    }

    private void backToDashboard() {
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }

    private void showSuccessMessage(String msg) { messageLabel.setText(msg); messageLabel.setTextFill(Color.GREEN); }
    private void showErrorMessage(String msg)   { messageLabel.setText(msg); messageLabel.setTextFill(Color.RED); }
    private void showInfoMessage(String msg)    { messageLabel.setText(msg); messageLabel.setTextFill(Color.BLUE); }

    public static class VehiculeData {
        private int id;
        private String immatriculation, proprietaire, type, place, heureEntree, duree, nomClient;

        public VehiculeData(int id, String immatriculation, String proprietaire,
                            String type, String place, String heureEntree,
                            String duree, String nomClient) {
            this.id = id;
            this.immatriculation = immatriculation;
            this.proprietaire = proprietaire;
            this.type = type;
            this.place = place;
            this.heureEntree = heureEntree;
            this.duree = duree;
            this.nomClient = nomClient;
        }

        public int getId()                 { return id; }
        public String getImmatriculation() { return immatriculation; }
        public String getProprietaire()    { return proprietaire; }
        public String getType()            { return type; }
        public String getPlace()           { return place; }
        public String getHeureEntree()     { return heureEntree; }
        public String getDuree()           { return duree; }
        public String getNomClient()       { return nomClient; }
    }
}
