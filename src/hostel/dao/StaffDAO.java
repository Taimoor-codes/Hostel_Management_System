package hostel.dao;

import hostel.util.DBConnection;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class StaffDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    // Returns map of staffID -> name for dropdown display
    public Map<String, String> getAllStaffMap() {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT staffID, name FROM MaintenanceStaff WHERE isAvailable=1";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("staffID"), rs.getString("name"));
            }
        } catch (SQLException e) {
            System.err.println("[StaffDAO] getAllStaffMap error: " + e.getMessage());
        }
        return map;
    }
}