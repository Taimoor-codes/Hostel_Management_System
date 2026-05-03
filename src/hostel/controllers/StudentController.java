package hostel.controllers;

import hostel.domain.Student;
import hostel.util.DBConnection;
import java.sql.*;

public class StudentController {

    public static Student findStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) return null;
        String sql = "SELECT s.studentID, s.name FROM Students s WHERE s.studentID = ?";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, studentId.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(rs.getString("studentID"), rs.getString("name"), "", 0.0);
            }
        } catch (SQLException e) {
            System.err.println("[StudentController] findStudent error: " + e.getMessage());
        }
        return null;
    }
}