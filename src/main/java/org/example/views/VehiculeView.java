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
 * Interface de gestion des véhicules
 * Permet d'ajouter, modifier, supprimer et rechercher des véhicules
 */
public class VehiculeView {

    private Stage stage;

    // Composants du formulaire
    private TextField immatriculationField;
    private TextField marqueField;
    private TextField modeleField;
    private TextField couleurField;
    private ComboBox<String> typeComboBox;
    private TextField placeField;

    // Composants de la liste
    private TableView<VehiculeData> tableView;
    private ObservableList<VehiculeData> vehiculesList;
    private TextField searchField;

    // Label pour les messages
    private Label messageLabel;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     */
    public VehiculeView(Stage stage) {
        this.stage = stage;
        this.vehiculesList = FXCollections.observableArrayList();
        initializeUI();
        loadSampleData(); // Données de test (ton binôme remplacera par vraies données BDD)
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

        // Layout central avec formulaire et tableau côte à côte
        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(formSection, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        mainLayout.setCenter(centerLayout);

        // Créer la scène
        Scene scene = new Scene(mainLayout, 1200, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Véhicules");
        stage.show();
    }

    /**
     * Crée l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 20, 0));

        // Titre
        Label titleLabel = new Label("🚗 Gestion des Véhicules");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKBLUE);

        // Bouton retour
        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        // Message
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", 12));

        HBox headerTop = new HBox(20);
        headerTop.setAlignment(Pos.CENTER_LEFT);
        headerTop.getChildren().addAll(btnBack, titleLabel);

        header.getChildren().addAll(headerTop, messageLabel);

        return header;
    }

    /**
     * Crée la section formulaire
     */
    private VBox createFormSection() {
        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 10;");
        formBox.setPrefWidth(350);

        Label formTitle = new Label("Enregistrer un véhicule");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Champ Immatriculation
        Label lblImmat = new Label("Immatriculation * :");
        immatriculationField = new TextField();
        immatriculationField.setPromptText("Ex: AB-123-CD");

        // Champ Marque
        Label lblMarque = new Label("Marque * :");
        marqueField = new TextField();
        marqueField.setPromptText("Ex: Toyota");

        // Champ Modèle
        Label lblModele = new Label("Modèle :");
        modeleField = new TextField();
        modeleField.setPromptText("Ex: Corolla");

        // Champ Couleur
        Label lblCouleur = new Label("Couleur :");
        couleurField = new TextField();
        couleurField.setPromptText("Ex: Bleu");

        // ComboBox Type
        Label lblType = new Label("Type de véhicule * :");
        typeComboBox = new ComboBox<>();
        typeComboBox.getItems().addAll("Voiture", "Moto", "Camion", "SUV");
        typeComboBox.setPromptText("Sélectionner un type");
        typeComboBox.setPrefWidth(300);

        // Champ Numéro de place
        Label lblPlace = new Label("Numéro de place :");
        placeField = new TextField();
        placeField.setPromptText("Ex: A12");

        // Boutons
        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("➕ Ajouter");
        btnAdd.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(120);
        btnAdd.setOnAction(e -> addVehicule());

        Button btnClear = new Button("🔄 Effacer");
        btnClear.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnClear.setPrefWidth(120);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle,
                new Separator(),
                lblImmat, immatriculationField,
                lblMarque, marqueField,
                lblModele, modeleField,
                lblCouleur, couleurField,
                lblType, typeComboBox,
                lblPlace, placeField,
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

        Label tableTitle = new Label("Liste des véhicules dans le parking");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Barre de recherche
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("🔍 Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Rechercher par immatriculation...");
        searchField.setPrefWidth(300);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchVehicule(newVal));

        searchBox.getChildren().addAll(lblSearch, searchField);

        // Tableau
        tableView = new TableView<>();
        tableView.setItems(vehiculesList);

        // Colonnes
        TableColumn<VehiculeData, String> colImmat = new TableColumn<>("Immatriculation");
        colImmat.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colImmat.setPrefWidth(150);

        TableColumn<VehiculeData, String> colMarque = new TableColumn<>("Marque");
        colMarque.setCellValueFactory(new PropertyValueFactory<>("marque"));
        colMarque.setPrefWidth(120);

        TableColumn<VehiculeData, String> colModele = new TableColumn<>("Modèle");
        colModele.setCellValueFactory(new PropertyValueFactory<>("modele"));
        colModele.setPrefWidth(120);

        TableColumn<VehiculeData, String> colCouleur = new TableColumn<>("Couleur");
        colCouleur.setCellValueFactory(new PropertyValueFactory<>("couleur"));
        colCouleur.setPrefWidth(100);

        TableColumn<VehiculeData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(100);

        TableColumn<VehiculeData, String> colPlace = new TableColumn<>("Place");
        colPlace.setCellValueFactory(new PropertyValueFactory<>("place"));
        colPlace.setPrefWidth(80);

        TableColumn<VehiculeData, String> colHeure = new TableColumn<>("Heure d'entrée");
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heureEntree"));
        colHeure.setPrefWidth(150);

        tableView.getColumns().addAll(colImmat, colMarque, colModele, colCouleur, colType, colPlace, colHeure);

        // Boutons d'action
        HBox actionButtons = new HBox(10);

        Button btnModify = new Button("✏️ Modifier");
        btnModify.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnModify.setOnAction(e -> modifyVehicule());

        Button btnDelete = new Button("🗑️ Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deleteVehicule());

        Button btnRefresh = new Button("🔄 Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> refreshTable());

        actionButtons.getChildren().addAll(btnModify, btnDelete, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableBox;
    }

    /**
     * Ajoute un véhicule (validation + ajout)
     */
    private void addVehicule() {
        // Récupérer les valeurs
        String immat = immatriculationField.getText().trim();
        String marque = marqueField.getText().trim();
        String modele = modeleField.getText().trim();
        String couleur = couleurField.getText().trim();
        String type = typeComboBox.getValue();
        String place = placeField.getText().trim();

        // VALIDATION DES CHAMPS
        if (immat.isEmpty() || marque.isEmpty() || type == null) {
            showErrorMessage("❌ Veuillez remplir tous les champs obligatoires (*)");
            return;
        }

        // Validation format immatriculation (exemple simple)
        if (immat.length() < 5) {
            showErrorMessage("❌ L'immatriculation doit contenir au moins 5 caractères");
            return;
        }

        // Vérifier si l'immatriculation existe déjà
        for (VehiculeData v : vehiculesList) {
            if (v.getImmatriculation().equalsIgnoreCase(immat)) {
                showErrorMessage("❌ Cette immatriculation existe déjà !");
                return;
            }
        }

        // TODO: TON BINÔME ajoutera ici l'appel à la méthode DAO pour sauvegarder en BDD
        // Exemple: vehiculeDAO.ajouterVehicule(new Vehicule(immat, marque, modele, couleur, type, place));

        // Pour l'instant, on ajoute juste dans la liste (données temporaires)
        String heureEntree = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        vehiculesList.add(new VehiculeData(immat, marque, modele, couleur, type, place, heureEntree));

        showSuccessMessage("✅ Véhicule ajouté avec succès !");
        clearForm();
    }

    /**
     * Modifie un véhicule sélectionné
     */
    private void modifyVehicule() {
        VehiculeData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un véhicule à modifier");
            return;
        }

        // Pré-remplir le formulaire avec les données sélectionnées
        immatriculationField.setText(selected.getImmatriculation());
        marqueField.setText(selected.getMarque());
        modeleField.setText(selected.getModele());
        couleurField.setText(selected.getCouleur());
        typeComboBox.setValue(selected.getType());
        placeField.setText(selected.getPlace());

        // TODO: TON BINÔME ajoutera la logique de modification en BDD
        showInfoMessage("ℹ️ Modifiez les champs et cliquez sur 'Ajouter' pour sauvegarder");
    }

    /**
     * Supprime un véhicule (sortie du parking)
     */
    private void deleteVehicule() {
        VehiculeData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un véhicule à supprimer");
            return;
        }

        // Confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le véhicule ?");
        alert.setContentText("Voulez-vous vraiment enregistrer la sortie du véhicule " + selected.getImmatriculation() + " ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            // TODO: TON BINÔME ajoutera ici l'appel à la méthode DAO pour supprimer de la BDD
            // Exemple: vehiculeDAO.supprimerVehicule(selected.getId());

            vehiculesList.remove(selected);
            showSuccessMessage("✅ Véhicule supprimé (sortie enregistrée)");
        }
    }

    /**
     * Recherche un véhicule par immatriculation
     */
    private void searchVehicule(String query) {
        if (query.isEmpty()) {
            tableView.setItems(vehiculesList);
            return;
        }

        ObservableList<VehiculeData> filteredList = FXCollections.observableArrayList();
        for (VehiculeData v : vehiculesList) {
            if (v.getImmatriculation().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(v);
            }
        }
        tableView.setItems(filteredList);
    }

    /**
     * Actualise le tableau (recharge les données)
     */
    private void refreshTable() {
        // TODO: TON BINÔME rechargera les données depuis la BDD ici
        // vehiculesList.setAll(vehiculeDAO.getAllVehicules());
        showInfoMessage("🔄 Tableau actualisé");
    }

    /**
     * Efface le formulaire
     */
    private void clearForm() {
        immatriculationField.clear();
        marqueField.clear();
        modeleField.clear();
        couleurField.clear();
        typeComboBox.setValue(null);
        placeField.clear();
    }

    /**
     * Retour au dashboard
     */
    private void backToDashboard() {
        new DashboardView(stage, "admin"); // TODO: Passer le vrai username
    }

    /**
     * Charge des données de test
     * TON BINÔME remplacera ça par de vraies données de la BDD
     */
    private void loadSampleData() {
        vehiculesList.add(new VehiculeData("AB-123-CD", "Toyota", "Corolla", "Bleu", "Voiture", "A12", "10/02/2026 08:30"));
        vehiculesList.add(new VehiculeData("XY-456-ZT", "Honda", "Civic", "Rouge", "Voiture", "B05", "10/02/2026 09:15"));
        vehiculesList.add(new VehiculeData("MN-789-OP", "Yamaha", "MT-07", "Noir", "Moto", "M03", "10/02/2026 10:00"));
    }

    // === MÉTHODES D'AFFICHAGE DES MESSAGES ===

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
     * Classe interne pour représenter les données d'un véhicule dans le tableau
     * TON BINÔME utilisera sa propre classe Vehicule du package models
     */
    public static class VehiculeData {
        private String immatriculation;
        private String marque;
        private String modele;
        private String couleur;
        private String type;
        private String place;
        private String heureEntree;

        public VehiculeData(String immatriculation, String marque, String modele,
                            String couleur, String type, String place, String heureEntree) {
            this.immatriculation = immatriculation;
            this.marque = marque;
            this.modele = modele;
            this.couleur = couleur;
            this.type = type;
            this.place = place;
            this.heureEntree = heureEntree;
        }

        // Getters (nécessaires pour le TableView)
        public String getImmatriculation() { return immatriculation; }
        public String getMarque() { return marque; }
        public String getModele() { return modele; }
        public String getCouleur() { return couleur; }
        public String getType() { return type; }
        public String getPlace() { return place; }
        public String getHeureEntree() { return heureEntree; }
    }
}