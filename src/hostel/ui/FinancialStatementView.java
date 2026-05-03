package hostel.ui;

import hostel.controllers.BillingController;
import hostel.domain.FinancialStatement;
import hostel.util.Session;
import hostel.domain.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FinancialStatementView {
	private final Stage stage; private final User user; private final Scene scene;
	private final Label periodLabel = new Label("Month-Year: -");
	private final Label leaveDeductionLabel = new Label("-Rs. 300");
	private final Label totalLabel = new Label("Rs. 7700");
	private final Label statusBadge = new Label("UNPAID");
	private final VBox statementCard = new VBox(12);

	public FinancialStatementView(Stage stage, User user) { this.stage = stage; this.user = user; this.scene = createScene(); }
	public Scene getScene() { return scene; }

	private Scene createScene() {
		BorderPane root = new BorderPane(); root.setLeft(createSidebar());
		BorderPane content = new BorderPane(); content.setStyle("-fx-background-color: #f8fafc;");
		content.setTop(createTopBar()); content.setCenter(createMainContent());
		Label ucBadge = new Label("UC-13 \u00b7 Generate Student Financial Statement");
		ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
		HBox badgePane = new HBox(ucBadge); badgePane.setPadding(new Insets(0,15,8,0)); badgePane.setAlignment(Pos.BOTTOM_RIGHT);
		content.setBottom(badgePane); root.setCenter(content);
		return new Scene(root, 1100, 680);
	}

	private VBox createSidebar() {
		Label logo = new Label("HMS"); logo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
		Label subtitle = new Label("Student Portal"); subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #c084fc;");
		VBox logoBox = new VBox(-5, logo, subtitle); logoBox.setAlignment(Pos.CENTER_LEFT); logoBox.setPadding(new Insets(20, 0, 20, 20));
		VBox nav = new VBox(5, createNavButton("\uD83C\uDFE0 Dashboard"), createNavButton("\uD83D\uDCCB Submit Complaint (UC-01)"),
		createNavButton("\uD83D\uDEAA Request Leave (UC-02)"), createNavButton("\uD83D\uDD04 Room Change (UC-06)"), createNavButton("\uD83D\uDCB0 Financial Statement (UC-13)"));
		VBox spacer = new VBox(); VBox.setVgrow(spacer, Priority.ALWAYS);
		Button logout = createNavButton("\uD83D\uDEAA Logout");
		VBox sidebar = new VBox(20, logoBox, nav, spacer, logout);
		sidebar.setMinWidth(180); sidebar.setMaxWidth(320); sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);"); sidebar.setPadding(new Insets(0, 0, 10, 0));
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
			if (text.contains("Dashboard")) NavigationManager.navigateTo("student-dashboard");
			else if (text.contains("Submit Complaint")) NavigationManager.navigateTo("submit-complaint");
			else if (text.contains("Request Leave")) NavigationManager.navigateTo("request-leave");
			else if (text.contains("Room Change")) NavigationManager.navigateTo("room-change");
			else if (text.contains("Financial Statement")) NavigationManager.navigateTo("financial-statement");
			else if (text.contains("Logout")) NavigationManager.navigateTo("login");
		});
		return b;
	}

	private HBox createTopBar() {
		Button back = new Button("\u2190 Dashboard");
		back.setStyle("-fx-background-color: transparent; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		back.setOnAction(e -> NavigationManager.navigateTo("student-dashboard"));
		Label title = new Label("Financial Statement"); title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		HBox top = new HBox(15, back, title); top.setPadding(new Insets(20)); top.setPrefHeight(60);
		top.setAlignment(Pos.CENTER_LEFT); top.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
		return top;
	}

	private VBox createMainContent() {
		Label title = new Label("Financial Statement"); title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		String fs2 = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px;";
		ComboBox<String> monthBox = new ComboBox<>();
		monthBox.getItems().addAll("January","February","March","April","May","June","July","August","September","October","November","December");
		monthBox.setPromptText("Month"); monthBox.setStyle(fs2);
		ComboBox<String> yearBox = new ComboBox<>(); yearBox.getItems().addAll("2024","2025"); yearBox.setPromptText("Year"); yearBox.setStyle(fs2);
		Button generate = new Button("Generate Statement");
		generate.setStyle("-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;");
		HBox selector = new HBox(10, monthBox, yearBox, generate); selector.setAlignment(Pos.CENTER_LEFT);
		buildStatementCard(); statementCard.setVisible(false); statementCard.setManaged(false);
		generate.setOnAction(e -> {
			String month = monthBox.getValue(); String year = yearBox.getValue();
			if (month == null || year == null) return;
			FinancialStatement fs = BillingController.generateStatement(Session.getStudentID(), month, year);
			periodLabel.setText("Month-Year: " + fs.getMonth() + " " + fs.getYear());
			leaveDeductionLabel.setText("-Rs. " + (int) fs.getLeaveDeduction());
			totalLabel.setText("Rs. " + (int) fs.getTotalAmount());
			if ("PAID".equalsIgnoreCase(fs.getStatus())) {
				statusBadge.setText("PAID"); statusBadge.setStyle("-fx-background-color: #f0fdf4; -fx-text-fill: #34d399; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");
			} else {
				statusBadge.setText("UNPAID"); statusBadge.setStyle("-fx-background-color: #fff1f2; -fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");
			}
			statementCard.setVisible(true); statementCard.setManaged(true);
		});
		VBox wrap = new VBox(18, title, selector, statementCard); wrap.setPadding(new Insets(30));
		return wrap;
	}

	private void buildStatementCard() {
		Label studentName = new Label("Student Name: student1"); Label studentId = new Label("Student ID: " + user.getUsername());
		Label room = new Label("Room: Block A - 204"); periodLabel.setStyle("-fx-text-fill: #64748b;");
		HBox h1 = row("Mess Charges (base)", "Rs. 8000", "#0f0c29"); HBox h2 = row("Attendance Deduction", "-Rs. 500", "#10b981");
		HBox h3 = row("Leave Deduction", "-Rs. 300", "#10b981"); leaveDeductionLabel.setStyle("-fx-text-fill: #34d399;");
		((Label) h3.getChildren().get(2)).textProperty().bind(leaveDeductionLabel.textProperty());
		HBox h4 = row("Penalties", "+Rs. 500", "#ef4444");
		totalLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
		HBox totalRow = new HBox(); Label t = new Label("Total"); t.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
		Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS); totalRow.getChildren().addAll(t, sp, totalLabel);
		statusBadge.setStyle("-fx-background-color: #fff1f2; -fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");
		Button exportBtn = new Button("Print / Export");
		exportBtn.setStyle("-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;");
		exportBtn.setOnAction(e -> { Alert a = new Alert(Alert.AlertType.INFORMATION, "Export feature coming soon", ButtonType.OK); a.setHeaderText(null); a.showAndWait(); });
		HBox footer = new HBox(10, statusBadge, exportBtn); footer.setAlignment(Pos.CENTER_LEFT);
		statementCard.getChildren().addAll(studentName, studentId, room, periodLabel, h1, h2, h3, h4, totalRow, footer);
		statementCard.setPadding(new Insets(24)); statementCard.setMaxWidth(700);
		statementCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12px; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 12px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.08), 12, 0, 0, 3);");
	}

	private HBox row(String left, String right, String color) {
		Label l = new Label(left); Label r = new Label(right); r.setStyle("-fx-text-fill: " + color + ";");
		Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
		HBox row = new HBox(10, l, sp, r); row.setAlignment(Pos.CENTER_LEFT);
		return row;
	}
}
