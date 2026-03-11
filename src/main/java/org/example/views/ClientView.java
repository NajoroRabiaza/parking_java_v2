package org.example.views;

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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Interface de gestion des clients et abonnements
 * Les données sont gardées en mémoire via une liste STATIQUE
 * → la liste survit quand on quitte et revient dans la vue
 * Pour une vraie persistance il faudrait un ClientDAO + une table "clients" en BDD
 */
public class ClientView {

    private Stage stage;

    private TextField nomField;
    private TextField prenomField;
    private TextField telephoneField;
    private TextField emailField;
    private ComboBox<String> typeAbonnementComboBox;
    private DatePicker dateDebutPicker;
    private DatePicker dateFinPicker;
    private TextField numeroAbonnementField;

    private TableView<ClientData> tableView;
    private TextField searchField;
    private ComboBox<String> filterTypeComboBox;

    private Label messageLabel;
    private Label statsLabel;

    // STATIC = une seule liste pour toute l'application
    // elle n'est pas réinitialisée quand on ferme et rouvre la vue
    // les suppressions et ajouts sont donc gardés pendant toute la session
    private static ObservableList<ClientData> clientsList = null;

    public ClientView(Stage stage) {
        this.stage = stage;

        // on initialise la liste une seule fois
        // si elle existe déjà (on est revenus dans la vue), on la garde telle quelle
        if (clientsList == null) {
            clientsList = FXCollections.observableArrayList();
            loadSampleData(); // données de départ chargées une seule fois
        }

        initializeUI();
        updateStats();
    }

    private void initializeUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));

        mainLayout.setTop(createHeader());

        VBox formSection = createFormSection();
        VBox tableSection = createTableSection();

        ScrollPane formScroll = new ScrollPane(formSection);
        formScroll.setFitToWidth(true);
        formScroll.setPrefWidth(400);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(formScroll, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        mainLayout.setCenter(centerLayout);

        Scene scene = new Scene(mainLayout, 1300, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Clients et Abonnements");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 20, 0));

        Label titleLabel = new Label("Gestion des Clients et Abonnements");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKORANGE);

        Button btnBack = new Button("← Retour au Dashboard");
        btnBack.setStyle("-fx-background-color: #757575; -fx-text-fill: white;");
        btnBack.setOnAction(e -> backToDashboard());

        statsLabel = new Label();
        statsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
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
        formBox.setStyle("-fx-background-color: #fff3e0; -fx-background-radius: 10;");
        formBox.setPrefWidth(380);

        Label formTitle = new Label("Ajouter/Modifier un client");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label lblNom = new Label("Nom * :");
        nomField = new TextField();
        nomField.setPromptText("Nom de famille");

        Label lblPrenom = new Label("Prénom * :");
        prenomField = new TextField();
        prenomField.setPromptText("Prénom");

        Label lblTel = new Label("Téléphone * :");
        telephoneField = new TextField();
        telephoneField.setPromptText("Ex: 0612345678");

        Label lblEmail = new Label("Email :");
        emailField = new TextField();
        emailField.setPromptText("exemple@email.com");

        Label lblType = new Label("Type d'abonnement * :");
        typeAbonnementComboBox = new ComboBox<>();
        typeAbonnementComboBox.getItems().addAll("Occasionnel", "Abonné Mensuel", "Abonné Annuel", "Abonné VIP");
        typeAbonnementComboBox.setPromptText("Sélectionner un type");
        typeAbonnementComboBox.setPrefWidth(330);
        typeAbonnementComboBox.setOnAction(e -> handleTypeChange());

        Label lblNumero = new Label("N° Abonnement :");
        numeroAbonnementField = new TextField();
        numeroAbonnementField.setPromptText("Généré automatiquement");
        numeroAbonnementField.setEditable(false);
        numeroAbonnementField.setStyle("-fx-background-color: #f0f0f0;");

        Label lblDebut = new Label("Date début :");
        dateDebutPicker = new DatePicker();
        dateDebutPicker.setValue(LocalDate.now());
        dateDebutPicker.setPrefWidth(330);

        Label lblFin = new Label("Date fin :");
        dateFinPicker = new DatePicker();
        dateFinPicker.setPrefWidth(330);

        HBox buttonBox = new HBox(10);

        Button btnAdd = new Button("Ajouter");
        btnAdd.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAdd.setPrefWidth(130);
        btnAdd.setOnAction(e -> addClient());

        Button btnClear = new Button("Effacer");
        btnClear.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnClear.setPrefWidth(130);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnAdd, btnClear);

        formBox.getChildren().addAll(
                formTitle, new Separator(),
                lblNom, nomField,
                lblPrenom, prenomField,
                lblTel, telephoneField,
                lblEmail, emailField,
                lblType, typeAbonnementComboBox,
                lblNumero, numeroAbonnementField,
                lblDebut, dateDebutPicker,
                lblFin, dateFinPicker,
                new Label(""), buttonBox
        );

        return formBox;
    }

    private void handleTypeChange() {
        String type = typeAbonnementComboBox.getValue();
        if (type == null) return;
        LocalDate debut = dateDebutPicker.getValue();
        if (debut == null) debut = LocalDate.now();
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

    private VBox createTableSection() {
        VBox tableBox = new VBox(15);

        Label tableTitle = new Label("Liste des clients");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        HBox searchBox = new HBox(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label lblSearch = new Label("Rechercher :");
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

        tableView = new TableView<>();
        tableView.setItems(clientsList);

        TableColumn<ClientData, String> colNom    = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(120);

        TableColumn<ClientData, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPrenom.setPrefWidth(120);

        TableColumn<ClientData, String> colTel    = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTel.setPrefWidth(120);

        TableColumn<ClientData, String> colEmail  = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);

        TableColumn<ClientData, String> colType   = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("typeAbonnement"));
        colType.setPrefWidth(130);

        TableColumn<ClientData, String> colNumero = new TableColumn<>("N° Abonnement");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroAbonnement"));
        colNumero.setPrefWidth(120);

        TableColumn<ClientData, String> colDateFin = new TableColumn<>("Date fin");
        colDateFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        colDateFin.setPrefWidth(100);
        colDateFin.setCellFactory(column -> new TableCell<ClientData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    try {
                        LocalDate dateFin = LocalDate.parse(item, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        if (dateFin.isBefore(LocalDate.now()))
                            setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                        else if (dateFin.isBefore(LocalDate.now().plusDays(7)))
                            setStyle("-fx-background-color: #FFF9C4; -fx-text-fill: #F57F17;");
                        else
                            setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                    } catch (Exception e) {
                        setStyle("");
                    }
                }
            }
        });

        tableView.getColumns().addAll(colNom, colPrenom, colTel, colEmail, colType, colNumero, colDateFin);

        HBox actionButtons = new HBox(10);

        Button btnModify = new Button("Modifier");
        btnModify.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnModify.setOnAction(e -> modifyClient());

        Button btnDelete = new Button("Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deleteClient());

        Button btnRenew = new Button("Renouveler");
        btnRenew.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnRenew.setOnAction(e -> renewAbonnement());

        actionButtons.getChildren().addAll(btnModify, btnDelete, btnRenew);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return tableBox;
    }

    private void addClient() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String telephone = telephoneField.getText().trim();
        String email = emailField.getText().trim();
        String type = typeAbonnementComboBox.getValue();
        String numero = numeroAbonnementField.getText();
        LocalDate dateFin = dateFinPicker.getValue();

        if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty() || type == null) {
            showErrorMessage("Veuillez remplir tous les champs obligatoires (*)");
            return;
        }
        if (telephone.length() < 10) {
            showErrorMessage("Le numéro de téléphone doit contenir au moins 10 chiffres");
            return;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            showErrorMessage("L'email n'est pas valide");
            return;
        }
        for (ClientData c : clientsList) {
            if (c.getTelephone().equals(telephone)) {
                showErrorMessage("Un client avec ce numéro de téléphone existe déjà !");
                return;
            }
        }

        String dateFinStr = dateFin != null ? dateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "-";
        clientsList.add(new ClientData(nom, prenom, telephone, email, type, numero, dateFinStr));
        showSuccessMessage("Client ajouté avec succès !");
        clearForm();
        updateStats();
    }

    private void modifyClient() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez sélectionner un client à modifier");
            return;
        }
        nomField.setText(selected.getNom());
        prenomField.setText(selected.getPrenom());
        telephoneField.setText(selected.getTelephone());
        emailField.setText(selected.getEmail());
        typeAbonnementComboBox.setValue(selected.getTypeAbonnement());
        numeroAbonnementField.setText(selected.getNumeroAbonnement());
        if (!selected.getDateFin().equals("-")) {
            try {
                dateFinPicker.setValue(LocalDate.parse(selected.getDateFin(), DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            } catch (Exception ignored) {}
        }
        showInfoMessage("Modifiez les champs et cliquez sur 'Ajouter' pour sauvegarder");
    }

    private void deleteClient() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez sélectionner un client à supprimer");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le client ?");
        alert.setContentText("Voulez-vous vraiment supprimer " + selected.getPrenom() + " " + selected.getNom() + " ?");
        if (alert.showAndWait().get() == ButtonType.OK) {
            clientsList.remove(selected);
            showSuccessMessage("Client supprimé");
            updateStats();
        }
    }

    private void renewAbonnement() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez sélectionner un client");
            return;
        }
        if (selected.getTypeAbonnement().equals("Occasionnel")) {
            showErrorMessage("Les clients occasionnels n'ont pas d'abonnement à renouveler");
            return;
        }
        LocalDate nouvelleDateFin = selected.getTypeAbonnement().contains("Mensuel")
                ? LocalDate.now().plusMonths(1)
                : LocalDate.now().plusYears(1);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Renouveler l'abonnement");
        alert.setHeaderText("Client : " + selected.getPrenom() + " " + selected.getNom());
        alert.setContentText("Nouvelle date de fin : " + nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        if (alert.showAndWait().get() == ButtonType.OK) {
            selected.setDateFin(nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            tableView.refresh();
            showSuccessMessage("Abonnement renouvelé jusqu'au " + nouvelleDateFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }

    private void searchClient(String query) {
        if (query.isEmpty()) {
            tableView.setItems(clientsList);
            return;
        }
        ObservableList<ClientData> filtered = FXCollections.observableArrayList();
        String lq = query.toLowerCase();
        for (ClientData c : clientsList) {
            if (c.getNom().toLowerCase().contains(lq)
                    || c.getPrenom().toLowerCase().contains(lq)
                    || c.getTelephone().contains(query)) {
                filtered.add(c);
            }
        }
        tableView.setItems(filtered);
    }

    private void filterByType() {
        String sel = filterTypeComboBox.getValue();
        if (sel.equals("Tous")) {
            tableView.setItems(clientsList);
            return;
        }
        ObservableList<ClientData> filtered = FXCollections.observableArrayList();
        for (ClientData c : clientsList) {
            if (c.getTypeAbonnement().equals(sel)) filtered.add(c);
        }
        tableView.setItems(filtered);
    }

    private void updateStats() {
        int total = clientsList.size();
        int occasionnels = 0, abonnes = 0, expires = 0;
        for (ClientData c : clientsList) {
            if (c.getTypeAbonnement().equals("Occasionnel")) {
                occasionnels++;
            } else {
                abonnes++;
                if (!c.getDateFin().equals("-")) {
                    try {
                        if (LocalDate.parse(c.getDateFin(), DateTimeFormatter.ofPattern("dd/MM/yyyy")).isBefore(LocalDate.now()))
                            expires++;
                    } catch (Exception ignored) {}
                }
            }
        }
        statsLabel.setText(String.format(
                "Total: %d  |  Occasionnels: %d  |  Abonnes: %d  |  Expires: %d",
                total, occasionnels, abonnes, expires
        ));
    }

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

    private void loadSampleData() {
        clientsList.add(new ClientData("Dupont", "Jean", "0612345678", "jean.dupont@email.com", "Abonné Mensuel", "ABM-12345", "15/03/2026"));
        clientsList.add(new ClientData("Martin", "Marie", "0698765432", "marie.martin@email.com", "Abonné Annuel", "ABA-54321", "10/12/2026"));
        clientsList.add(new ClientData("Bernard", "Paul", "0687654321", "", "Occasionnel", "-", "-"));
        clientsList.add(new ClientData("Dubois", "Sophie", "0656781234", "sophie@email.com", "Abonné VIP", "VIP-99999", "01/01/2027"));
        clientsList.add(new ClientData("Petit", "Luc", "0645678912", "", "Abonné Mensuel", "ABM-11111", "01/02/2026"));
    }

    private void backToDashboard() {
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }
    

    private void showSuccessMessage(String msg) { messageLabel.setText(msg); messageLabel.setTextFill(Color.GREEN); }
    private void showErrorMessage(String msg)   { messageLabel.setText(msg); messageLabel.setTextFill(Color.RED); }
    private void showInfoMessage(String msg)    { messageLabel.setText(msg); messageLabel.setTextFill(Color.BLUE); }

    public static class ClientData {
        private String nom, prenom, telephone, email, typeAbonnement, numeroAbonnement, dateFin;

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

        public String getNom()              { return nom; }
        public String getPrenom()           { return prenom; }
        public String getTelephone()        { return telephone; }
        public String getEmail()            { return email; }
        public String getTypeAbonnement()   { return typeAbonnement; }
        public String getNumeroAbonnement() { return numeroAbonnement; }
        public String getDateFin()          { return dateFin; }
        public void setDateFin(String d)    { this.dateFin = d; }
    }
}