package hostel.ui;

import hostel.controllers.ComplaintController;
import hostel.dao.StaffDAO;
import java.util.Map;
import hostel.domain.Complaint;
import hostel.domain.User;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AssignComplaintView {
	private final Map<String, String> staffMap = new StaffDAO().getAllStaffMap();
    private final Stage stage; private final User user; private final Scene scene;
    private final ObservableList<Complaint> submittedComplaints = FXCollections.observableArrayList();
    private final Label detailsLabel = new Label("Select a complaint to view details.");
    private final Label messageLabel = new Label();
    private final ComboBox<String> staffBox = new ComboBox<>();
    private TableView<Complaint> table;

    public AssignComplaintView(Stage stage, User user) { this.stage = stage; this.user = user; this.scene = createScene(); refreshTable(); }
    public Scene getScene() { return scene; }

    private Scene createScene() {
        BorderPane root = new BorderPane(); root.setLeft(createSidebar());
        BorderPane content = new BorderPane(); content.setStyle("-fx-background-color: #f8fafc;");
        content.setTop(createTopBar()); content.setCenter(createMainContent());
        Label ucBadge = new Label("UC-07 \u00b7 Assign Complaint to Staff");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge); badgePane.setPadding(new Insets(0,15,8,0)); badgePane.setAlignment(Pos.BOTTOM_RIGHT);
        content.setBottom(badgePane); root.setCenter(content);
        return new Scene(root, 1100, 680);
    }

    private VBox createSidebar() {
        Label logo = new Label("HMS"); logo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
        Label subtitle = new Label("Manager Portal"); subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #818cf8;");
        VBox logoBox = new VBox(-5, logo, subtitle); logoBox.setAlignment(Pos.CENTER_LEFT); logoBox.setPadding(new Insets(20, 0, 20, 20));
        VBox nav = new VBox(5, createNavButton("\uD83C\uDFE0 Dashboard"), createNavButton("\uD83D\uDECF Allocate Room (UC-04)"),
            createNavButton("\uD83D\uDCCB Complaints (UC-07)"), createNavButton("\u26A0 Impose Penalty (UC-09)"),
            createNavButton("\uD83D\uDEAA Leave Requests (UC-12)"), createNavButton("\u2699 Manage Policies (UC-14)"),
            createNavButton("\uD83D\uDD0D Room Availability (UC-15)"));
        VBox spacer = new VBox(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = createNavButton("\uD83D\uDEAA Logout");
        VBox sidebar = new VBox(20, logoBox, nav, spacer, logout); sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);"); sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button b = new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        String base = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hover = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(text.contains("Logout") ? "-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hover));
        b.setOnMouseExited(e -> b.setStyle(base));
        b.setOnAction(e -> {
            if (text.contains("Dashboard")) NavigationManager.navigateTo("manager-dashboard");
            else if (text.contains("Complaints")) NavigationManager.navigateTo("assign-complaint");
            else if (text.contains("Impose Penalty")) NavigationManager.navigateTo("impose-penalty");
            else if (text.contains("Leave Requests")) NavigationManager.navigateTo("process-leave");
            else if (text.contains("Logout")) NavigationManager.navigateTo("login");
        });
        return b;
    }

    private HBox createTopBar() {
        Label title = new Label("Assign Complaints to Staff"); title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox top = new HBox(title); top.setPadding(new Insets(20)); top.setPrefHeight(60);
        top.setAlignment(Pos.CENTER_LEFT); top.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return top;
    }

    private VBox createMainContent() {
        Label title = new Label("Assign Complaints to Staff"); title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        table = createTable();
        detailsLabel.setWrapText(true); VBox detailsCard = new VBox(detailsLabel); detailsCard.setPadding(new Insets(15));
        detailsCard.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        staffMap.forEach((id, name) -> staffBox.getItems().add(name));
        staffBox.setPromptText("Assign To");
        staffBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        Button assignBtn = new Button("Assign");
        assignBtn.setStyle("-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;");
        assignBtn.setOnAction(e -> assignSelected());
        HBox assignPanel = new HBox(10, new Label("Assign To"), staffBox, assignBtn); assignPanel.setAlignment(Pos.CENTER_LEFT);
        messageLabel.setStyle("-fx-text-fill: #34d399;");
        VBox root = new VBox(16, title, table, detailsCard, assignPanel, messageLabel);
        root.setPadding(new Insets(30)); VBox.setVgrow(table, Priority.ALWAYS);
        return root;
    }

    private TableView<Complaint> createTable() {
        TableView<Complaint> t = new TableView<>(submittedComplaints); t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Complaint, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(new PropertyValueFactory<>("complaintId"));
        TableColumn<Complaint, String> studentCol = new TableColumn<>("Student ID"); studentCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        TableColumn<Complaint, String> typeCol = new TableColumn<>("Type"); typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<Complaint, String> urgencyCol = new TableColumn<>("Urgency"); urgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));
        TableColumn<Complaint, String> descCol = new TableColumn<>("Description"); descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        TableColumn<Complaint, String> dateCol = new TableColumn<>("Date"); dateCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        t.getColumns().addAll(idCol, studentCol, typeCol, urgencyCol, descCol, dateCol);
        t.setRowFactory(tv -> new TableRow<Complaint>() {
            @Override protected void updateItem(Complaint item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setStyle(""); else setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #ffffff;" : "-fx-background-color: #f8fafc;");
            }
        });
        t.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) detailsLabel.setText("Complaint ID: " + selected.getComplaintId() + "\nStudent ID: " + selected.getStudentId()
                + "\nType: " + selected.getType() + "\nUrgency: " + selected.getUrgency() + "\nDescription: " + selected.getDescription()
                + "\nDate: " + selected.getTimestamp() + "\nStatus: " + selected.getStatus());
        });
        return t;
    }

    private void refreshTable() {
        List<Complaint> all = ComplaintController.getAllComplaints();
        submittedComplaints.setAll(all.stream().filter(c -> "Submitted".equalsIgnoreCase(c.getStatus())).collect(Collectors.toList()));
    }

    private void assignSelected() {
        Complaint selected = table.getSelectionModel().getSelectedItem(); String staffName = staffBox.getValue();
        if (selected == null || staffName == null) return;
        String staffID = staffMap.entrySet().stream().filter(e -> e.getValue().equals(staffName)).map(Map.Entry::getKey).findFirst().orElse(null);
        if (staffID == null) { messageLabel.setText("Staff not found."); return; }
        boolean ok = ComplaintController.assignComplaint(selected.getComplaintId(), staffID);
        if (ok) { messageLabel.setText("Complaint assigned to " + staffName + " successfully."); refreshTable(); detailsLabel.setText("Select a complaint to view details."); }
    }
}