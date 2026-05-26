package org.example.views;

import org.example.dao.ClientDAO;
import org.example.dao.VehicleDAO;
import org.example.models.Client;
import org.example.models.Vehicle;
import org.example.utils.SessionManager;
import org.example.views.ClientView.ClientData;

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
import java.util.List;

import javax.swing.table.TableColumn;
import javax.swing.text.TableView;
import javax.swing.text.TableView.TableCell;

/**
 * Interface de gestion des clients
 * Maintenant reliee a la vraie BDD via ClientDAO
 *
 * RELATION : Client (1) ----> (N) Vehicle ----> (1) ParkingSpot
 * Un client peut avoir plusieurs vehicules dans l'historique
 * La colonne "Place actuelle" montre la place occupee en ce moment
 * en passant par la relation clients → vehicles → parking_spots
 */
public class ClientView {

    private Stage stage;
    private ClientDAO clientDAO;
    private VehicleDAO vehicleDAO;

    // champs du formulaire
    private TextField nomField;
    private TextField prenomField;
    private TextField telephoneField;
    private TextField emailField;
    private ComboBox<String> typeAbonnementComboBox;
    private DatePicker dateDebutPicker;
    private DatePicker dateFinPicker;
    private TextField numeroAbonnementField;

    // tableau principal
    private TableView<ClientData> tableView;
    private ObservableList<ClientData> clientsList;
    private TextField searchField;
    private ComboBox<String> filterTypeComboBox;

    private Label messageLabel;
    private Label statsLabel;

    // pour garder l'id du client selectionne quand on modifie
    private int clientIdEnCours = -1;

    public ClientView(Stage stage) {
        this.stage = stage;
        this.clientsList = FXCollections.observableArrayList();
        this.clientDAO = new ClientDAO();
        this.vehicleDAO = new VehicleDAO();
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

        ScrollPane formScroll = new ScrollPane(formSection);
        formScroll.setFitToWidth(true);
        formScroll.setPrefWidth(400);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        HBox centerLayout = new HBox(20);
        centerLayout.getChildren().addAll(formScroll, tableSection);
        HBox.setHgrow(tableSection, Priority.ALWAYS);
        mainLayout.setCenter(centerLayout);

        Scene scene = new Scene(mainLayout, 1350, 700);
        stage.setScene(scene);
        stage.setTitle("Gestion des Clients");
        stage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(0, 0, 15, 0));

        Label titleLabel = new Label("Gestion des Clients");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKORANGE);

        Button btnBack = new Button("<- Retour au Dashboard");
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

        Label formTitle = new Label("Ajouter / Modifier un client");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        Label lblNom = new Label("Nom * :");
        nomField = new TextField();
        nomField.setPromptText("Nom de famille");

        Label lblPrenom = new Label("Prenom * :");
        prenomField = new TextField();
        prenomField.setPromptText("Prenom");

        Label lblTel = new Label("Telephone * :");
        telephoneField = new TextField();
        telephoneField.setPromptText("Ex: 0612345678");

        Label lblEmail = new Label("Email :");
        emailField = new TextField();
        emailField.setPromptText("exemple@email.com");

        Label lblType = new Label("Type d'abonnement * :");
        typeAbonnementComboBox = new ComboBox<>();
        typeAbonnementComboBox.getItems().addAll("Occasionnel", "Abonne Mensuel", "Abonne Annuel", "Abonne VIP");
        typeAbonnementComboBox.setPromptText("Selectionner un type");
        typeAbonnementComboBox.setPrefWidth(330);
        typeAbonnementComboBox.setOnAction(e -> handleTypeChange());

        Label lblNumero = new Label("N Abonnement :");
        numeroAbonnementField = new TextField();
        numeroAbonnementField.setPromptText("Genere automatiquement");
        numeroAbonnementField.setEditable(false);
        numeroAbonnementField.setStyle("-fx-background-color: #f0f0f0;");

        Label lblDebut = new Label("Date debut :");
        dateDebutPicker = new DatePicker();
        dateDebutPicker.setValue(LocalDate.now());
        dateDebutPicker.setPrefWidth(330);

        Label lblFin = new Label("Date fin :");
        dateFinPicker = new DatePicker();
        dateFinPicker.setPrefWidth(330);

        HBox buttonBox = new HBox(10);

        Button btnSave = new Button("Enregistrer");
        btnSave.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSave.setPrefWidth(130);
        btnSave.setOnAction(e -> saveClient());

        Button btnClear = new Button("Annuler");
        btnClear.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnClear.setPrefWidth(130);
        btnClear.setOnAction(e -> clearForm());

        buttonBox.getChildren().addAll(btnSave, btnClear);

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
            case "Abonne Mensuel":
                dateFinPicker.setValue(debut.plusMonths(1));
                numeroAbonnementField.setText("ABM-" + System.currentTimeMillis() % 100000);
                break;
            case "Abonne Annuel":
                dateFinPicker.setValue(debut.plusYears(1));
                numeroAbonnementField.setText("ABA-" + System.currentTimeMillis() % 100000);
                break;
            case "Abonne VIP":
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
        searchField.setPromptText("Nom, prenom ou telephone...");
        searchField.setPrefWidth(250);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchClient(newVal));

        Label lblFilter = new Label("Filtrer par type :");
        filterTypeComboBox = new ComboBox<>();
        filterTypeComboBox.getItems().addAll("Tous", "Occasionnel", "Abonne Mensuel", "Abonne Annuel", "Abonne VIP");
        filterTypeComboBox.setValue("Tous");
        filterTypeComboBox.setPrefWidth(150);
        filterTypeComboBox.setOnAction(e -> filterByType());

        searchBox.getChildren().addAll(lblSearch, searchField, lblFilter, filterTypeComboBox);

        tableView = new TableView<>();
        tableView.setItems(clientsList);

        TableColumn<ClientData, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(110);

        TableColumn<ClientData, String> colPrenom = new TableColumn<>("Prenom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPrenom.setPrefWidth(110);

        TableColumn<ClientData, String> colTel = new TableColumn<>("Telephone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTel.setPrefWidth(110);

        TableColumn<ClientData, String> colType = new TableColumn<>("Abonnement");
        colType.setCellValueFactory(new PropertyValueFactory<>("typeAbonnement"));
        colType.setPrefWidth(120);

        TableColumn<ClientData, String> colDateFin = new TableColumn<>("Expire le");
        colDateFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        colDateFin.setPrefWidth(100);
        colDateFin.setCellFactory(column -> new TableCell<ClientData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) {
                    setText(null); setStyle("");
                } else {
                    setText(item);
                    try {
                        LocalDate d = LocalDate.parse(item, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        if (d.isBefore(LocalDate.now()))
                            setStyle("-fx-background-color: #FFCDD2; -fx-text-fill: #C62828;");
                        else if (d.isBefore(LocalDate.now().plusDays(7)))
                            setStyle("-fx-background-color: #FFF9C4; -fx-text-fill: #F57F17;");
                        else
                            setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32;");
                    } catch (Exception ignored) { setStyle(""); }
                }
            }
        });

        // === COLONNE CLE : Place actuelle ===
        // C'est la colonne qui montre la relation Client -> Vehicule -> Place
        // Elle interroge la BDD via ClientDAO.getPlaceActuelleByClientId()
        TableColumn<ClientData, String> colPlace = new TableColumn<>("Place actuelle");
        colPlace.setCellValueFactory(new PropertyValueFactory<>("placeActuelle"));
        colPlace.setPrefWidth(110);
        colPlace.setCellFactory(column -> new TableCell<ClientData, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.equals("-")) {
                    setText("Non gare");
                    setStyle("-fx-text-fill: #9E9E9E;");
                } else {
                    setText(item);
                    // vert = le client est actuellement gare
                    setStyle("-fx-background-color: #C8E6C9; -fx-text-fill: #2E7D32; -fx-font-weight: bold;");
                }
            }
        });

        // colonne : nb de visites (historique vehicules du client)
        TableColumn<ClientData, String> colVisites = new TableColumn<>("Nb visites");
        colVisites.setCellValueFactory(new PropertyValueFactory<>("nbVisites"));
        colVisites.setPrefWidth(80);

        tableView.getColumns().addAll(colNom, colPrenom, colTel, colType, colDateFin, colPlace, colVisites);

        HBox actionButtons = new HBox(10);

        Button btnModify = new Button("Modifier");
        btnModify.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnModify.setOnAction(e -> chargerClientDansFormulaire());

        Button btnDelete = new Button("Supprimer");
        btnDelete.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> deleteClient());

        Button btnRenew = new Button("Renouveler");
        btnRenew.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnRenew.setOnAction(e -> renewAbonnement());

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
        btnRefresh.setOnAction(e -> { loadFromDatabase(); updateStats(); showInfoMessage("Tableau rechargé"); });

        actionButtons.getChildren().addAll(btnModify, btnDelete, btnRenew, btnRefresh);

        tableBox.getChildren().addAll(tableTitle, searchBox, tableView, actionButtons);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return tableBox;
    }

    /**
     * Enregistre un client nouveau ou modifie un client existant
     * Si clientIdEnCours == -1 → creation, sinon → mise a jour
     */
    private void saveClient() {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String telephone = telephoneField.getText().trim();
        String email = emailField.getText().trim();
        String type = typeAbonnementComboBox.getValue();
        String numero = numeroAbonnementField.getText();
        LocalDate dateFin = dateFinPicker.getValue();
        LocalDate dateDebut = dateDebutPicker.getValue();

        if (nom.isEmpty() || prenom.isEmpty() || telephone.isEmpty() || type == null) {
            showErrorMessage("Veuillez remplir tous les champs obligatoires (*)");
            return;
        }
        if (telephone.length() < 10) {
            showErrorMessage("Le telephone doit contenir au moins 10 chiffres");
            return;
        }
        if (!email.isEmpty() && !email.contains("@")) {
            showErrorMessage("L'email n'est pas valide");
            return;
        }

        String dateDebutStr  = dateDebut != null  ? dateDebut.toString()  : LocalDate.now().toString();
        String dateFinStr    = dateFin   != null  ? dateFin.toString()    : null;

        if (clientIdEnCours == -1) {
            // CREATION
            // vérifier que le telephone n'existe pas deja
            if (clientDAO.getByTelephone(telephone) != null) {
                showErrorMessage("Un client avec ce numero de telephone existe deja !");
                return;
            }
            Client client = new Client(nom, prenom, telephone, email, type, numero, dateDebutStr, dateFinStr);
            boolean succes = clientDAO.add(client);
            if (succes) {
                showSuccessMessage("Client " + prenom + " " + nom + " ajoute !");
                clearForm();
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("Erreur lors de l'ajout en BDD");
            }
        } else {
            // MODIFICATION
            Client client = clientDAO.getById(clientIdEnCours);
            if (client == null) { showErrorMessage("Client introuvable"); return; }
            client.setNom(nom);
            client.setPrenom(prenom);
            client.setTelephone(telephone);
            client.setEmail(email);
            client.setTypeAbonnement(type);
            client.setNumeroAbonnement(numero);
            client.setDateDebut(dateDebutStr);
            client.setDateFin(dateFinStr);
            boolean succes = clientDAO.update(client);
            if (succes) {
                showSuccessMessage("Client " + prenom + " " + nom + " modifie !");
                clearForm();
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("Erreur lors de la modification");
            }
        }
    }

    /**
     * Charge les donnees du client selectionne dans le formulaire pour modification
     */
    private void chargerClientDansFormulaire() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez selectionner un client a modifier");
            return;
        }

        Client client = clientDAO.getById(selected.getId());
        if (client == null) return;

        // on garde l'id pour savoir qu'on est en mode modification
        clientIdEnCours = client.getId();

        nomField.setText(client.getNom());
        prenomField.setText(client.getPrenom());
        telephoneField.setText(client.getTelephone());
        emailField.setText(client.getEmail() != null ? client.getEmail() : "");
        typeAbonnementComboBox.setValue(client.getTypeAbonnement());
        numeroAbonnementField.setText(client.getNumeroAbonnement() != null ? client.getNumeroAbonnement() : "");

        if (client.getDateDebut() != null) {
            try {
                dateDebutPicker.setValue(LocalDate.parse(client.getDateDebut()));
            } catch (Exception ignored) {}
        }
        if (client.getDateFin() != null) {
            try {
                dateFinPicker.setValue(LocalDate.parse(client.getDateFin()));
            } catch (Exception ignored) {}
        }

        showInfoMessage("Mode modification - cliquez sur Enregistrer pour sauvegarder");
    }

    private void deleteClient() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez selectionner un client a supprimer");
            return;
        }

        // on refuse de supprimer un client actuellement gare dans le parking
        if (!selected.getPlaceActuelle().equals("-")) {
            showErrorMessage("Impossible de supprimer : " + selected.getNomComplet()
                    + " est actuellement gare a la place " + selected.getPlaceActuelle() + " !");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmer la suppression");
        alert.setHeaderText("Supprimer le client ?");
        alert.setContentText("Supprimer " + selected.getNomComplet()
                + " ?\nSon historique de visites sera conserve en BDD.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            boolean succes = clientDAO.delete(selected.getId());
            if (succes) {
                showSuccessMessage("Client supprime");
                loadFromDatabase();
                updateStats();
            } else {
                showErrorMessage("Erreur lors de la suppression");
            }
        }
    }

    private void renewAbonnement() {
        ClientData selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorMessage("Veuillez selectionner un client");
            return;
        }
        if (selected.getTypeAbonnement().equals("Occasionnel")) {
            showErrorMessage("Les clients occasionnels n'ont pas d'abonnement a renouveler");
            return;
        }

        Client client = clientDAO.getById(selected.getId());
        if (client == null) return;

        LocalDate nouvelleDateFin = client.getTypeAbonnement().contains("Mensuel")
                ? LocalDate.now().plusMonths(1)
                : LocalDate.now().plusYears(1);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Renouveler l'abonnement");
        alert.setHeaderText("Client : " + client.getNomComplet());
        alert.setContentText("Nouvelle date de fin : " + nouvelleDateFin);

        if (alert.showAndWait().get() == ButtonType.OK) {
            client.setDateFin(nouvelleDateFin.toString());
            boolean succes = clientDAO.update(client);
            if (succes) {
                showSuccessMessage("Abonnement renouvele jusqu'au " + nouvelleDateFin);
                loadFromDatabase();
            } else {
                showErrorMessage("Erreur lors du renouvellement");
            }
        }
    }

    private void searchClient(String query) {
        if (query.isEmpty()) {
            loadFromDatabase();
            return;
        }
        List<Client> resultats = clientDAO.searchByName(query);
        clientsList.clear();
        for (Client c : resultats) {
            clientsList.add(convertToClientData(c));
        }
    }

    private void filterByType() {
        String sel = filterTypeComboBox.getValue();
        List<Client> tous = clientDAO.getAll();
        clientsList.clear();
        for (Client c : tous) {
            if (sel.equals("Tous") || c.getTypeAbonnement().equals(sel)) {
                clientsList.add(convertToClientData(c));
            }
        }
    }

    /**
     * Charge tous les clients depuis la BDD
     * Pour chaque client on recupere aussi sa place actuelle via la relation
     */
    private void loadFromDatabase() {
        List<Client> clients = clientDAO.getAll();
        clientsList.clear();
        for (Client c : clients) {
            clientsList.add(convertToClientData(c));
        }
    }

    /**
     * Convertit un objet Client (modele BDD) en ClientData (modele tableau JavaFX).
     * C'est ici que la relation Client → Vehicle → ParkingSpot est traversee
     * pour savoir si le client est actuellement gare et dans quelle place.
     *
     * @param c le Client lu depuis la BDD via ClientDAO
     * @return un ClientData pret a etre affiche dans le TableView
     */
    private ClientData convertToClientData(Client c) {
        String placeActuelle = clientDAO.getPlaceActuelleByClientId(c.getId());
        if (placeActuelle == null) placeActuelle = "-";

        int nbVisites = vehicleDAO.getByClientId(c.getId()).size();

        // utilise la methode utilitaire au lieu de dupliquer le try/catch
        String dateFinAff = formatDateForDisplay(c.getDateFin());

        return new ClientData(
                c.getId(), c.getNom(), c.getPrenom(),
                c.getTelephone(), c.getTypeAbonnement(),
                dateFinAff, placeActuelle, nbVisites
        );
    }

    private void updateStats() {
        int total = clientDAO.getClientCount();
        int gares = clientDAO.getClientCurrentlyParkedCount();
        statsLabel.setText(String.format(
                "Total clients : %d  |  Actuellement gares : %d  |  Non gares : %d",
                total, gares, total - gares
        ));
    }

    /**
     * Formate une date stockee en BDD (yyyy-MM-dd) pour l'affichage (dd/MM/yyyy).
     * Centralise la logique de formatage pour eviter la duplication
     * entre convertToClientData et d'autres methodes de la vue.
     *
     * @param dateStr la date au format yyyy-MM-dd, peut etre null
     * @return la date formatee dd/MM/yyyy, ou "-" si null ou invalide
     */
    private String formatDateForDisplay(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return "-";
        try {
            LocalDate date = LocalDate.parse(dateStr);
            return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            System.err.println("[ERREUR] Date malformee en BDD : " + dateStr);
            return "-";
        }
    }


    private void clearForm() {
        clientIdEnCours = -1; // retour en mode creation
        nomField.clear();
        prenomField.clear();
        telephoneField.clear();
        emailField.clear();
        typeAbonnementComboBox.setValue(null);
        numeroAbonnementField.clear();
        dateDebutPicker.setValue(LocalDate.now());
        dateFinPicker.setValue(null);
        messageLabel.setText("");
    }

    private void backToDashboard() {
        new DashboardView(stage, SessionManager.getInstance().getNomConnecte());
    }

    private void showSuccessMessage(String msg) { messageLabel.setText(msg); messageLabel.setTextFill(Color.GREEN); }
    private void showErrorMessage(String msg)   { messageLabel.setText(msg); messageLabel.setTextFill(Color.RED); }
    private void showInfoMessage(String msg)    { messageLabel.setText(msg); messageLabel.setTextFill(Color.DARKBLUE); }

    /**
     * Classe interne pour le TableView
     * Contient les infos du client + sa place actuelle (relation)
     */
    public static class ClientData {
        private int id;
        private String nom;
        private String prenom;
        private String telephone;
        private String typeAbonnement;
        private String dateFin;
        private String placeActuelle; // null ou "-" si pas gare, sinon "P05" etc.
        private int nbVisites;

        public ClientData(int id, String nom, String prenom, String telephone,
                          String typeAbonnement, String dateFin,
                          String placeActuelle, int nbVisites) {
            this.id = id;
            this.nom = nom;
            this.prenom = prenom;
            this.telephone = telephone;
            this.typeAbonnement = typeAbonnement;
            this.dateFin = dateFin;
            this.placeActuelle = placeActuelle;
            this.nbVisites = nbVisites;
        }

        public int getId()               { return id; }
        public String getNom()           { return nom; }
        public String getPrenom()        { return prenom; }
        public String getNomComplet()    { return prenom + " " + nom; }
        public String getTelephone()     { return telephone; }
        public String getTypeAbonnement(){ return typeAbonnement; }
        public String getDateFin()       { return dateFin; }
        public String getPlaceActuelle() { return placeActuelle; }
        public String getNbVisites()     { return String.valueOf(nbVisites); }
    }
}
