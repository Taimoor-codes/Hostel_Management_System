package hostel.dao;

import hostel.domain.Penalty;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenaltyDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    public boolean insertPenalty(Penalty p) {
        String sql = "INSERT INTO Penalties (penaltyID, studentID, violationType, amount, description, managerID, dateImposed, isPaid) " +
                     "VALUES (?,?,?,?,?,?,GETDATE(),0)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getPenaltyId());
            ps.setString(2, p.getStudentId());
            ps.setString(3, p.getType());
            ps.setDouble(4, p.getAmount());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getManagerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PenaltyDAO] insert error: " + e.getMessage());
            return false;
        }
    }

    public List<Penalty> getPenaltiesByStudent(String studentID) {
        List<Penalty> list = new ArrayList<>();
        String sql = "SELECT * FROM Penalties WHERE studentID=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Penalty(
                    rs.getString("penaltyID"),
                    rs.getString("studentID"),
                    rs.getString("violationType"),
                    rs.getDouble("amount"),
                    rs.getString("description"),
                    rs.getString("managerID"),
                    rs.getString("dateImposed"),
                    rs.getInt("isPaid") == 1 ? "Paid" : "Unpaid"
                ));
            }
        } catch (SQLException e) {
            System.err.println("[PenaltyDAO] getByStudent error: " + e.getMessage());
        }
        return list;
    }
}