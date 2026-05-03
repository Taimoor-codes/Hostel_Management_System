package hostel.ui;

import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import hostel.domain.User;

public class NavigationManager {

    public static Stage stage;
    public static String username;
    public static String role;
    public static User currentUser;

    public static void initialize(Stage s, String u, String r) {
        stage = s;
        username = u;
        role = r;
        currentUser = new User(u, r);
        System.out.println("NavigationManager initialized: " + r + " / " + u);
    }

    public static void navigateTo(String screen) {
        if (stage == null) {
            System.err.println("ERROR: stage is null!");
            return;
        }
        try {
            Scene scene = null;
            switch (screen) {
                case "login": new Main().start(stage); return;
                case "student-dashboard": scene = new StudentDashboard(stage, currentUser).getScene(); break;
                case "submit-complaint": scene = new SubmitComplaintView(stage, currentUser).getScene(); break;
                case "request-leave": scene = new RequestLeaveView(stage, currentUser).getScene(); break;
                case "room-change": scene = new RoomChangeRequestView(stage, currentUser).getScene(); break;
                case "financial-statement": scene = new FinancialStatementView(stage, currentUser).getScene(); break;
                case "manager-dashboard": scene = new ManagerDashboard(stage, currentUser).getScene(); break;
                case "allocate-room": scene = new AllocateRoomView(stage, currentUser).getScene(); break;
                case "assign-complaint": scene = new AssignComplaintView(stage, currentUser).getScene(); break;
                case "impose-penalty": scene = new ImposePenaltyView(stage, currentUser).getScene(); break;
                case "process-leave": scene = new ProcessLeaveView(stage, currentUser).getScene(); break;
                case "manage-policies": scene = new ManagePoliciesView(stage, currentUser).getScene(); break;
                case "check-rooms": scene = new CheckRoomAvailabilityView(stage, currentUser).getScene(); break;
                case "mess-dashboard": scene = new MessDashboard(stage, currentUser).getScene(); break;
                case "mark-attendance": scene = new MarkAttendanceView(stage, currentUser).getScene(); break;
                case "food-report": scene = new FoodConsumptionReportView(stage, currentUser).getScene(); break;
                case "staff-dashboard": scene = new StaffDashboard(stage, currentUser).getScene(); break;
                case "view-complaints": scene = new ViewAssignedComplaintsView(stage, currentUser).getScene(); break;
                case "accounts-dashboard": scene = new AccountsDashboard(stage, currentUser).getScene(); break;
                case "generate-bills": scene = new GenerateMonthlyBillView(stage, currentUser).getScene(); break;
                default: System.err.println("Unknown screen: " + screen); return;
            }
            if (scene != null) {
                // bind scene root to stage size when possible to make UI responsive/fullscreen-capable
                Parent root = scene.getRoot();
                if (root instanceof Region) {
                    Region r = (Region) root;
                    // bind preferred size to stage size so layouts expand/shrink with window
                    r.prefWidthProperty().bind(stage.widthProperty());
                    r.prefHeightProperty().bind(stage.heightProperty());
                }

                stage.setScene(scene);
                stage.show();
            }
        } catch (Exception e) {
            System.err.println("Navigation error to: " + screen);
            e.printStackTrace();
            Label err = new Label("Error loading: " + screen + "\n" + e.getMessage());
            err.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-padding: 30px;");
            stage.setScene(new Scene(new StackPane(err), 1100, 680));
            stage.show();
        }
    }
}