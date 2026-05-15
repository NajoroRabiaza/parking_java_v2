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

        Label titleLabel = new Label("🅿 PARKING MASTER");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Connexion au système");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.web("#ecf0f1"));

        usernameField = new TextField();
        usernameField.setPromptText("Nom d'utilisateur");
        usernameField.setPrefWidth(250);
        usernameField.setStyle(
                "-fx-background-radius: 20;" +
                        "-fx-padding: 10;" +
                        "-fx-font-size: 13px;"
        );

        passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(250);
        passwordField.setStyle(
                "-fx-background-radius: 20;" +
                        "-fx-padding: 10;" +
                        "-fx-font-size: 13px;"
        );

        messageLabel = new Label();
        messageLabel.setFont(Font.font(12));

        Button loginButton = new Button("Se connecter");
        loginButton.setPrefWidth(200);
        loginButton.setStyle(
                "-fx-background-color: #27ae60;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );

        loginButton.setOnMouseEntered(e ->
                loginButton.setStyle(
                        "-fx-background-color: #2ecc71;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 25;" +
                                "-fx-padding: 10 20;" +
                                "-fx-cursor: hand;"
                )
        );

        loginButton.setOnMouseExited(e ->
                loginButton.setStyle(
                        "-fx-background-color: #27ae60;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 25;" +
                                "-fx-padding: 10 20;" +
                                "-fx-cursor: hand;"
                )
        );

        loginButton.setOnAction(e -> handleLogin());
        passwordField.setOnAction(e -> handleLogin());

        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(350);
        card.setStyle(
                "-fx-background-color: rgba(255,255,255,0.95);" +
                        "-fx-background-radius: 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);"
        );

        Label formTitle = new Label("Connexion");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        card.getChildren().addAll(
                formTitle,
                usernameField,
                passwordField,
                messageLabel,
                loginButton
        );

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);"
        );

        root.getChildren().addAll(titleLabel, subtitleLabel, card);

        Scene scene = new Scene(root, 600, 500);

        stage.setScene(scene);
        stage.setTitle("Gestion de Parking - Connexion");
        stage.show();
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showErrorMessage("Veuillez remplir tous les champs !");
            return;
        }
        if (username.length() < 3) {
            showErrorMessage("Le nom d'utilisateur doit contenir au moins 3 caracteres !");
            return;
        }
        if (password.length() < 4) {
            showErrorMessage("Le mot de passe doit contenir au moins 4 caracteres !");
            return;
        }

        // desactiver le bouton pendant l'authentification
        // pour eviter les doubles clics
        usernameField.setDisable(true);
        passwordField.setDisable(true);

        UserDAO userDAO = new UserDAO();
        User connectedUser = userDAO.authenticate(username, password);

        if (connectedUser != null) {
            SessionManager.getInstance().connecter(connectedUser);
            showSuccessMessage("Connexion reussie ! Bienvenue "
                    + SessionManager.getInstance().getNomConnecte());

            // PauseTransition est la methode correcte en JavaFX
            // pour attendre sans bloquer le thread UI
            // Le raw Thread().start() avec Platform.runLater est un anti-pattern
            javafx.animation.PauseTransition pause =
                    new javafx.animation.PauseTransition(
                            javafx.util.Duration.seconds(1));
            pause.setOnFinished(e ->
                    new DashboardView(stage, username));
            pause.play();

        } else {
            showErrorMessage("Nom d'utilisateur ou mot de passe incorrect !");
            // reactiver les champs si echec
            usernameField.setDisable(false);
            passwordField.setDisable(false);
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