package hostel.ui;

import hostel.controllers.LeaveController;
import hostel.util.Session;
import hostel.domain.LeaveRequest;
import hostel.domain.User;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class RequestLeaveView {
    private final Stage stage; private final User user; private final Scene scene;
    private TableView<LeaveRequest> leaveTable;
    private final ObservableList<LeaveRequest> leaveData = FXCollections.observableArrayList();

    public RequestLeaveView(Stage stage, User user) {
        this.stage = stage; this.user = user; this.scene = createScene(); loadLeaveData();
    }
    public Scene getScene() { return this.scene; }
    private void loadLeaveData() { leaveData.setAll(LeaveController.getLeavesByStudent(Session.getStudentID())); }

    private Scene createScene() {
        BorderPane root = new BorderPane(); root.setLeft(createSidebar());
        BorderPane mainContent = new BorderPane();
        mainContent.setStyle("-fx-background-color: #f8fafc;");
        mainContent.setTop(createTopBar());

        ScrollPane scrollPane = new ScrollPane(createCenterContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fafc; -fx-background-color: #f8fafc;");
        mainContent.setCenter(scrollPane);

        Label ucBadge = new Label("UC-02 \u00b7 Request Hostel Leave");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge);
        badgePane.setPadding(new Insets(0,15,8,0)); badgePane.setAlignment(Pos.BOTTOM_RIGHT);
        mainContent.setBottom(badgePane); root.setCenter(mainContent);
        return new Scene(root, 1100, 680);
    }

    private VBox createSidebar() {
        Label logoLabel = new Label("HMS"); logoLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
        Label subtitleLabel = new Label("Student Portal"); subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #c084fc;");
        VBox logoBox = new VBox(-5, logoLabel, subtitleLabel); logoBox.setAlignment(Pos.CENTER_LEFT); logoBox.setPadding(new Insets(20, 0, 20, 20));
        VBox navButtons = new VBox(5);
        navButtons.getChildren().addAll(
            createNavButton("\uD83C\uDFE0 Dashboard"),
            createNavButton("\uD83D\uDCCB Submit Complaint (UC-01)"),
            createNavButton("\uD83D\uDEAA Request Leave (UC-02)"),
            createNavButton("\uD83D\uDD04 Room Change (UC-06)"),
            createNavButton("\uD83D\uDCB0 Financial Statement (UC-13)"));
        VBox spacer = new VBox(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logoutButton = createNavButton("\uD83D\uDEAA Logout");
        VBox sidebar = new VBox(20, logoBox, navButtons, spacer, logoutButton);
        sidebar.setMinWidth(180); sidebar.setMaxWidth(320);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);"); sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text); button.setMaxWidth(Double.MAX_VALUE); button.setAlignment(Pos.CENTER_LEFT);
        String def = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hov = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        button.setStyle(def);
        button.setOnMouseEntered(e -> button.setStyle(text.contains("Logout") ? "-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hov));
        button.setOnMouseExited(e -> button.setStyle(def));
        button.setOnAction(e -> {
            if (text.contains("Dashboard")) NavigationManager.navigateTo("student-dashboard");
            else if (text.contains("Submit Complaint")) NavigationManager.navigateTo("submit-complaint");
            else if (text.contains("Request Leave")) NavigationManager.navigateTo("request-leave");
            else if (text.contains("Room Change")) NavigationManager.navigateTo("room-change");
            else if (text.contains("Financial Statement")) NavigationManager.navigateTo("financial-statement");
            else if (text.contains("Logout")) NavigationManager.navigateTo("login");
        });
        return button;
    }

    private HBox createTopBar() {
        Button backButton = new Button("\u2190 Dashboard");
        backButton.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        backButton.setOnAction(e -> NavigationManager.navigateTo("student-dashboard"));
        Label title = new Label("Request Hostel Leave");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox topBar = new HBox(15, backButton, title);
        topBar.setPadding(new Insets(20)); topBar.setPrefHeight(60); topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return topBar;
    }

    private VBox createCenterContent() {
        Label title = new Label("Request Hostel Leave");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        Label subtitle = new Label("Submit a leave request for manager approval.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        VBox titleBox = new VBox(5, title, subtitle); titleBox.setAlignment(Pos.CENTER);
        VBox formCard = createFormCard();
        Label tableTitle = new Label("My Leave Requests");
        tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        leaveTable = createLeaveTable();
        leaveTable.setMinHeight(180);
        leaveTable.setPrefHeight(220);
        VBox centerLayout = new VBox(20, titleBox, formCard, tableTitle, leaveTable);
        centerLayout.setPadding(new Insets(30)); centerLayout.setAlignment(Pos.TOP_CENTER);
        return centerLayout;
    }

    private VBox createFormCard() {
        String labelStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;";
        String fieldStyle = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10px; -fx-text-fill: #0f0c29;";
        Label startLabel = new Label("Start Date"); startLabel.setStyle(labelStyle);
        DatePicker startDatePicker = new DatePicker(); startDatePicker.setMaxWidth(Double.MAX_VALUE); startDatePicker.setStyle(fieldStyle);
        Label endLabel = new Label("End Date"); endLabel.setStyle(labelStyle);
        DatePicker endDatePicker = new DatePicker(); endDatePicker.setMaxWidth(Double.MAX_VALUE); endDatePicker.setStyle(fieldStyle);
        Label reasonLabel = new Label("Reason"); reasonLabel.setStyle(labelStyle);
        ComboBox<String> reasonBox = new ComboBox<>();
        reasonBox.getItems().addAll("Medical", "Family Emergency", "Personal", "Travel", "Other");
        reasonBox.setPromptText("Select reason"); reasonBox.setMaxWidth(Double.MAX_VALUE); reasonBox.setStyle(fieldStyle);
        Label detailsLabel = new Label("Additional Details (Optional)"); detailsLabel.setStyle(labelStyle);
        TextArea detailsArea = new TextArea(); detailsArea.setPromptText("Any additional information...");
        detailsArea.setWrapText(true); detailsArea.setPrefRowCount(2); detailsArea.setMaxHeight(60); detailsArea.setStyle(fieldStyle);
        Label policyLabel = new Label("\u2139 Maximum 10 leave days allowed per semester. Approved leaves reduce your mess bill.");
        policyLabel.setStyle("-fx-text-fill: #6366f1; -fx-font-size: 12px;");
        VBox policyBox = new VBox(policyLabel);
        policyBox.setStyle("-fx-background-color: #eef2ff; -fx-border-color: #6366f1; -fx-border-width: 1px; -fx-border-radius: 4px; -fx-background-radius: 4px; -fx-padding: 10px;");
        Label resultLabel = new Label(); resultLabel.setWrapText(true); resultLabel.setAlignment(Pos.CENTER);
        Button submitBtn = new Button("Submit Request");
        submitBtn.setMaxWidth(Double.MAX_VALUE); submitBtn.setPrefHeight(42);
        String bs = "-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        String bh = "-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        submitBtn.setStyle(bs); submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(bh)); submitBtn.setOnMouseExited(e -> submitBtn.setStyle(bs));
        submitBtn.setOnAction(e -> {
            LocalDate start = startDatePicker.getValue(); LocalDate end = endDatePicker.getValue();
            String reason = reasonBox.getValue(); String details = detailsArea.getText();
            if (start == null || end == null || reason == null) {
                resultLabel.setText("Start Date, End Date, and Reason are mandatory."); resultLabel.setStyle("-fx-text-fill: #ef4444;");
            } else if (end.isBefore(start)) {
                resultLabel.setText("End Date cannot be before Start Date."); resultLabel.setStyle("-fx-text-fill: #ef4444;");
            } else {
                long daysBetween = ChronoUnit.DAYS.between(start, end) + 1;
                LeaveController.submitLeaveRequest(Session.getStudentID(), start.toString(), end.toString(), reason, details, (int)daysBetween);
                resultLabel.setText("Leave request submitted for " + daysBetween + " days. Pending approval.");
                resultLabel.setStyle("-fx-text-fill: #34d399;");
                loadLeaveData(); startDatePicker.setValue(null); endDatePicker.setValue(null); reasonBox.setValue(null); detailsArea.clear();
            }
        });
        VBox formFields = new VBox(12, new VBox(4, startLabel, startDatePicker), new VBox(4, endLabel, endDatePicker),
            new VBox(4, reasonLabel, reasonBox), new VBox(4, detailsLabel, detailsArea), policyBox, submitBtn, resultLabel);
        formFields.setAlignment(Pos.CENTER_LEFT);
        VBox formCard = new VBox(formFields); formCard.setPadding(new Insets(20));
        formCard.setMaxWidth(Double.MAX_VALUE); VBox.setVgrow(formCard, Priority.NEVER);
        formCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12px; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.08), 12, 0, 0, 3);");
        return formCard;
    }

    private TableView<LeaveRequest> createLeaveTable() {
        TableView<LeaveRequest> table = new TableView<>(leaveData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        table.setRowFactory(tv -> new TableRow<LeaveRequest>() {
            @Override protected void updateItem(LeaveRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) setStyle(""); else setStyle(getIndex() % 2 == 1 ? "-fx-background-color: #f8fafc;" : "-fx-background-color: #ffffff;");
            }
        });
        TableColumn<LeaveRequest, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(new PropertyValueFactory<>("leaveId"));
        TableColumn<LeaveRequest, String> startCol = new TableColumn<>("Start Date"); startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        TableColumn<LeaveRequest, String> endCol = new TableColumn<>("End Date"); endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        TableColumn<LeaveRequest, Integer> durationCol = new TableColumn<>("Duration"); durationCol.setCellValueFactory(new PropertyValueFactory<>("duration"));
        TableColumn<LeaveRequest, String> reasonCol = new TableColumn<>("Reason"); reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        TableColumn<LeaveRequest, String> statusCol = new TableColumn<>("Status"); statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(column -> new TableCell<LeaveRequest, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) { setText(null); setStyle(""); } else {
                    setText(item);
                    switch (item) { case "Pending": setTextFill(Color.web("#f59e0b")); break; case "Approved": setTextFill(Color.web("#10b981")); break;
                        case "Rejected": setTextFill(Color.web("#ef4444")); break; default: setTextFill(Color.web("#0f0c29")); break; }
                }
            }
        });
        table.getColumns().addAll(idCol, startCol, endCol, durationCol, reasonCol, statusCol);
        return table;
    }
}