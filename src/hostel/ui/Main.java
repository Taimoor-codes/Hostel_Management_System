package hostel.ui;

import hostel.controllers.AuthController;
import hostel.domain.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * JavaFX login screen for the Student Hostel Management System.
 * Uses a hardcoded AuthController for demo purposes.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Title area
        Label title = new Label("Smart Hostel Management System");
        title.setStyle("-fx-text-fill: white;");
        title.setFont(Font.font(20));

        HBox titleBar = new HBox(title);
        titleBar.setPadding(new Insets(20, 0, 0, 20));

        // Login card
        Label logo = new Label("HMS");
        logo.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #0b3d91;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Student", "Hostel Manager", "Mess Supervisor", "Maintenance Staff", "Accounts");
        roleBox.setPromptText("Select role");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e53935;");

        Button loginBtn = new Button("Login");
        loginBtn.setDefaultButton(true);
        loginBtn.setStyle("-fx-background-color: #0b3d91; -fx-text-fill: white; -fx-font-weight: bold;");

        VBox card = new VBox(10, logo, usernameField, passwordField, roleBox, loginBtn, errorLabel);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(320);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 2);");

        StackPane centerPane = new StackPane(card);
        centerPane.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setTop(titleBar);
        root.setCenter(centerPane);
        root.setStyle("-fx-background-color: linear-gradient(#0b254a, #082045);");

        // Login action
        loginBtn.setOnAction(ev -> {
            errorLabel.setText("");
            String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText();
            String role = roleBox.getValue();

            if (username.isEmpty() || password.isEmpty() || role == null || role.isEmpty()) {
                errorLabel.setText("Please fill all fields");
                return;
            }

            User user = AuthController.authenticate(username, password, role);
            if (user != null) {
                System.out.println("Login successful: " + user.getRole());
                errorLabel.setStyle("-fx-text-fill: #2e7d32;");
                errorLabel.setText("Login successful: " + user.getRole());
                // Placeholder for dashboard navigation
            } else {
                errorLabel.setStyle("-fx-text-fill: #e53935;");
                errorLabel.setText("Invalid credentials");
            }
        });

        Scene scene = new Scene(root, 640, 420);
        stage.setScene(scene);
        stage.setTitle("Smart Hostel Management System");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}