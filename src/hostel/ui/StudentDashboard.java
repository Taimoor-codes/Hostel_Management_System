package hostel.ui;

import hostel.controllers.BillingController;
import hostel.controllers.ComplaintController;
import hostel.controllers.LeaveController;
import hostel.util.Session;
import hostel.domain.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import hostel.domain.Complaint;
import java.util.List;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

/**
 * A modern JavaFX dashboard screen for the Student Portal.
 * This view is displayed after a student successfully logs in.
 */
public class StudentDashboard {

    private final Stage stage;
    private final User user;
    private final Scene scene;

    public StudentDashboard() {
        // Minimal placeholder scene to avoid NPE if no-arg ctor is used by reflection/tools.
        this.stage = null;
        this.user = null;
        this.scene = new Scene(new VBox(), 1100, 680);
    }
    
    public StudentDashboard(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
        this.scene = createScene();
    }

    public Scene getScene() {
        return this.scene;
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        BorderPane mainContent = new BorderPane();
        mainContent.setStyle("-fx-background-color: #f8fafc;");
        mainContent.setTop(createTopBar());
        mainContent.setCenter(createCenterContent());

        Label ucBadge = new Label("UC-11 \u00b7 Role-Based Dashboard");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge);
        badgePane.setPadding(new Insets(0,15,8,0));
        badgePane.setAlignment(Pos.BOTTOM_RIGHT);

        mainContent.setBottom(badgePane);
        root.setCenter(mainContent);

        return new Scene(root, 1100, 680);
    }

    private VBox createSidebar() {
        Label logoLabel = new Label("HMS");
        logoLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
        Label subtitleLabel = new Label("Student Portal");
        subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #c084fc;");
        VBox logoBox = new VBox(-5, logoLabel, subtitleLabel);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(20, 0, 20, 20));

        VBox navButtons = new VBox(5);
        navButtons.getChildren().addAll(
            createNavButton("\uD83C\uDFE0 Dashboard"),
            createNavButton("\uD83D\uDCCB Submit Complaint (UC-01)"),
            createNavButton("\uD83D\uDEAA Request Leave (UC-02)"),
            createNavButton("\uD83D\uDD04 Room Change (UC-06)"),
            createNavButton("\uD83D\uDCB0 Financial Statement (UC-13)")
        );

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutButton = createNavButton("\uD83D\uDEAA Logout");

        VBox sidebar = new VBox(20, logoBox, navButtons, spacer, logoutButton);
        sidebar.setMinWidth(180);
        sidebar.setMaxWidth(320);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);");
        sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hoverStyle = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        button.setStyle(defaultStyle);
        button.setOnMouseEntered(e -> button.setStyle(text.contains("Logout") ?
            "-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(defaultStyle));

        button.setOnAction(e -> {
            if (text.contains("Dashboard")) {
                NavigationManager.navigateTo("student-dashboard");
            } else if (text.contains("Submit Complaint")) {
                NavigationManager.navigateTo("submit-complaint");
            } else if (text.contains("Request Leave")) {
                NavigationManager.navigateTo("request-leave");
            } else if (text.contains("Room Change")) {
                NavigationManager.navigateTo("room-change");
            } else if (text.contains("Financial Statement")) {
                NavigationManager.navigateTo("financial-statement");
            } else if (text.contains("Logout")) {
                NavigationManager.navigateTo("login");
            }
        });
        return button;
    }

    private HBox createTopBar() {
        Label title = new Label("Dashboard");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label welcomeLabel = new Label("Welcome, " + user.getUsername());
        welcomeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");

        HBox topBar = new HBox(20, title, spacer, welcomeLabel);
        topBar.setPadding(new Insets(20));
        topBar.setPrefHeight(60);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return topBar;
    }

    private VBox createCenterContent() {
        long activeComplaints = ComplaintController.getActiveComplaintCount(Session.getStudentID());
        long pendingLeaves = LeaveController.getPendingLeaveCount(Session.getStudentID());
        // TODO: Replace with BillingDAO-backed query once persistence is integrated.
        double outstandingAmount = BillingController.getOutstandingAmount(Session.getStudentID());
        
        HBox cardsBox = new HBox(20);
        cardsBox.getChildren().addAll(
            createSummaryCard("\uD83D\uDCCB Complaints", activeComplaints + " Active", "#fff1f2", "#ef4444"),
            createSummaryCard("\uD83D\uDEAA Leave Requests", pendingLeaves + " Pending", "#fffbeb", "#f59e0b"),
            createSummaryCard("\uD83D\uDCB0 Outstanding Bill", "Rs. " + (int) outstandingAmount, "#eef2ff", "#6366f1"),
            createSummaryCard("\uD83C\uDFE0 Room", "Block A - 204", "#f0fdf4", "#10b981")
        );

        Label activityTitle = new Label("Recent Activity");
        activityTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #0f0c29;");
        
        VBox activityBox = new VBox(10);
        activityBox.getChildren().add(activityTitle);

        List<Complaint> recentComplaints = ComplaintController.getComplaintsByStudent(Session.getStudentID());
        if (recentComplaints.isEmpty()) {
            Label activityPlaceholder = new Label("No recent activity to show.");
            activityPlaceholder.setStyle("-fx-text-fill: #94a3b8;");
            activityBox.getChildren().add(activityPlaceholder);
        } else {
            // Show last 3
            recentComplaints.stream().limit(3).forEach(c -> activityBox.getChildren().add(createActivityRow(c)));
        }

        VBox centerContent = new VBox(30, cardsBox, activityBox);
        centerContent.setPadding(new Insets(30));
        return centerContent;
    }

    private HBox createActivityRow(Complaint complaint) {
        Circle statusDot = new Circle(5);
        switch (complaint.getStatus()) {
            case "Submitted": statusDot.setFill(Color.web("#f59e0b")); break;
            case "Resolved": statusDot.setFill(Color.web("#10b981")); break;
            default: statusDot.setFill(Color.web("#94a3b8")); break;
        }

        Label infoLabel = new Label(String.format("Complaint %s (%s) was %s.",
                complaint.getComplaintId(), complaint.getType(), complaint.getStatus()));
        infoLabel.setStyle("-fx-text-fill: #0f0c29;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label dateLabel = new Label(complaint.getTimestamp());
        dateLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");

        HBox activityRow = new HBox(10, statusDot, infoLabel, spacer, dateLabel);
        activityRow.setAlignment(Pos.CENTER_LEFT);
        return activityRow;
    }

    private VBox createSummaryCard(String title, String value, String bgColor, String borderColor) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");

        VBox cardContent = new VBox(5, titleLabel, valueLabel);
        cardContent.setPadding(new Insets(20));
        cardContent.setMinWidth(200);
        cardContent.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: " + borderColor + " transparent transparent transparent;" +
            "-fx-border-width: 4px;" +
            "-fx-border-radius: 10px;" +
            "-fx-effect: dropshadow(gaussian, rgba(99,102,241,0.10), 8, 0, 0, 2);"
        );
        HBox.setHgrow(cardContent, Priority.ALWAYS);
        return cardContent;
    }
}