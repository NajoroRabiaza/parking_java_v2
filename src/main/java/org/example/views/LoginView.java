package org.example.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Écran de connexion (Login)
 * Permet à l'utilisateur de s'authentifier
 */
public class LoginView {

    private Stage stage;

    // Composants de l'interface
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;

    /**
     * Constructeur
     * @param stage La fenêtre principale
     */
    public LoginView(Stage stage) {
        this.stage = stage;
        initializeUI();
    }

    /**
     * Initialise l'interface graphique
     */
    private void initializeUI() {
        // Titre
        Label titleLabel = new Label("Gestion de Parking");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKBLUE);

        Label subtitleLabel = new Label("Connexion");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.GRAY);

        // Champ Username
        Label usernameLabel = new Label("Nom d'utilisateur :");
        usernameField = new TextField();
        usernameField.setPromptText("Entrez votre nom d'utilisateur");
        usernameField.setMaxWidth(300);

        // Champ Password
        Label passwordLabel = new Label("Mot de passe :");
        passwordField = new PasswordField();
        passwordField.setPromptText("Entrez votre mot de passe");
        passwordField.setMaxWidth(300);

        // Message d'erreur/succès
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));

        // Bouton Connexion
        Button loginButton = new Button("Se connecter");
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        loginButton.setPrefWidth(150);
        loginButton.setOnAction(e -> handleLogin());

        // Permettre la connexion avec la touche Entrée
        passwordField.setOnAction(e -> handleLogin());

        // Layout principal
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordField,
                messageLabel,
                loginButton
        );

        // Créer la scène
        Scene scene = new Scene(layout, 500, 450);
        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Connexion");
        stage.show();
    }

    /**
     * Gère la tentative de connexion
     * Valide les champs et authentifie l'utilisateur
     */
    private void handleLogin() {
        // Récupérer les valeurs des champs
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Validation : vérifier que les champs ne sont pas vides
        if (username.isEmpty() || password.isEmpty()) {
            showErrorMessage("Veuillez remplir tous les champs !");
            return;
        }

        // Validation : longueur minimale
        if (username.length() < 3) {
            showErrorMessage("Le nom d'utilisateur doit contenir au moins 3 caractères !");
            return;
        }

        if (password.length() < 4) {
            showErrorMessage("Le mot de passe doit contenir au moins 4 caractères !");
            return;
        }

        // TODO: Ici, ton binôme ajoutera la vérification dans la base de données
        // Pour l'instant, on utilise des identifiants de test
        if (authenticateUser(username, password)) {
            showSuccessMessage("Connexion réussie ! Bienvenue " + username);

            // Attendre 1 seconde puis ouvrir le Dashboard
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    // Ouvrir le Dashboard
                    javafx.application.Platform.runLater(() -> new DashboardView(stage, username));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } else {
            showErrorMessage("Nom d'utilisateur ou mot de passe incorrect !");
        }
    }

    /**
     * Authentifie l'utilisateur (VERSION TEST)
     * TODO: Ton binôme remplacera cette méthode par une vraie vérification en BDD
     *
     * @param username Nom d'utilisateur
     * @param password Mot de passe
     * @return true si authentification réussie, false sinon
     */
    private boolean authenticateUser(String username, String password) {
        // Identifiants de test (temporaire)
        // TON BINÔME remplacera cette logique par une requête SQL
        return username.equals("admin") && password.equals("admin");
    }

    /**
     * Affiche un message d'erreur en rouge
     * @param message Le message à afficher
     */
    private void showErrorMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setTextFill(Color.RED);
    }

    /**
     * Affiche un message de succès en vert
     * @param message Le message à afficher
     */
    private void showSuccessMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setTextFill(Color.GREEN);
    }
}