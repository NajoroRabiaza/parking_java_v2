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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Interface de gestion des clients et abonnements
 * Permet d'ajouter, modifier, supprimer et consulter les clients
 */
public class ClientView {

    private Stage stage;

    // Composants du formulaire
    private TextField nomField;
    private TextField prenomField;
    private TextField telephoneField;
    private TextField emailField;
    private ComboBox<String> typeAbonnementComboBox;
    private DatePicker dateDebutPicker;
    private DatePicker dateFinPicker;
    private TextField numeroAbonnementField;

    // Composants de la liste
    private TableView<ClientData> tableView;
    private ObservableList<ClientData> clientsList;
    private TextField searchField;
    private ComboBox<String> filterTypeComboBox;

    // Labels
    private Label messageLabel;
    private Label statsLabel;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     */
    public ClientView(Stage stage) {
        this.stage = stage;
        this.clientsList = FXCollections.observableArrayList();
        initializeUI();
        loadSampleData();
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
        Scene scene = new Scene(mainLayout, 1300, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Clients et Abonnements");
        stage.show();
    }

    /**
     * Crée l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 20, 0));

        // Titre
        Label titleLabel = new Label("👤 Gestion des Clients et Abonnements");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKORANGE);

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
        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(20));
        formBox.setStyle("-fx-background-color: #fff3e0; -fx-background-radius: 10;");
        formBox.setPrefWidth(380);

        Label formTitle = new Label("Ajouter/Modifier un client");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Champ Nom
        Label lblNom = new Label("Nom * :");
        nomField = new TextField();
        nomField.setPromptText("Nom de famille");

        // Champ Prénom
        Label lblPrenom = new Label("Prénom * :");
        prenomField = new TextField();
        prenomField.setPromptText("Prénom");

        // Champ Téléphone
        Label lblTel = new Label("Téléphone * :");
        telephoneField = new TextField();
        telephoneField.setPromptText("Ex: 0612345678");

        // Champ Email
        Label lblEmail = new Label("Email :");
        emailField = new TextField();
        emailField.setPromptText("exemple@email.com");

        // ComboBox Type d'abonnement
        Label lblType = new Label("Type d'abonnement * :");
        typeAbonnementComboBox = new ComboBox<>();
        typeAbonnementComboBox.getItems().addAll(
                "Occasionnel",
                "Abonné Mensuel",
                "Abonné Annuel",
                "Abonné VIP"
        );
        typeAbonnementComboBox.setPromptText("Sélectionner un type");
        typeAbonnementComboBox.setPrefWidth(330);
        typeAbonnementComboBox.setOnAction(e -> handleTypeChange());

        // Numéro d'abonnement
        Label lblNumero = new Label("N° Abonnement :");
        numeroAbonnementField = new TextField();
        numeroAbonnementField.setPromptText("Généré automatiquement");
        numeroAbonnementField.setEditable(false);
        numeroAbonnementField.setStyle("-fx-background-color: #f0f0f0;");

        // Date début
        Label lblDebut = new Label("Date début :");
        dateDebutPicker = new DatePicker();
        dateDebutPicker.setValue(LocalDate.now());
        dateDebutPicker.setPrefWidth(330);

        // Date fin
        Label lblFin = new Label("Date fin :");
        dateFinPicker = new DatePicker();
        dateFinPicker.setPrefWidth(330);

        // Boutons
        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("➕ Ajouter");
        btnAdd.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(130);
        btnAdd.setOnAction(e -> addClient());

        Button btnClear = new Button("🔄 Effacer");
        btnClear.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnClear.setPrefWidth(130);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle,
                new Separator(),
                lblNom, nomField,
                lblPrenom, prenomField,
                lblTel, telephoneField,
                lblEmail, emailField,
                lblType, typeAbonnementComboBox,
                lblNumero, numeroAbonnementField,
                lblDebut, dateDebutPicker,
                lblFin, dateFinPicker,
                new Label(""),
                buttonBox
        );

        return formBox;
    }

    /**
     * Gère le changement de type d'abonnement
     */
    private void handleTypeChange() {
        String type = typeAbonnementComboBox.getValue();
        if (type == null) return;

        LocalDate debut = dateDebutPicker.getValue();
        if (debut == null) debut = LocalDate.now();

        // Calculer automatiquement la date de fin selon le type
        switch (type) {
            case "Abonné Mensuel":
                dateFinPicker.setValue(debut.plusMonths(1));
                numeroAbonnementField.setText("ABM-" + System.currentTimeMillis() % 100000);
                break;
            case "Abonné Annuel":
                dateFinPicker.setValue(debut.plusYears(1));
                numeroAbonnementField.setText("ABA-" + System.currentTimeMillis() % 100000);
                break;
            case "Abonné VIP":
                dateFinPicker.setValue(debut.plusYears(1));
                numeroAbonnementField.setText("VIP-" + System.currentTimeMillis() % 100000);
                break;
            case "Occasionnel":
                dateFinPicker.setValue(null);
                numeroAbonnementField.setText("-");
                break;
        }
    }

    /**
     * Crée la section tableau
     */
    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Liste des clients");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Barre de recherche et filtre
        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("🔍 Rechercher :");
        searchField = new TextField();
        searchField.setPromptText("Nom, prénom ou téléphone...");
        searchField.setPrefWidth(250);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchClient(newVal));

        Label lblFilter = new Label("Filtrer par type :");
        filterTypeComboBox = new ComboBox<>();
        filterTypeComboBox.getItems().addAll("Tous", "Occasionnel", "Abonné Mensuel", "Abonné Annuel", "Abonné VIP");
        filterTypeComboBox.setValue("Tous");
        filterTypeComboBox.setPrefWidth(150);
        filterTypeComboBox.setOnAction(e -> filterByType());

        searchBox.getChildren().addAll(lblSearch, searchField, lblFilter, filterTypeComboBox);

        // Tableau
        tableView = new TableView<>();
        tableView.setItems(clientsList);

        // Colonnes
        TableColumn<ClientData, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(120);

        TableColumn<ClientData, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPrenom.setPrefWidth(120);

        TableColumn<ClientData, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTel.setPrefWidth(120);

        TableColumn<ClientData, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);

        TableColumn<ClientData, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("typeAbonnement"));
        colType.setPrefWidth(130);

        TableColumn<ClientData, String> colNumero = new TableColumn<>("N° Abonnement");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroAbonnement"));
        colNumero.setPrefWidth(120);

        TableColumn<ClientData, String> colDateFin = new TableColumn<>("Date fin");
        colDateFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        colDateFin.setPrefWidth(100);

        // Colonne avec couleur si abonnement expiré
        colDateFin.setCellFactory(column -> new TableCell<ClientData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    // Vérifier si expiré
                    try {
                        LocalDate dateFin = LocalDate.parse(item, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        if (dateFin.isBefore(LocalDate.now())) {
                            setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                        } else if (dateFin.isBefore(LocalDate.now().plusDays(7))) {
                            setStyle("-fx-background-color: #FFF9C4; -fx-text-fill: #F57F17;");
                        } else {
                            setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                        }
                    } catch (Exception e) {
                        setStyle("");
                    }
                }
            }
        });

        tableView.getColumns().addAll(colNom, colPrenom, colTel, colEmail, colType, colNumero, colDateFin);

        // Boutons d'action
        HBox actionButtons = new HBox(10);

        Button btnModify = new Button("✏️ Modifier");
        btnModify.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnModify.setOnAction(e -> modifyClient());

        Button btnDelete = new Button("🗑️ Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deleteClient());

        Button btnRenew = new Button("🔄 Renouveler");
        btnRenew.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnRenew.setOnAction(e -> renewAbonnement());

        Button btnRefresh = new Button("↻ Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> refreshTable());

        actionButtons.getChildren().addAll(btnModify, btnDelete, btnRenew, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        return tableBox;
    }

    /**
     * Ajoute un client
     */
    private void addClient() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String telephone = telephoneField.getText().trim();
        String email = emailField.getText().trim();
        String type = typeAbonnementComboBox.getValue();
        String numero = numeroAbonnementField.getText();
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();

        // VALIDATION
        if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty() || type == null) {
            showErrorMessage("❌ Veuillez remplir tous les champs obligatoires (*)");
            return;
        }

        // Validation téléphone (simple)
        if (telephone.length() < 10) {
            showErrorMessage("❌ Le numéro de téléphone doit contenir au moins 10 chiffres");
            return;
        }

        // Validation email (simple)
        if (!email.isEmpty() && !email.contains("@")) {
            showErrorMessage("❌ L'email n'est pas valide");
            return;
        }

        // Vérifier si le téléphone existe déjà
        for (ClientData c : clientsList) {
            if (c.getTelephone().equals(telephone)) {
                showErrorMessage("❌ Un client avec ce numéro de téléphone existe déjà !");
                return;
            }
        }

        // TODO: TON BINÔME ajoutera l'appel DAO
        // clientDAO.ajouterClient(new Client(...));

        String dateFinStr = dateFin != null ? dateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
        clientsList.add(new ClientData(nom, prenom, telephone, email, type, numero, dateFinStr));

        showSuccessMessage("✅ Client ajouté avec succès !");
        clearForm();
        updateStats();
    }

    /**
     * Modifie un client
     */
    private void modifyClient() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un client à modifier");
            return;
        }

        // Pré-remplir le formulaire
        nomField.setText(selected.getNom());
        prenomField.setText(selected.getPrenom());
        telephoneField.setText(selected.getTelephone());
        emailField.setText(selected.getEmail());
        typeAbonnementComboBox.setValue(selected.getTypeAbonnement());
        numeroAbonnementField.setText(selected.getNumeroAbonnement());

        if (!selected.getDateFin().equals("-")) {
            try {
                LocalDate dateFin = LocalDate.parse(selected.getDateFin(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                dateFinPicker.setValue(dateFin);
            } catch (Exception e) {}
        }

        showInfoMessage("ℹ️ Modifiez les champs et cliquez sur 'Ajouter' pour sauvegarder");
    }

    /**
     * Supprime un client
     */
    private void deleteClient() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un client à supprimer");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le client ?");
        alert.setContentText("Voulez-vous vraiment supprimer " + selected.getPrenom() + " " + selected.getNom() + " ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            // TODO: TON BINÔME ajoutera l'appel DAO
            clientsList.remove(selected);
            showSuccessMessage("✅ Client supprimé");
            updateStats();
        }
    }

    /**
     * Renouvelle un abonnement
     */
    private void renewAbonnement() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showErrorMessage("❌ Veuillez sélectionner un client");
            return;
        }

        if (selected.getTypeAbonnement().equals("Occasionnel")) {
            showErrorMessage("❌ Les clients occasionnels n'ont pas d'abonnement à renouveler");
            return;
        }

        // Calculer nouvelle date de fin
        LocalDate nouvelleDateFin = LocalDate.now();
        if (selected.getTypeAbonnement().contains("Mensuel")) {
            nouvelleDateFin = nouvelleDateFin.plusMonths(1);
        } else {
            nouvelleDateFin = nouvelleDateFin.plusYears(1);
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Renouveler l'abonnement");
        alert.setHeaderText("Client : " + selected.getPrenom() + " " + selected.getNom());
        alert.setContentText("Nouvelle date de fin : " + nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        if (alert.showAndWait().get() == ButtonType.OK) {
            // TODO: TON BINÔME mettra à jour en BDD
            selected.setDateFin(nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            tableView.refresh();
            showSuccessMessage("✅ Abonnement renouvelé jusqu'au " + nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    /**
     * Recherche un client
     */
    private void searchClient(String query) {
        if (query.isEmpty()) {
            tableView.setItems(clientsList);
            return;
        }

        ObservableList<ClientData> filteredList = FXCollections.observableArrayList();
        String lowerQuery = query.toLowerCase();

        for (ClientData c : clientsList) {
            if (c.getNom().toLowerCase().contains(lowerQuery) ||
                    c.getPrenom().toLowerCase().contains(lowerQuery) ||
                    c.getTelephone().contains(query)) {
                filteredList.add(c);
            }
        }
        tableView.setItems(filteredList);
    }

    /**
     * Filtre par type
     */
    private void filterByType() {
        String selectedType = filterTypeComboBox.getValue();

        if (selectedType.equals("Tous")) {
            tableView.setItems(clientsList);
            return;
        }

        ObservableList<ClientData> filteredList = FXCollections.observableArrayList();
        for (ClientData c : clientsList) {
            if (c.getTypeAbonnement().equals(selectedType)) {
                filteredList.add(c);
            }
        }
        tableView.setItems(filteredList);
    }

    /**
     * Met à jour les statistiques
     */
    private void updateStats() {
        int total = clientsList.size();
        int occasionnels = 0;
        int abonnes = 0;
        int expires = 0;

        for (ClientData c : clientsList) {
            if (c.getTypeAbonnement().equals("Occasionnel")) {
                occasionnels++;
            } else {
                abonnes++;
                // Vérifier si expiré
                if (!c.getDateFin().equals("-")) {
                    try {
                        LocalDate dateFin = LocalDate.parse(c.getDateFin(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        if (dateFin.isBefore(LocalDate.now())) {
                            expires++;
                        }
                    } catch (Exception e) {}
                }
            }
        }

        statsLabel.setText(String.format(
                "📊 Total: %d clients | 👤 Occasionnels: %d | 🎫 Abonnés: %d | ⚠️ Abonnements expirés: %d",
                total, occasionnels, abonnes, expires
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
        nomField.clear();
        prenomField.clear();
        telephoneField.clear();
        emailField.clear();
        typeAbonnementComboBox.setValue(null);
        numeroAbonnementField.clear();
        dateDebutPicker.setValue(LocalDate.now());
        dateFinPicker.setValue(null);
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
        clientsList.add(new ClientData("Dupont", "Jean", "0612345678", "jean.dupont@email.com", "Abonné Mensuel", "ABM-12345", "15/03/2026"));
        clientsList.add(new ClientData("Martin", "Marie", "0698765432", "marie.martin@email.com", "Abonné Annuel", "ABA-54321", "10/12/2026"));
        clientsList.add(new ClientData("Bernard", "Paul", "0687654321", "", "Occasionnel", "-", "-"));
        clientsList.add(new ClientData("Dubois", "Sophie", "0656781234", "sophie@email.com", "Abonné VIP", "VIP-99999", "01/01/2027"));
        clientsList.add(new ClientData("Petit", "Luc", "0645678912", "", "Abonné Mensuel", "ABM-11111", "01/02/2026")); // Expiré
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
     * Classe interne pour les données client
     */
    public static class ClientData {
        private String nom;
        private String prenom;
        private String telephone;
        private String email;
        private String typeAbonnement;
        private String numeroAbonnement;
        private String dateFin;

        public ClientData(String nom, String prenom, String telephone, String email,
                          String typeAbonnement, String numeroAbonnement, String dateFin) {
            this.nom = nom;
            this.prenom = prenom;
            this.telephone = telephone;
            this.email = email;
            this.typeAbonnement = typeAbonnement;
            this.numeroAbonnement = numeroAbonnement;
            this.dateFin = dateFin;
        }

        // Getters
        public String getNom() { return nom; }
        public String getPrenom() { return prenom; }
        public String getTelephone() { return telephone; }
        public String getEmail() { return email; }
        public String getTypeAbonnement() { return typeAbonnement; }
        public String getNumeroAbonnement() { return numeroAbonnement; }
        public String getDateFin() { return dateFin; }

        // Setter
        public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    }
}