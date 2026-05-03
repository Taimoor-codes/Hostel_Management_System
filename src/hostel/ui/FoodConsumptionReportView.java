package hostel.ui;

import hostel.controllers.ReportController;
import hostel.controllers.ReportController.FoodReport;
import hostel.controllers.ReportController.FoodReportRow;
import hostel.domain.User;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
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
public class FoodConsumptionReportView {
    private final Stage stage; private final User user; private final Scene scene;
    private final Label totalMealsLabel = new Label("0"); private final Label foodKgLabel = new Label("0.0");
    private final Label wasteKgLabel = new Label("0.0"); private final Label costLabel = new Label("0.0");
    private final ObservableList<FoodReportRow> rows = FXCollections.observableArrayList();

    public FoodConsumptionReportView(Stage stage, User user) { this.stage = stage; this.user = user; this.scene = createScene(); }
    public Scene getScene() { return scene; }

    private Scene createScene() {
        BorderPane root = new BorderPane(); root.setLeft(createSidebar());
        BorderPane content = new BorderPane(); content.setStyle("-fx-background-color: #f8fafc;");
        content.setTop(createTopBar()); content.setCenter(createMainContent());
        Label ucBadge = new Label("UC-10 \u00b7 Generate Food Consumption Report");
        ucBadge.setStyle("-fx-font-size: 10px; -fx-text-fill: #94a3b8; -fx-font-style: italic;");
        HBox badgePane = new HBox(ucBadge); badgePane.setPadding(new Insets(0,15,8,0)); badgePane.setAlignment(Pos.BOTTOM_RIGHT);
        content.setBottom(badgePane); root.setCenter(content);
        return new Scene(root, 1100, 680);
    }

    private VBox createSidebar() {
        Label logo = new Label("HMS"); logo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
        Label subtitle = new Label("Mess Portal"); subtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #34d399;");
        VBox logoBox = new VBox(-5, logo, subtitle); logoBox.setAlignment(Pos.CENTER_LEFT); logoBox.setPadding(new Insets(20, 0, 20, 20));
        VBox nav = new VBox(5, navBtn("Dashboard"), navBtn("Mark Attendance (UC-03)"), navBtn("Food Report (UC-10)"));
        VBox spacer = new VBox(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = navBtn("Logout");
        VBox sidebar = new VBox(20, logoBox, nav, spacer, logout); sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0f0c29, #302b63, #24243e);"); sidebar.setPadding(new Insets(0, 0, 10, 0));
        return sidebar;
    }

    private Button navBtn(String text) {
        Button b = new Button(text); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT);
        String base = "-fx-background-color: transparent; -fx-text-fill: #94a3b8; -fx-padding: 10 20; -fx-font-size: 13px;";
        String hover = "-fx-background-color: rgba(139,92,246,0.2); -fx-text-fill: #e0e7ff; -fx-padding: 10 20; -fx-font-size: 13px;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle("Logout".equals(text) ?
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
        Label title = new Label("Food Consumption Report"); title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        HBox top = new HBox(title); top.setPadding(new Insets(20)); top.setPrefHeight(60);
        top.setAlignment(Pos.CENTER_LEFT); top.setStyle("-fx-background-color: #ffffff; -fx-border-color: transparent transparent #e2e8f0 transparent; -fx-border-width: 0 0 1 0;");
        return top;
    }

    private VBox createMainContent() {
        Label title = new Label("Food Consumption Report"); title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f0c29;");
        String fieldStyle = "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-width: 1px; -fx-border-radius: 8px; -fx-background-radius: 8px;";
        DatePicker start = new DatePicker(LocalDate.now().minusDays(7)); start.setStyle(fieldStyle);
        DatePicker end = new DatePicker(LocalDate.now()); end.setStyle(fieldStyle);
        Button generate = new Button("Generate"); generate.setStyle("-fx-background-color: linear-gradient(to right, #6366f1, #8b5cf6); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-cursor: hand;");
        HBox filter = new HBox(10, new Label("Start"), start, new Label("End"), end, generate); filter.setAlignment(Pos.CENTER_LEFT);
        VBox reportCard = new VBox(8, line("Total Meals Served", totalMealsLabel), line("Estimated Food Consumed (kg)", foodKgLabel),
            line("Estimated Waste (kg)", wasteKgLabel), line("Cost Estimate", costLabel));
        reportCard.setPadding(new Insets(14));
        reportCard.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 10px; -fx-background-radius: 10px; -fx-effect: dropshadow(gaussian, rgba(99,102,241,0.08), 10, 0, 0, 2);");
        TableView<FoodReportRow> table = new TableView<>(rows); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().add(col("Date", "date")); table.getColumns().add(col("Breakfast Count", "breakfastCount"));
        table.getColumns().add(col("Lunch Count", "lunchCount")); table.getColumns().add(col("Dinner Count", "dinnerCount"));
        table.getColumns().add(col("Total", "total"));
        table.setRowFactory(tv -> new TableRow<FoodReportRow>() {
            @Override protected void updateItem(FoodReportRow item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setStyle(""); else setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #ffffff;" : "-fx-background-color: #f8fafc;");
            }
        });
        generate.setOnAction(e -> {
            FoodReport report = ReportController.generateFoodReport(start.getValue().toString(), end.getValue().toString());
            totalMealsLabel.setText(String.valueOf(report.getTotalMealsServed()));
            foodKgLabel.setText(String.format("%.2f", report.getEstimatedFoodKg()));
            wasteKgLabel.setText(String.format("%.2f", report.getEstimatedWasteKg()));
            costLabel.setText("Rs. " + String.format("%.2f", report.getCostEstimate()));
            rows.setAll(report.getRows());
        });
        VBox root = new VBox(14, title, filter, reportCard, table); root.setPadding(new Insets(30)); VBox.setVgrow(table, Priority.ALWAYS);
        return root;
    }

    private HBox line(String label, Label valueLabel) {
        Label l = new Label(label); Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox row = new HBox(10, l, sp, valueLabel); row.setAlignment(Pos.CENTER_LEFT); return row;
    }

    private TableColumn<FoodReportRow, ?> col(String title, String property) {
        TableColumn<FoodReportRow, Object> c = new TableColumn<>(title); c.setCellValueFactory(new PropertyValueFactory<>(property)); return c;
    }
}