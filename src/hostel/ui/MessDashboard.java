package hostel.ui;

import hostel.controllers.AttendanceController;
import hostel.controllers.ReportController;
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

public class MessDashboard {

    private final Stage stage;
    private final User user;
    private final Scene scene;

    public MessDashboard() {
        // Minimal placeholder scene to avoid NPE if no-arg ctor is used by tools/reflection.
        this.stage = null;
        this.user = null;
        this.scene = new Scene(new VBox(), 1100, 680);
    }
    
    public MessDashboard(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
        this.scene = createScene();
    }

    public Scene getScene() {
        return scene;
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();
        root.setLeft(createSidebar());

        BorderPane content = new BorderPane();
        content.setStyle("-fx-background-color: #f8fafc;");
        content.setTop(createTopBar());
        content.setCenter(createMainContent());
        Label ucBadge = new Label("UC-11 \u00b7 Role-Based Dashboard");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge);
        badgePane.setPadding(new Insets(0,15,8,0));
        badgePane.setAlignment(Pos.BOTTOM_RIGHT);

        content.setBottom(badgePane);
        root.setCenter(content);

        return new Scene(root, 1100, 680);
    }

    private VBox createSidebar() {
        Label logo = new Label("HMS");
        logo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
        Label subtitle = new Label("Mess Portal");
        subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #34d399;");
        VBox logoBox = new VBox(-5, logo, subtitle);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(20, 0, 20, 20));

        VBox nav = new VBox(5,
                createNavButton("Dashboard"),
                createNavButton("Mark Attendance (UC-03)"),
                createNavButton("Food Report (UC-10)")
        );

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = createNavButton("Logout");

        VBox sidebar = new VBox(20, logoBox, nav, spacer, logout);
        sidebar.setMinWidth(180);
        sidebar.setMaxWidth(320);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);");
        sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        String base = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hover = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(text.equals("Logout") ?
            "-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hover));
        b.setOnMouseExited(e -> b.setStyle(base));
        b.setOnAction(e -> {
            if ("Dashboard".equals(text)) NavigationManager.navigateTo("mess-dashboard");
            else if (text.contains("Mark Attendance")) NavigationManager.navigateTo("mark-attendance");
            else if (text.contains("Food Report")) NavigationManager.navigateTo("food-report");
            else if ("Logout".equals(text)) NavigationManager.navigateTo("login");
        });
        return b;
    }

    private HBox createTopBar() {
        Label title = new Label("Mess Dashboard");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox top = new HBox(title);
        top.setPadding(new Insets(20));
        top.setPrefHeight(60);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return top;
    }

    private VBox createMainContent() {
        Label heading = new Label("Mess Supervisor Overview");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");

        int todaysAttendance = AttendanceController.getTodayAttendanceCount();
        int monthReports = ReportController.getGeneratedReportsCount();
        int activeStudents = Math.max(AttendanceController.getActiveStudentsCount(), 5);

        HBox cards = new HBox(20,
                card("Today's Attendance", String.valueOf(todaysAttendance), "#f0fdf4", "#10b981"),
                card("This Month Reports", String.valueOf(monthReports), "#eef2ff", "#6366f1"),
                card("Active Students", String.valueOf(activeStudents), "#fffbeb", "#f59e0b")
        );

        VBox root = new VBox(20, heading, cards);
        root.setPadding(new Insets(30));
        return root;
    }

    private VBox card(String title, String value, String bg, String border) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        VBox box = new VBox(6, t, v);
        box.setPadding(new Insets(18));
        box.setMinWidth(220);
        box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10px; -fx-border-color: " + border + " transparent transparent transparent; -fx-border-width: 4px; -fx-border-radius: 10px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.10), 8, 0, 0, 2);");
        return box;
    }
}