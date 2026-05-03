package hostel.dao;

import hostel.domain.Complaint;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    public boolean insertComplaint(Complaint c) {
        String sql = "INSERT INTO Complaints (complaintID, studentID, [type], description, urgency, status, timestamp) " +
                     "VALUES (?,?,?,?,?,?,GETDATE())";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, c.getComplaintId());
            ps.setString(2, c.getStudentId());
            ps.setString(3, c.getType());
            ps.setString(4, c.getDescription());
            ps.setString(5, c.getUrgency());
            ps.setString(6, c.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] insert error: " + e.getMessage());
            return false;
        }
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT * FROM Complaints ORDER BY timestamp DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Complaint c = new Complaint(
                    rs.getString("studentID"),
                    rs.getString("type"),
                    rs.getString("description"),
                    rs.getString("urgency"),
                    ""
                );
                c.setComplaintId(rs.getString("complaintID"));
                c.setStatus(rs.getString("status"));
                c.setTimestamp(rs.getString("timestamp"));
                c.setAssignedStaffId(rs.getString("assignedStaffID"));
                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] getAllComplaints error: " + e.getMessage());
        }
        return list;
    }

    public boolean updateStatus(String complaintID, String status, String staffID) {
        String sql = "UPDATE Complaints SET status=?, assignedStaffID=? WHERE complaintID=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            if (staffID == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, staffID);
            }
            ps.setString(3, complaintID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] updateStatus error: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateStatusOnly(String complaintID, String status) {
        String sql = "UPDATE Complaints SET status=? WHERE complaintID=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, complaintID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ComplaintDAO] updateStatusOnly error: " + e.getMessage());
            return false;
        }
    }
}