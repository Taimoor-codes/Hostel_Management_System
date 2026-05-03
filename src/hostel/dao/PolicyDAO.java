package hostel.dao;

import hostel.util.DBConnection;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class PolicyDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    public Map<String, String> getPolicy() {
        Map<String, String> map = new HashMap<>();
        String sql = "SELECT * FROM Policy WHERE policyID=1";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                map.put("maxLeaveDays",    String.valueOf(rs.getInt("maxLeaveDays")));
                map.put("maxRoomChanges",  String.valueOf(rs.getInt("maxRoomChanges")));
                map.put("messCutoffTime",  rs.getString("mealCutoffTime"));
                map.put("perMealCharge",   String.valueOf(rs.getDouble("perMealCharge")));
            }
        } catch (SQLException e) {
            System.err.println("[PolicyDAO] getPolicy error: " + e.getMessage());
        }
        return map;
    }

    public boolean updatePolicy(int maxLeaveDays, int maxRoomChanges) {
        String sql = "UPDATE Policy SET maxLeaveDays=?, maxRoomChanges=? WHERE policyID=1";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, maxLeaveDays);
            ps.setInt(2, maxRoomChanges);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PolicyDAO] update error: " + e.getMessage());
            return false;
        }
    }
}