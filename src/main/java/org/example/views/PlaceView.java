package org.example.views;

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

/**
 * Interface de gestion des places de parking
 * Permet d'ajouter, modifier, supprimer et consulter les places
 */
public class PlaceView {

    private Stage stage;

    // Composants du formulaire
    private TextField numeroField;
    private ComboBox<String> etageComboBox;
    private ComboBox<String> typeComboBox;
    private ComboBox<String> statutComboBox;

    // Composants de la liste
    private TableView<PlaceData> tableView;
    private ObservableList<PlaceData> placesList;
    private TextField searchField;
    private ComboBox<String> filterStatutComboBox;

    // Labels
    private Label messageLabel;
    private Label statsLabel;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     */
    public PlaceView(Stage stage) {
        this.stage = stage;
        this.placesList = FXCollections.observableArrayList();
        initializeUI();
        loadSampleData(); // Données de test
        updateStats();
    }

    /**
     * Initialise l'interface graphique
     */
    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        // === EN-TÊTE ===
        VBox header = createHeader();
        mainLayout.setTop(header);

        // === FORMULAIRE (GAUCHE) ===
        VBox formSection = createFormSection();

        // === TABLEAU (CENTRE) ===
        VBox tableSection = createTableSection();

        // Layout central
        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(formSection, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        mainLayout.setCenter(centerLayout);

        // Créer la scène
        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Places de Parking");
        stage.show();
    }

    /**
     * Crée l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 20, 0));

        // Titre
        Label titleLabel = new Label("🅿️ Gestion des Places de Parking");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKGREEN);

        // Bouton retour
        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        // Statistiques
        statsLabel = new Label();
        statsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statsLabel.setTextFill(Color.DARKBLUE);

        // Message
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));

        HBox headerTop = new HBox(20);
        headerTop.setAlignment(Pos.CENTER_LEFT);
        headerTop.getChildren().addAll(btnBack, titleLabel);

        header.getChildren().addAll(headerTop, statsLabel, messageLabel);

        return header;
    }

    /**
     * Crée la section formulaire
     */
    private VBox createFormSection() {
        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #e8f5e9; -fx-background-radius: 10;");
        formBox.setPrefWidth(350);

        Label formTitle = new Label("Gérer une place");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Champ Numéro de place
        Label lblNumero = new Label("Numéro de place * :");
        numeroField = new TextField();
        numeroField.setPromptText("Ex: A12, B05, M03");

        // ComboBox Étage/Zone
        Label lblEtage = new Label("Étage/Zone * :");
        etageComboBox = new ComboBox<>();
        etageComboBox.getItems().addAll("Rez-de-chaussée", "Étage 1", "Étage 2", "Étage 3", "Sous-sol", "Extérieur");
        etageComboBox.setPromptText("Sélectionner un étage");
        etageComboBox.setPrefWidth(300);

        // ComboBox Type
        Label lblType = new Label("Type de place * :");
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Normale", "Handicapé", "Moto", "VIP", "Électrique", "Famille");
        typeComboBox.setPromptText("Sélectionner un type");
        typeComboBox.setPrefWidth(300);

        // ComboBox Statut
        Label lblStatut = new Label("Statut * :");
        statutComboBox = new ComboBox<>();
        statutComboBox.getItems().addAll("Libre", "Occupé", "Réservé", "Maintenance", "Hors service");
        statutComboBox.setValue("Libre"); // Par défaut
        statutComboBox.setPrefWidth(300);

        // Boutons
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
                lblEtage, etageComboBox,
                lblType, typeComboBox,
                lblStatut, statutComboBox,
                new Label(""),
                buttonBox
        );

        return formBox;
    }

    /**
     * Crée la section tableau
     */
    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Liste des places");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Barre de recherche et filtre
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("🔍 Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Numéro de place...");
        searchField.setPrefWidth(200);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchPlace(newVal));

        Label lblFilter = new Label("Filtrer par statut :");
        filterStatutComboBox = new ComboBox<>();
        filterStatutComboBox.getItems().addAll("Tous", "Libre", "Occupé", "Réservé", "Maintenance", "Hors service");
        filterStatutComboBox.setValue("Tous");
        filterStatutComboBox.setPrefWidth(150);
        filterStatutComboBox.setOnAction(e -> filterByStatut());

        searchBox.getChildren().addAll(lblSearch, searchField, lblFilter, filterStatutComboBox);

        // Tableau
        tableView = new TableView<>();
        tableView.setItems(placesList);

        // Colonnes
        TableColumn<PlaceData, String> colNumero = new TableColumn<>("Numéro");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colNumero.setPrefWidth(100);

        TableColumn<PlaceData, String> colEtage = new TableColumn<>("Étage/Zone");
        colEtage.setCellValueFactory(new PropertyValueFactory<>("etage"));
        colEtage.setPrefWidth(150);

        TableColumn<PlaceData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(120);

        TableColumn<PlaceData, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(120);

        // Colonne avec couleur selon le statut
        colStatut.setCellFactory(column -> new TableCell<PlaceData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    // Couleur selon le statut
                    switch (item) {
                        case "Libre":
                            setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                            break;
                        case "Occupé":
                            setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                            break;
                        case "Réservé":
                            setStyle("-fx-background-color: #FFF9C4; -fx-text-fill: #F57F17;");
                            break;
                        case "Maintenance":
                        case "Hors service":
                            setStyle("-fx-background-color: #E0E0E0; -fx-text-fill: #616161;");
                            break;
                    }
                }
            }
        });

        tableView.getColumns().addAll(colNumero, colEtage, colType, colStatut);

        // Boutons d'action
        HBox actionButtons = new HBox(10);

        Button btnModify = new Button("✏️ Modifier");
        btnModify.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnModify.setOnAction(e -> modifyPlace());

        Button btnDelete = new Button("🗑️ Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deletePlace());

        Button btnChangeStatut = new Button("🔄 Changer statut");
        btnChangeStatut.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnChangeStatut.setOnAction(e -> changeStatut());

        Button btnRefresh = new Button("🔄 Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> refreshTable());

        actionButtons.getChildren().addAll(btnModify, btnDelete, btnChangeStatut, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableBox;
    }

    /**
     * Ajoute une place
     */
    private void addPlace() {
        String numero = numeroField.getText().trim().toUpperCase();
        String etage = etageComboBox.getValue();
        String type = typeComboBox.getValue();
        String statut = statutComboBox.getValue();

        // VALIDATION
        if (numero.isEmpty() || etage == null || type == null || statut == null) {
            showErrorMessage("❌ Veuillez remplir tous les champs obligatoires (*)");
            return;
        }

        // Vérifier si le numéro existe déjà
        for (PlaceData p : placesList) {
            if (p.getNumero().equals(numero)) {
                showErrorMessage("❌ Cette place existe déjà !");
                return;
            }
        }

        // TODO: TON BINÔME ajoutera l'appel DAO ici
        // placeDAO.ajouterPlace(new Place(numero, etage, type, statut));

        placesList.add(new PlaceData(numero, etage, type, statut));
        showSuccessMessage("✅ Place ajoutée avec succès !");
        clearForm();
        updateStats();
    }

    /**
     * Modifie une place
     */
    private void modifyPlace() {
        PlaceData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner une place à modifier");
            return;
        }

        // Pré-remplir le formulaire
        numeroField.setText(selected.getNumero());
        etageComboBox.setValue(selected.getEtage());
        typeComboBox.setValue(selected.getType());
        statutComboBox.setValue(selected.getStatut());

        showInfoMessage("ℹ️ Modifiez les champs et cliquez sur 'Ajouter' pour sauvegarder");
    }

    /**
     * Supprime une place
     */
    private void deletePlace() {
        PlaceData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner une place à supprimer");
            return;
        }

        // Confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la place ?");
        alert.setContentText("Voulez-vous vraiment supprimer la place " + selected.getNumero() + " ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            // TODO: TON BINÔME ajoutera l'appel DAO
            placesList.remove(selected);
            showSuccessMessage("✅ Place supprimée");
            updateStats();
        }
    }

    /**
     * Change rapidement le statut d'une place
     */
    private void changeStatut() {
        PlaceData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner une place");
            return;
        }

        // Dialogue pour choisir le nouveau statut
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Libre",
                "Libre", "Occupé", "Réservé", "Maintenance", "Hors service");
        dialog.setTitle("Changer le statut");
        dialog.setHeaderText("Place : " + selected.getNumero());
        dialog.setContentText("Nouveau statut :");

        dialog.showAndWait().ifPresent(newStatut -> {
            // TODO: TON BINÔME mettra à jour en BDD
            selected.setStatut(newStatut);
            tableView.refresh();
            updateStats();
            showSuccessMessage("✅ Statut modifié : " + newStatut);
        });
    }

    /**
     * Recherche une place
     */
    private void searchPlace(String query) {
        if (query.isEmpty()) {
            tableView.setItems(placesList);
            return;
        }

        ObservableList<PlaceData> filteredList = FXCollections.observableArrayList();
        for (PlaceData p : placesList) {
            if (p.getNumero().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(p);
            }
        }
        tableView.setItems(filteredList);
    }

    /**
     * Filtre par statut
     */
    private void filterByStatut() {
        String selectedStatut = filterStatutComboBox.getValue();

        if (selectedStatut.equals("Tous")) {
            tableView.setItems(placesList);
            return;
        }

        ObservableList<PlaceData> filteredList = FXCollections.observableArrayList();
        for (PlaceData p : placesList) {
            if (p.getStatut().equals(selectedStatut)) {
                filteredList.add(p);
            }
        }
        tableView.setItems(filteredList);
    }

    /**
     * Met à jour les statistiques
     */
    private void updateStats() {
        int total = placesList.size();
        int libres = 0;
        int occupees = 0;
        int reservees = 0;

        for (PlaceData p : placesList) {
            switch (p.getStatut()) {
                case "Libre": libres++; break;
                case "Occupé": occupees++; break;
                case "Réservé": reservees++; break;
            }
        }

        double tauxOccupation = total > 0 ? (occupees * 100.0 / total) : 0;

        statsLabel.setText(String.format(
                "📊 Total: %d places | 🟢 Libres: %d | 🔴 Occupées: %d | 🟡 Réservées: %d | Taux d'occupation: %.1f%%",
                total, libres, occupees, reservees, tauxOccupation
        ));
    }

    /**
     * Actualise le tableau
     */
    private void refreshTable() {
        // TODO: TON BINÔME rechargera depuis BDD
        updateStats();
        showInfoMessage("🔄 Tableau actualisé");
    }

    /**
     * Efface le formulaire
     */
    private void clearForm() {
        numeroField.clear();
        etageComboBox.setValue(null);
        typeComboBox.setValue(null);
        statutComboBox.setValue("Libre");
    }

    /**
     * Retour au dashboard
     */
    private void backToDashboard() {
        new DashboardView(stage, "admin");
    }

    /**
     * Charge des données de test
     */
    private void loadSampleData() {
        placesList.add(new PlaceData("A01", "Rez-de-chaussée", "Normale", "Libre"));
        placesList.add(new PlaceData("A02", "Rez-de-chaussée", "Handicapé", "Libre"));
        placesList.add(new PlaceData("A12", "Rez-de-chaussée", "Normale", "Occupé"));
        placesList.add(new PlaceData("B05", "Étage 1", "VIP", "Occupé"));
        placesList.add(new PlaceData("M03", "Rez-de-chaussée", "Moto", "Occupé"));
        placesList.add(new PlaceData("E10", "Extérieur", "Électrique", "Réservé"));
        placesList.add(new PlaceData("C15", "Étage 2", "Normale", "Maintenance"));
    }

    // === MESSAGES ===

    private void showSuccessMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setTextFill(Color.GREEN);
    }

    private void showErrorMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setTextFill(Color.RED);
    }

    private void showInfoMessage(String msg) {
        messageLabel.setText(msg);
        messageLabel.setTextFill(Color.BLUE);
    }

    /**
     * Classe interne pour les données de place
     */
    public static class PlaceData {
        private String numero;
        private String etage;
        private String type;
        private String statut;

        public PlaceData(String numero, String etage, String type, String statut) {
            this.numero = numero;
            this.etage = etage;
            this.type = type;
            this.statut = statut;
        }

        // Getters
        public String getNumero() { return numero; }
        public String getEtage() { return etage; }
        public String getType() { return type; }
        public String getStatut() { return statut; }

        // Setter pour le statut (pour changement rapide)
        public void setStatut(String statut) { this.statut = statut; }
    }
}