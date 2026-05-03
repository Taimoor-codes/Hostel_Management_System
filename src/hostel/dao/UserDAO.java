package hostel.dao;

import hostel.util.DBConnection;
import hostel.util.Session;
import java.sql.*;

public class UserDAO {

    public boolean validateLogin(String username, String password) {
        String sql = "SELECT userID, role FROM Users WHERE username=? AND password=?";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String userID = rs.getString("userID");
                String role   = rs.getString("role");
                Session.login(userID, role, username);

                // Look up studentID if role is Student
                if ("Student".equalsIgnoreCase(role)) {
                    String sql2 = "SELECT studentID FROM Students WHERE userID=?";
                    try (PreparedStatement ps2 = DBConnection.getInstance().getConnection().prepareStatement(sql2)) {
                        ps2.setString(1, userID);
                        ResultSet rs2 = ps2.executeQuery();
                        if (rs2.next()) {
                            Session.setStudentID(rs2.getString("studentID"));
                        }
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] validateLogin error: " + e.getMessage());
        }
        return false;
    }
}