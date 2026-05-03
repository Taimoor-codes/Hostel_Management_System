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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * Redesigned JavaFX login screen for the Smart Hostel Management System.
 * Features a split-panel layout with modern styling, while keeping original auth logic.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // --- LEFT PANEL (fixed width, no grow) ---
        Label iconLabel = new Label("\uD83C\uDFE0");
        iconLabel.setStyle("-fx-font-size: 72px; -fx-text-fill: white;");

        Label titleLabel = new Label("Smart Hostel");
        titleLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitleLabel = new Label("Management System");
        subtitleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #c084fc;");

        Label descriptionLabel = new Label("FAST NUCES \u2014 Islamabad");
        descriptionLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: white; -fx-opacity: 0.6;");

        VBox titleBox = new VBox(8, iconLabel, titleLabel, subtitleLabel, descriptionLabel);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        // Feature highlights
        VBox features = new VBox(12,
            featureItem("\u2705", "Room Allocation & Management"),
            featureItem("\uD83D\uDCCB", "Complaint Tracking System"),
            featureItem("\uD83C\uDF7D", "Mess Billing & Attendance"),
            featureItem("\uD83D\uDD12", "Role-Based Access Control")
        );
        features.setPadding(new Insets(20, 0, 0, 0));

        // Decorative dots
        Circle dot1 = new Circle(4, Color.web("white", 0.3));
        Circle dot2 = new Circle(4, Color.web("#c084fc"));
        Circle dot3 = new Circle(4, Color.web("white", 0.3));
        HBox dots = new HBox(8, dot1, dot2, dot3);
        dots.setAlignment(Pos.CENTER);

        VBox leftContent = new VBox(30, titleBox, features, dots);
        leftContent.setAlignment(Pos.CENTER);
        leftContent.setPadding(new Insets(40, 36, 40, 36));

        VBox leftPanel = new VBox(leftContent);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);");
        // FIXED: Priority.NEVER prevents left panel from resizing when ComboBox opens
        HBox.setHgrow(leftPanel, Priority.NEVER);
        leftPanel.setPrefWidth(430);
        leftPanel.setMinWidth(430);
        leftPanel.setMaxWidth(430);

        // --- RIGHT PANEL (grows to fill remaining space) ---
        Label hmsLabel = new Label("HMS");
        hmsLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #1e1b4b;");
        Circle accentDot = new Circle(5, Color.web("#8b5cf6"));
        HBox hmsBox = new HBox(8, hmsLabel, accentDot);
        hmsBox.setAlignment(Pos.CENTER_LEFT);

        Label welcomeLabel = new Label("Welcome back! Please sign in to continue.");
        welcomeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");

        VBox headerBox = new VBox(-2, hmsBox, welcomeLabel);

        // Form fields
        String labelStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1e1b4b;";
        String fieldStyle = "-fx-background-color: #f5f3ff; -fx-border-color: #e2e8f0; -fx-border-width: 1px; " +
                            "-fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 12px; -fx-font-size: 14px; -fx-text-fill: #1e1b4b;";
        String fieldFocusStyle = "-fx-border-color: #8b5cf6; -fx-border-width: 1.5px;";

        Label userLabel = new Label("Username");
        userLabel.setStyle(labelStyle);
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(fieldStyle);
        usernameField.setMaxWidth(Double.MAX_VALUE);
        usernameField.focusedProperty().addListener((obs, oldVal, newVal) ->
            usernameField.setStyle(fieldStyle + (newVal ? fieldFocusStyle : ""))
        );

        Label passLabel = new Label("Password");
        passLabel.setStyle(labelStyle);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(fieldStyle);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.focusedProperty().addListener((obs, oldVal, newVal) ->
            passwordField.setStyle(fieldStyle + (newVal ? fieldFocusStyle : ""))
        );

        Label roleLabel = new Label("Role");
        roleLabel.setStyle(labelStyle);
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Student", "Hostel Manager", "Mess Supervisor", "Maintenance Staff", "Accounts");
        roleBox.setPromptText("Select your role");
        roleBox.setStyle(fieldStyle);
        roleBox.setMaxWidth(Double.MAX_VALUE);
        // FIXED: prevent ComboBox from requesting layout changes
        roleBox.setPrefWidth(Region.USE_COMPUTED_SIZE);
        roleBox.focusedProperty().addListener((obs, oldVal, newVal) ->
            roleBox.setStyle(fieldStyle + (newVal ? fieldFocusStyle : ""))
        );

        Button loginBtn = new Button("Sign In  \u2192");
        loginBtn.setDefaultButton(true);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(44);
        String loginBtnStyle = "-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        String loginBtnHover = "-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        loginBtn.setStyle(loginBtnStyle);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(loginBtnHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(loginBtnStyle));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px;");
        errorLabel.setAlignment(Pos.CENTER);

        VBox formBox = new VBox(16,
            headerBox,
            new VBox(5, userLabel, usernameField),
            new VBox(5, passLabel, passwordField),
            new VBox(5, roleLabel, roleBox),
            loginBtn,
            errorLabel
        );
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setMaxWidth(380);

        Label footerLabel = new Label("Hostel Management System v1.0");
        footerLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // UC Badge
        Label ucBadge = new Label("UC-11 \u00b7 User Authentication & Role-Based Access");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");

        VBox rightContent = new VBox(20, formBox, spacer, ucBadge, footerLabel);
        rightContent.setAlignment(Pos.CENTER);
        rightContent.setPadding(new Insets(50, 60, 40, 60));
        rightContent.setMaxWidth(Double.MAX_VALUE);

        VBox rightPanel = new VBox(rightContent);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setStyle("-fx-background-color: #ffffff;");
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        // --- ROOT LAYOUT ---
        HBox root = new HBox(leftPanel, rightPanel);

        // --- LOGIN ACTION ---
        loginBtn.setOnAction(ev -> {
            errorLabel.setText("");
            String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText();
            String role = roleBox.getValue();

            if (username.isEmpty() || password.isEmpty() || role == null || role.isEmpty()) {
                errorLabel.setText("Please fill all fields.");
                return;
            }

            User user = AuthController.authenticate(username, password, role);
            if (user != null) {
                System.out.println("Login successful: " + user.getRole());
                
                // Get current stage from a component in the scene
                Stage currentStage = (Stage) loginBtn.getScene().getWindow();
                
                NavigationManager.initialize(currentStage, user.getUserId(), user.getRole());

                if ("Student".equalsIgnoreCase(user.getRole())) {
                    NavigationManager.navigateTo("student-dashboard");
                } else if ("Hostel Manager".equalsIgnoreCase(user.getRole())) {
                    NavigationManager.navigateTo("manager-dashboard");
                } else if ("Mess Supervisor".equalsIgnoreCase(user.getRole())) {
                    NavigationManager.navigateTo("mess-dashboard");
                } else if ("Maintenance Staff".equalsIgnoreCase(user.getRole())) {
                    NavigationManager.navigateTo("staff-dashboard");
                } else if ("Accounts".equalsIgnoreCase(user.getRole())) {
                    NavigationManager.navigateTo("accounts-dashboard");
                } else {
                    // Placeholder for other roles
                    errorLabel.setStyle("-fx-text-fill: #10b981;");
                    errorLabel.setText("Login successful for " + user.getRole() + " (No dashboard available).");
                }
            } else {
                errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px;"); // Red for error
                errorLabel.setText("Invalid credentials. Please try again.");
            }
        });

        Scene scene = new Scene(root, 960, 620);
        stage.setScene(scene);
        stage.setTitle("Smart Hostel Management System");
        stage.setResizable(true);
        stage.show();
    }

    private HBox featureItem(String icon, String text) {
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 14px;");
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #c4b5fd;");
        HBox hbox = new HBox(10, iconLabel, textLabel);
        hbox.setAlignment(Pos.CENTER_LEFT);
        return hbox;
    }

    public static void main(String[] args) {
        launch(args);
    }
}