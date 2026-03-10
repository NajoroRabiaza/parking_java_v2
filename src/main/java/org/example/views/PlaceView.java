package org.example.views;

import org.example.dao.ParkingSpotDAO;
import org.example.models.ParkingSpot;
import org.example.enums.SpotType;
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
import java.util.List;

/**
 * Interface de gestion des places de parking
 * Reliée à ParkingSpotDAO pour les vraies opérations BDD
 * Types de places : NORMAL, HANDICAPE, ELECTRIQUE (matches SpotType enum)
 */
public class PlaceView {

    private Stage stage;

    // le DAO qui accède à la table parking_spots
    private ParkingSpotDAO spotDAO;

    // champs du formulaire
    private TextField numeroField;
    private ComboBox<String> typeComboBox;

    // tableau
    private TableView<PlaceData> tableView;
    private ObservableList<PlaceData> placesList;
    private TextField searchField;
    private ComboBox<String> filterStatutComboBox;

    private Label messageLabel;
    private Label statsLabel;

    public PlaceView(Stage stage) {
        this.stage = stage;
        this.placesList = FXCollections.observableArrayList();
        this.spotDAO = new ParkingSpotDAO();
        initializeUI();
        // chargement des vraies places depuis la BDD
        loadFromDatabase();
        updateStats();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        mainLayout.setTop(createHeader());

        HBox centerLayout = new HBox(20);
        VBox formSection = createFormSection();
        VBox tableSection = createTableSection();
        centerLayout.getChildren().addAll(formSection, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);
        mainLayout.setCenter(centerLayout);

        Scene scene = new Scene(mainLayout, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Places de Parking");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(8);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("🅿️ Gestion des Places de Parking");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKGREEN);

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
        VBox formBox = new VBox(14);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 10;");
        formBox.setPrefWidth(320);

        Label formTitle = new Label("Ajouter une place");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // numéro de place - ex: P01, A12
        Label lblNumero = new Label("Numéro de place * :");
        numeroField = new TextField();
        numeroField.setPromptText("Ex: P21, A05");

        // type - les 3 valeurs du SpotType enum
        Label lblType = new Label("Type de place * :");
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("NORMAL", "HANDICAPE", "ELECTRIQUE");
        typeComboBox.setPromptText("Sélectionner un type");
        typeComboBox.setPrefWidth(270);

        Label infoAdmin = new Label("ℹ️ Suppression : uniquement si la place est libre");
        infoAdmin.setFont(Font.font("Arial", 10));
        infoAdmin.setTextFill(Color.GRAY);
        infoAdmin.setWrapText(true);

        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("➕ Ajouter");
        btnAdd.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(120);
        btnAdd.setOnAction(e -> addPlace());

        Button btnClear = new Button("🔄 Effacer");
        btnClear.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnClear.setPrefWidth(120);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle,
                new Separator(),
                lblNumero, numeroField,
                lblType, typeComboBox,
                infoAdmin,
                new Label(""),
                buttonBox
        );

        return formBox;
    }

    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Liste de toutes les places");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // barre de recherche et filtre
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("🔍 Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Numéro de place...");
        searchField.setPrefWidth(180);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchPlace(newVal));

        Label lblFilter = new Label("Filtrer :");
        filterStatutComboBox = new ComboBox<>();
        filterStatutComboBox.getItems().addAll("Tous", "Libre", "Occupé");
        filterStatutComboBox.setValue("Tous");
        filterStatutComboBox.setPrefWidth(120);
        filterStatutComboBox.setOnAction(e -> filterByStatut());

        searchBox.getChildren().addAll(lblSearch, searchField, lblFilter, filterStatutComboBox);

        // tableau
        tableView = new TableView<>();
        tableView.setItems(placesList);

        TableColumn<PlaceData, String> colNumero = new TableColumn<>("Numéro");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colNumero.setPrefWidth(100);

        TableColumn<PlaceData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(140);

        // colonne statut avec couleur verte/rouge
        TableColumn<PlaceData, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(120);
        colStatut.setCellFactory(column -> new TableCell<PlaceData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Libre")) {
                        setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                    } else {
                        setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                    }
                }
            }
        });

        tableView.getColumns().addAll(colNumero, colType, colStatut);

        // boutons d'action
        HBox actionButtons = new HBox(10);

        Button btnDelete = new Button("🗑️ Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deletePlace());

        Button btnToggle = new Button("🔄 Changer statut");
        btnToggle.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnToggle.setOnAction(e -> toggleStatut());

        Button btnRefresh = new Button("↻ Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> {
            loadFromDatabase();
            updateStats();
            showInfoMessage("🔄 Liste rechargée depuis la BDD");
        });

        actionButtons.getChildren().addAll(btnDelete, btnToggle, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableBox;
    }

    /**
     * Ajoute une nouvelle place en BDD
     * Le numéro est converti en majuscules
     */
    private void addPlace() {
        String numero = numeroField.getText().trim().toUpperCase();
        String type = typeComboBox.getValue();

        if (numero.isEmpty() || type == null) {
            showErrorMessage("❌ Veuillez remplir tous les champs (*)");
            return;
        }

        // vérifier que le numéro n'existe pas déjà dans notre liste
        for (PlaceData p : placesList) {
            if (p.getNumero().equals(numero)) {
                showErrorMessage("❌ La place " + numero + " existe déjà !");
                return;
            }
        }

        // on crée l'objet ParkingSpot avec le SpotType enum
        // SpotType.valueOf() convertit le String "NORMAL" en SpotType.NORMAL
        ParkingSpot newSpot = new ParkingSpot(numero, SpotType.valueOf(type));
        boolean succes = spotDAO.add(newSpot);

        if (succes) {
            showSuccessMessage("✅ Place " + numero + " ajoutée avec succès !");
            clearForm();
            loadFromDatabase();
            updateStats();
        } else {
            showErrorMessage("❌ Erreur lors de l'ajout. Numéro déjà existant ?");
        }
    }

    /**
     * Supprime une place - uniquement si elle est libre
     * On ne peut pas supprimer une place occupée
     */
    private void deletePlace() {
        PlaceData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner une place à supprimer");
            return;
        }

        // sécurité : on ne supprime pas une place occupée
        if (selected.getStatut().equals("Occupé")) {
            showErrorMessage("❌ Impossible de supprimer une place occupée ! Faites d'abord sortir le véhicule.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la place ?");
        alert.setContentText("Supprimer la place " + selected.getNumero() + " (" + selected.getType() + ") ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            boolean succes = spotDAO.delete(selected.getId());
            if (succes) {
                showSuccessMessage("✅ Place " + selected.getNumero() + " supprimée");
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("❌ Erreur lors de la suppression");
            }
        }
    }

    /**
     * Change le statut d'une place (Libre ↔ Occupé)
     * Utile pour corriger manuellement en cas d'erreur dans le système
     */
    private void toggleStatut() {
        PlaceData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner une place");
            return;
        }

        // on récupère l'objet depuis la BDD pour avoir les vraies données
        ParkingSpot spot = spotDAO.getById(selected.getId());
        if (spot == null) {
            showErrorMessage("❌ Place introuvable en BDD");
            return;
        }

        String nouveauStatut = spot.isOccupied() ? "Libre" : "Occupé";

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Changer le statut");
        confirm.setHeaderText("Place : " + spot.getSpotNumber());
        confirm.setContentText("Changer le statut vers : " + nouveauStatut + "\n⚠️ Ceci ne met pas à jour le véhicule associé.");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                // on inverse l'état de la place et on met à jour en BDD
                spot.setOccupied(!spot.isOccupied());
                if (!spot.isOccupied()) spot.setCurrentVehicleId(0);
                spotDAO.update(spot);
                loadFromDatabase();
                updateStats();
                showSuccessMessage("✅ Statut de " + spot.getSpotNumber() + " → " + nouveauStatut);
            }
        });
    }

    private void searchPlace(String query) {
        if (query.isEmpty()) {
            tableView.setItems(placesList);
            return;
        }
        ObservableList<PlaceData> filtered = FXCollections.observableArrayList();
        for (PlaceData p : placesList) {
            if (p.getNumero().toLowerCase().contains(query.toLowerCase())) filtered.add(p);
        }
        tableView.setItems(filtered);
    }

    private void filterByStatut() {
        String selected = filterStatutComboBox.getValue();
        if (selected.equals("Tous")) { tableView.setItems(placesList); return; }
        ObservableList<PlaceData> filtered = FXCollections.observableArrayList();
        for (PlaceData p : placesList) {
            if (p.getStatut().equals(selected)) filtered.add(p);
        }
        tableView.setItems(filtered);
    }

    /**
     * Charge toutes les places depuis la BDD
     * Convertit chaque ParkingSpot en PlaceData pour le tableau
     */
    private void loadFromDatabase() {
        List<ParkingSpot> spots = spotDAO.getAll();
        placesList.clear();
        for (ParkingSpot s : spots) {
            String statut = s.isOccupied() ? "Occupé" : "Libre";
            placesList.add(new PlaceData(s.getId(), s.getSpotNumber(), s.getSpotType().name(), statut));
        }
        // réappliquer le filtre actif si besoin
        filterByStatut();
    }

    private void updateStats() {
        int total = spotDAO.getTotalSpots();
        int libres = spotDAO.getAvailableSpotsCount();
        int occupees = total - libres;
        double taux = total > 0 ? (occupees * 100.0 / total) : 0;
        statsLabel.setText(String.format(
                "📊 Total : %d places  |  🟢 Libres : %d  |  🔴 Occupées : %d  |  Taux d'occupation : %.1f%%",
                total, libres, occupees, taux
        ));
    }

    private void clearForm() {
        numeroField.clear();
        typeComboBox.setValue(null);
    }

    private void backToDashboard() {
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }

    private void showSuccessMessage(String msg) { messageLabel.setText(msg); messageLabel.setTextFill(Color.GREEN); }
    private void showErrorMessage(String msg)   { messageLabel.setText(msg); messageLabel.setTextFill(Color.RED); }
    private void showInfoMessage(String msg)    { messageLabel.setText(msg); messageLabel.setTextFill(Color.BLUE); }

    /**
     * Classe interne pour le TableView
     * On a besoin de l'id pour les opérations BDD (delete, update)
     */
    public static class PlaceData {
        private int id; // id en BDD - nécessaire pour delete/update
        private String numero;
        private String type;
        private String statut;

        public PlaceData(int id, String numero, String type, String statut) {
            this.id = id;
            this.numero = numero;
            this.type = type;
            this.statut = statut;
        }

        public int getId()       { return id; }
        public String getNumero()  { return numero; }
        public String getType()    { return type; }
        public String getStatut()  { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
    }
}