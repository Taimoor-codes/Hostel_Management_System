package hostel.ui;

import hostel.controllers.ComplaintController;
import hostel.util.Session;
import hostel.domain.Complaint;
import hostel.domain.User;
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

public class SubmitComplaintView {

    private final Stage stage;
    private final User user;
    private final Scene scene;
    private TableView<Complaint> complaintTable;
    private final ObservableList<Complaint> complaintData = FXCollections.observableArrayList();

    public SubmitComplaintView(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
        this.scene = createScene();
        loadComplaintData();
    }

    public Scene getScene() { return this.scene; }

    private void loadComplaintData() {
        complaintData.setAll(ComplaintController.getComplaintsByStudent(Session.getStudentID()));
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();
        root.setLeft(createSidebar());
        BorderPane mainContent = new BorderPane();
        mainContent.setStyle("-fx-background-color: #f8fafc;");
        mainContent.setTop(createTopBar());
        ScrollPane scrollPane = new ScrollPane(createCenterContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fafc; -fx-background-color: #f8fafc;");
        mainContent.setCenter(scrollPane);
        Label ucBadge = new Label("UC-01 \u00b7 Submit Complaint");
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
            createNavButton("\uD83D\uDCB0 Financial Statement (UC-13)"));
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logoutButton = createNavButton("\uD83D\uDEAA Logout");
        VBox sidebar = new VBox(20, logoBox, navButtons, spacer, logoutButton);
        sidebar.setMinWidth(180); sidebar.setMaxWidth(320);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);");
        sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        String def = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hov = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        button.setStyle(def);
        button.setOnMouseEntered(e -> button.setStyle(text.contains("Logout") ?
            "-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hov));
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
        Button backButton = new Button("\u2190 Back to Dashboard");
        backButton.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        backButton.setOnAction(e -> NavigationManager.navigateTo("student-dashboard"));
        Label title = new Label("Submit a Complaint");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox topBar = new HBox(15, backButton, title);
        topBar.setPadding(new Insets(20)); topBar.setPrefHeight(60);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return topBar;
    }

    private VBox createCenterContent() {
        VBox formCard = createFormCard();
        Label tableTitle = new Label("My Complaints");
        tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        complaintTable = createComplaintTable();
        VBox centerLayout = new VBox(20, formCard, tableTitle, complaintTable);
        centerLayout.setPadding(new Insets(30));
        centerLayout.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(complaintTable, Priority.ALWAYS);
        return centerLayout;
    }

    private VBox createFormCard() {
        String labelStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;";
        String fieldStyle = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10px; -fx-text-fill: #0f0c29;";
        Label typeLabel = new Label("Complaint Type"); typeLabel.setStyle(labelStyle);
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Maintenance", "Electricity", "Cleanliness", "Plumbing", "Other");
        typeBox.setPromptText("Select complaint type"); typeBox.setMaxWidth(Double.MAX_VALUE); typeBox.setStyle(fieldStyle);
        Label descLabel = new Label("Description"); descLabel.setStyle(labelStyle);
        TextArea descArea = new TextArea(); descArea.setPromptText("Describe your complaint in detail...");
        descArea.setWrapText(true); descArea.setPrefRowCount(4); descArea.setStyle(fieldStyle);
        Label urgencyLabel = new Label("Urgency Level"); urgencyLabel.setStyle(labelStyle);
        ComboBox<String> urgencyBox = new ComboBox<>();
        urgencyBox.getItems().addAll("Low", "Medium", "High");
        urgencyBox.setPromptText("Select urgency level"); urgencyBox.setMaxWidth(Double.MAX_VALUE); urgencyBox.setStyle(fieldStyle);
        Label roomLabel = new Label("Room Number"); roomLabel.setStyle(labelStyle);
        TextField roomField = new TextField("Block A - 204"); roomField.setStyle(fieldStyle);
        Label resultLabel = new Label(); resultLabel.setWrapText(true); resultLabel.setAlignment(Pos.CENTER);
        Button submitBtn = new Button("Submit Complaint");
        submitBtn.setMaxWidth(Double.MAX_VALUE); submitBtn.setPrefHeight(42);
        String bs = "-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        String bh = "-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        submitBtn.setStyle(bs);
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(bh));
        submitBtn.setOnMouseExited(e -> submitBtn.setStyle(bs));
        submitBtn.setOnAction(e -> {
            String type = typeBox.getValue(); String description = descArea.getText();
            String urgency = urgencyBox.getValue(); String roomNumber = roomField.getText();
            if (type == null || description.trim().isEmpty() || urgency == null || roomNumber.trim().isEmpty()) {
                resultLabel.setText("All fields are required."); resultLabel.setStyle("-fx-text-fill: #ef4444;");
            } else {
                Complaint nc = ComplaintController.submitComplaint(type, description, urgency, roomNumber, Session.getStudentID());
                resultLabel.setText("Complaint submitted! ID: " + nc.getComplaintId()); resultLabel.setStyle("-fx-text-fill: #34d399;");
                loadComplaintData(); typeBox.setValue(null); descArea.clear(); urgencyBox.setValue(null);
            }
        });
        VBox formFields = new VBox(15, new VBox(5, typeLabel, typeBox), new VBox(5, descLabel, descArea),
            new VBox(5, urgencyLabel, urgencyBox), new VBox(5, roomLabel, roomField), submitBtn, resultLabel);
        formFields.setAlignment(Pos.CENTER_LEFT);
        VBox formCard = new VBox(formFields); formCard.setPadding(new Insets(30));
        formCard.setMaxWidth(Double.MAX_VALUE); VBox.setVgrow(formCard, Priority.NEVER);
        formCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12px; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.08), 12, 0, 0, 3);");
        return formCard;
    }

    private TableView<Complaint> createComplaintTable() {
        TableView<Complaint> table = new TableView<>(complaintData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        table.setRowFactory(tv -> new TableRow<Complaint>() {
            @Override protected void updateItem(Complaint item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) setStyle("");
                else setStyle(getIndex() % 2 == 1 ? "-fx-background-color: #f8fafc;" : "-fx-background-color: #ffffff;");
            }
        });
        TableColumn<Complaint, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("complaintId"));
        TableColumn<Complaint, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Complaint, String> urgencyCol = new TableColumn<>("Urgency");
        urgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        TableColumn<Complaint, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(column -> new TableCell<Complaint, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) { setText(null); setStyle(""); } else {
                    setText(item);
                    switch (item) {
                        case "Submitted": setTextFill(Color.web("#f59e0b")); break;
                        case "Assigned": setTextFill(Color.web("#6366f1")); break;
                        case "In Progress": setTextFill(Color.web("#a855f7")); break;
                        case "Resolved": setTextFill(Color.web("#10b981")); break;
                        default: setTextFill(Color.web("#0f0c29")); break;
                    }
                }
            }
        });
        TableColumn<Complaint, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        table.getColumns().addAll(idCol, typeCol, urgencyCol, statusCol, dateCol);
        return table;
    }
}