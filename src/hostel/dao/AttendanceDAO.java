package hostel.dao;

import hostel.domain.MealAttendance;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    public boolean insertAttendance(MealAttendance a) {
        String sql = "INSERT INTO MealAttendance (attendanceID, studentID, date, mealType, isPresent) " +
                     "VALUES (?,?,?,?,1)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "ATT-" + System.currentTimeMillis() + "-" + a.getStudentId());
            ps.setString(2, a.getStudentId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getMealType());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] insert error: " + e.getMessage());
            return false;
        }
    }

    public List<MealAttendance> getAllAttendance() {
        List<MealAttendance> list = new ArrayList<>();
        String sql = "SELECT * FROM MealAttendance";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MealAttendance(
                    rs.getString("date"),
                    rs.getString("mealType"),
                    rs.getString("studentID")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] getAll error: " + e.getMessage());
        }
        return list;
    }
}