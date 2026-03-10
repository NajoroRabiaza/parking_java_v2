package org.example.views;

import org.example.dao.UserDAO;
import org.example.models.User;
import org.example.utils.SessionManager;
import javafx.application.Platform;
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
 * Écran de connexion
 * Relié à UserDAO pour l'authentification réelle
 * Après login réussi → ouvre DashboardView avec le vrai username
 */
public class LoginView {

    private Stage stage;
    private TextField usernameField;
    private PasswordField passwordField;
    private Label messageLabel;

    public LoginView(Stage stage) {
        this.stage = stage;
        initializeUI();
    }

    private void initializeUI() {
        Label titleLabel = new Label("Gestion de Parking");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.DARKBLUE);

        Label subtitleLabel = new Label("Connexion");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.GRAY);

        Label usernameLabel = new Label("Nom d'utilisateur :");
        usernameField = new TextField();
        usernameField.setPromptText("Entrez votre nom d'utilisateur");
        usernameField.setMaxWidth(300);

        Label passwordLabel = new Label("Mot de passe :");
        passwordField = new PasswordField();
        passwordField.setPromptText("Entrez votre mot de passe");
        passwordField.setMaxWidth(300);

        messageLabel = new Label();
        messageLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));

        Button loginButton = new Button("Se connecter");
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px;");
        loginButton.setPrefWidth(150);
        loginButton.setOnAction(e -> handleLogin());

        // on peut aussi appuyer sur Entrée dans le champ mot de passe
        passwordField.setOnAction(e -> handleLogin());

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));
        layout.getChildren().addAll(
                titleLabel, subtitleLabel,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                messageLabel, loginButton
        );

        Scene scene = new Scene(layout, 500, 450);
        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Connexion");
        stage.show();
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // validations de saisie
        if (username.isEmpty() || password.isEmpty()) {
            showErrorMessage("Veuillez remplir tous les champs !");
            return;
        }
        if (username.length() < 3) {
            showErrorMessage("Le nom d'utilisateur doit contenir au moins 3 caractères !");
            return;
        }
        if (password.length() < 4) {
            showErrorMessage("Le mot de passe doit contenir au moins 4 caractères !");
            return;
        }

        // authenticate() retourne un User si ok, null si mauvais mdp
        UserDAO userDAO = new UserDAO();
        User connectedUser = userDAO.authenticate(username, password);

        if (connectedUser != null) {
            // on sauvegarde l'utilisateur dans le SessionManager
            SessionManager.getInstance().connecter(connectedUser);

            showSuccessMessage("Connexion réussie ! Bienvenue " + SessionManager.getInstance().getNomConnecte());
            System.out.println("Rôle : " + connectedUser.getRole());

            // on attend 1 seconde puis on ouvre le dashboard
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    // on passe le vrai username au Dashboard
                    Platform.runLater(() -> new DashboardView(stage, username));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } else {
            showErrorMessage("Nom d'utilisateur ou mot de passe incorrect !");
        }
    }

    private void showErrorMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setTextFill(Color.RED);
    }

    private void showSuccessMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setTextFill(Color.GREEN);
    }
}