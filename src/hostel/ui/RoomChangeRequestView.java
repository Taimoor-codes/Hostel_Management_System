package hostel.ui;

import hostel.controllers.RoomController;
import hostel.util.Session;
import hostel.domain.RoomChangeRequest;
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
import javafx.stage.Stage;

public class RoomChangeRequestView {
    private final Stage stage; private final User user; private final Scene scene;
    private TableView<RoomChangeRequest> requestTable;
    private final ObservableList<RoomChangeRequest> requestData = FXCollections.observableArrayList();
    private Label limitLabel;

    public RoomChangeRequestView(Stage stage, User user) {
        this.stage = stage; this.user = user; this.scene = createScene(); loadRequestData();
    }
    public Scene getScene() { return this.scene; }
    private void loadRequestData() {
        requestData.setAll(RoomController.getRoomChangesByStudent(Session.getStudentID()));
        if (limitLabel != null) { long used = RoomController.getUsedRequestCount(Session.getStudentID());
            limitLabel.setText("You have used " + used + " of 2 allowed room changes this academic year."); }
    }

    private Scene createScene() {
        BorderPane root = new BorderPane(); root.setLeft(createSidebar());
        BorderPane mainContent = new BorderPane(); mainContent.setStyle("-fx-background-color: #f8fafc;");
        mainContent.setTop(createTopBar());

        ScrollPane scrollPane = new ScrollPane(createCenterContent());
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8fafc; -fx-background-color: #f8fafc;");
        mainContent.setCenter(scrollPane);

        Label ucBadge = new Label("UC-06 \u00b7 Process Room Change Request");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge); badgePane.setPadding(new Insets(0,15,8,0)); badgePane.setAlignment(Pos.BOTTOM_RIGHT);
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
        sidebar.setMinWidth(180); sidebar.setMaxWidth(320); sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);"); sidebar.setPadding(new Insets(0, 0, 10, 0));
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
        Label title = new Label("Room Change Request"); title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox topBar = new HBox(15, backButton, title); topBar.setPadding(new Insets(20)); topBar.setPrefHeight(60);
        topBar.setAlignment(Pos.CENTER_LEFT); topBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return topBar;
    }

    private VBox createCenterContent() {
        Label title = new Label("Room Change Request"); title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        Label subtitle = new Label("Submit a request to change your hostel room."); subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        VBox titleBox = new VBox(5, title, subtitle); titleBox.setAlignment(Pos.CENTER);
        VBox currentRoomCard = new VBox(5); currentRoomCard.setStyle("-fx-background-color: #eef2ff; -fx-background-radius: 8px; -fx-padding: 15px;");
        Label roomInfo = new Label("Current Room: Block A - 204"); roomInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        Label occupancy = new Label("Occupancy: 2/4"); currentRoomCard.getChildren().addAll(roomInfo, occupancy);
        VBox policyCard = new VBox();
        policyCard.setStyle("-fx-background-color: #fffbeb; -fx-border-color: transparent transparent transparent #f59e0b; -fx-border-width: 0 0 0 4px; -fx-padding: 15px; -fx-background-radius: 0 8px 8px 0;");
        limitLabel = new Label("You have used 0 of 2 allowed room changes this academic year.");
        limitLabel.setStyle("-fx-text-fill: #64748b;"); policyCard.getChildren().add(limitLabel);
        VBox infoContainer = new VBox(10, currentRoomCard, policyCard); infoContainer.setMaxWidth(Double.MAX_VALUE);
        VBox formCard = createFormCard();
        Label tableTitle = new Label("My Requests"); tableTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        requestTable = createRequestTable();
        requestTable.setMinHeight(180);
        requestTable.setPrefHeight(220);
        VBox centerLayout = new VBox(16, titleBox, infoContainer, formCard, tableTitle, requestTable);
        centerLayout.setPadding(new Insets(30)); centerLayout.setAlignment(Pos.TOP_CENTER);
        return centerLayout;
    }

    private VBox createFormCard() {
        String labelStyle = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;";
        String fieldStyle = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px; -fx-padding: 10px; -fx-text-fill: #0f0c29;";
        Label blockLabel = new Label("Preferred Block"); blockLabel.setStyle(labelStyle);
        ComboBox<String> blockBox = new ComboBox<>(); blockBox.getItems().addAll("Block A", "Block B", "Block C", "Block D", "No Preference");
        blockBox.setMaxWidth(Double.MAX_VALUE); blockBox.setStyle(fieldStyle);
        Label typeLabel = new Label("Room Type"); typeLabel.setStyle(labelStyle);
        ComboBox<String> typeBox = new ComboBox<>(); typeBox.getItems().addAll("Single", "Double", "Triple", "Quad");
        typeBox.setMaxWidth(Double.MAX_VALUE); typeBox.setStyle(fieldStyle);
        Label reasonLabel = new Label("Reason for Change"); reasonLabel.setStyle(labelStyle);
        TextArea reasonArea = new TextArea(); reasonArea.setPromptText("Enter a valid reason..."); reasonArea.setPrefRowCount(2); reasonArea.setMaxHeight(60); reasonArea.setStyle(fieldStyle);
        CheckBox policyCheck = new CheckBox("I understand that room changes are subject to availability and policy approval");
        Label resultLabel = new Label(); resultLabel.setWrapText(true); resultLabel.setAlignment(Pos.CENTER);
        Button submitBtn = new Button("Submit Request"); submitBtn.setMaxWidth(Double.MAX_VALUE); submitBtn.setPrefHeight(42);
        String bs = "-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        String bh = "-fx-background-color: linear-gradient(to right, #4f46e5, #7c3aed); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8px; -fx-cursor: hand;";
        submitBtn.setStyle(bs); submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(bh)); submitBtn.setOnMouseExited(e -> submitBtn.setStyle(bs));
        submitBtn.setOnAction(e -> {
            String block = blockBox.getValue(); String type = typeBox.getValue(); String reason = reasonArea.getText();
            if (block == null || type == null || reason.trim().isEmpty()) { resultLabel.setText("All fields are required."); resultLabel.setStyle("-fx-text-fill: #ef4444;"); }
            else if (!policyCheck.isSelected()) { resultLabel.setText("You must accept the change policy."); resultLabel.setStyle("-fx-text-fill: #ef4444;"); }
            else { try { RoomController.submitRoomChangeRequest(Session.getStudentID(), block, type, reason);
                    resultLabel.setText("Room change requested successfully."); resultLabel.setStyle("-fx-text-fill: #34d399;");
                    loadRequestData(); blockBox.setValue(null); typeBox.setValue(null); reasonArea.clear(); policyCheck.setSelected(false);
                } catch (Exception ex) { resultLabel.setText(ex.getMessage()); resultLabel.setStyle("-fx-text-fill: #ef4444;"); } }
        });
        VBox formFields = new VBox(12, new VBox(4, blockLabel, blockBox), new VBox(4, typeLabel, typeBox),
            new VBox(4, reasonLabel, reasonArea), policyCheck, submitBtn, resultLabel);
        formFields.setAlignment(Pos.CENTER_LEFT);
        VBox formCard = new VBox(formFields); formCard.setPadding(new Insets(20));
        formCard.setMaxWidth(Double.MAX_VALUE); VBox.setVgrow(formCard, Priority.NEVER);
        formCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12px; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.08), 12, 0, 0, 3);");
        return formCard;
    }

    private TableView<RoomChangeRequest> createRequestTable() {
        TableView<RoomChangeRequest> table = new TableView<>(requestData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        table.setRowFactory(tv -> new TableRow<RoomChangeRequest>() {
            @Override protected void updateItem(RoomChangeRequest item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) setStyle(""); else setStyle(getIndex() % 2 == 1 ? "-fx-background-color: #f8fafc;" : "-fx-background-color: #ffffff;");
            }
        });
        TableColumn<RoomChangeRequest, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(new PropertyValueFactory<>("requestId"));
        TableColumn<RoomChangeRequest, String> blockCol = new TableColumn<>("Block"); blockCol.setCellValueFactory(new PropertyValueFactory<>("preferredBlock"));
        TableColumn<RoomChangeRequest, String> typeCol = new TableColumn<>("Type"); typeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        TableColumn<RoomChangeRequest, String> reasonCol = new TableColumn<>("Reason"); reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        TableColumn<RoomChangeRequest, String> statusCol = new TableColumn<>("Status"); statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<RoomChangeRequest, String> dateCol = new TableColumn<>("Date"); dateCol.setCellValueFactory(new PropertyValueFactory<>("requestDate"));
        table.getColumns().addAll(idCol, blockCol, typeCol, reasonCol, statusCol, dateCol);
        return table;
    }
}