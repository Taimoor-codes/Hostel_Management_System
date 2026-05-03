package hostel.ui;

import hostel.controllers.ComplaintController;

import hostel.controllers.LeaveController;
import hostel.domain.Complaint;
import hostel.domain.User;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class ManagerDashboard {

	private final Stage stage;
	private final User user;
	private final Scene scene;

				 public ManagerDashboard() {
					// Minimal placeholder scene to avoid NPE if no-arg ctor is invoked by tools.
					this.stage = null;
					this.user = null;
					this.scene = new Scene(new VBox(), 1100, 680);
				}
	 
	public ManagerDashboard(Stage stage, User user) {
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
		Label subtitle = new Label("Manager Portal");
		subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #818cf8;");
		VBox logoBox = new VBox(-5, logo, subtitle);
		logoBox.setAlignment(Pos.CENTER_LEFT);
		logoBox.setPadding(new Insets(20, 0, 20, 20));

		VBox nav = new VBox(5,
			createNavButton("\uD83C\uDFE0 Dashboard"),
			createNavButton("\uD83D\uDECF Allocate Room (UC-04)"),
			createNavButton("\uD83D\uDCCB Complaints (UC-07)"),
			createNavButton("\u26A0 Impose Penalty (UC-09)"),
			createNavButton("\uD83D\uDEAA Leave Requests (UC-12)"),
			createNavButton("\u2699 Manage Policies (UC-14)"),
			createNavButton("\uD83D\uDD0D Room Availability (UC-15)")
		);

		VBox spacer = new VBox();
		VBox.setVgrow(spacer, Priority.ALWAYS);
		Button logout = createNavButton("\uD83D\uDEAA Logout");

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
		b.setOnMouseEntered(e -> b.setStyle(text.contains("Logout") ?
			"-fx-background-color: #ef4444; -fx-text-fill: #f1f5f9; -fx-padding: 10 20; -fx-font-size: 13px;" : hover));
		b.setOnMouseExited(e -> b.setStyle(base));
		b.setOnAction(e -> {
			if (text.contains("Logout")) NavigationManager.navigateTo("login");
			else if (text.contains("Allocate Room")) NavigationManager.navigateTo("allocate-room");
			else if (text.contains("Complaints")) NavigationManager.navigateTo("assign-complaint");
			else if (text.contains("Impose Penalty")) NavigationManager.navigateTo("impose-penalty");
			else if (text.contains("Leave Requests")) NavigationManager.navigateTo("process-leave");
			else if (text.contains("Manage Policies")) NavigationManager.navigateTo("manage-policies");
			else if (text.contains("Room Availability")) NavigationManager.navigateTo("check-rooms");
			else if (!text.contains("Dashboard")) System.out.println("Navigate to: " + text);
			else NavigationManager.navigateTo("manager-dashboard");
		});
		return b;
	}

	private HBox createTopBar() {
		Label title = new Label("Manager Dashboard");
		title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		HBox top = new HBox(title);
		top.setPadding(new Insets(20));
		top.setPrefHeight(60);
		top.setAlignment(Pos.CENTER_LEFT);
		top.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
		return top;
	}

	private VBox createMainContent() {
		long pendingComplaints = ComplaintController.getAllPendingCount();
		long pendingLeaves = LeaveController.getAllPendingCount();

		HBox cards = new HBox(20,
			card("Pending Complaints", String.valueOf(pendingComplaints), "#fff1f2", "#ef4444"),
			card("Pending Leaves", String.valueOf(pendingLeaves), "#fffbeb", "#f59e0b"),
			card("Occupied Rooms", "18/24", "#eef2ff", "#6366f1"), // TODO: RoomDAO
			card("Total Students", "24", "#f0fdf4", "#10b981") // TODO: StudentDAO
		);

		Label tableTitle = new Label("Recent Complaints");
		tableTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");

		TableView<Complaint> table = createRecentComplaintsTable();

		VBox wrap = new VBox(22, cards, tableTitle, table);
		wrap.setPadding(new Insets(30));
		VBox.setVgrow(table, Priority.ALWAYS);
		return wrap;
	}

	private VBox card(String title, String value, String bg, String border) {
		Label t = new Label(title);
		t.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
		Label v = new Label(value);
		v.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		VBox box = new VBox(6, t, v);
		box.setPadding(new Insets(20));
		box.setMinWidth(220);
		box.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 10px; -fx-border-color: " + border + " transparent transparent transparent; -fx-border-width: 4px; -fx-border-radius: 10px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.10), 8, 0, 0, 2);");
		return box;
	}

	private TableView<Complaint> createRecentComplaintsTable() {
		TableView<Complaint> table = new TableView<>();
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		table.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 8px; -fx-background-radius: 8px;");

		TableColumn<Complaint, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("complaintId"));

		TableColumn<Complaint, String> studentCol = new TableColumn<>("Student");
		studentCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));

		TableColumn<Complaint, String> typeCol = new TableColumn<>("Type");
		typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

		TableColumn<Complaint, String> urgencyCol = new TableColumn<>("Urgency");
		urgencyCol.setCellValueFactory(new PropertyValueFactory<>("urgency"));

		TableColumn<Complaint, String> statusCol = new TableColumn<>("Status");
		statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
		statusCol.setCellFactory(col -> new TableCell<Complaint, String>() {
			@Override
			protected void updateItem(String item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || item == null) {
					setText(null);
					return;
				}
				setText(item);
				switch (item) {
					case "Submitted": setTextFill(Color.web("#f59e0b")); break;
					case "Assigned": setTextFill(Color.web("#6366f1")); break;
					case "In Progress": setTextFill(Color.web("#a855f7")); break;
					case "Resolved": setTextFill(Color.web("#10b981")); break;
					default: setTextFill(Color.web("#0f0c29"));
				}
			}
		});

		table.getColumns().addAll(idCol, studentCol, typeCol, urgencyCol, statusCol);

		List<Complaint> all = ComplaintController.getAllComplaints();
		int from = Math.max(0, all.size() - 5);
		List<Complaint> recent = all.subList(from, all.size());
		table.setItems(FXCollections.observableArrayList(recent));
		table.setRowFactory(tv -> new TableRow<Complaint>() {
			@Override
			protected void updateItem(Complaint item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || item == null) setStyle("");
				else setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #ffffff;" : "-fx-background-color: #f8fafc;");
			}
		});

		return table;
	}

}
