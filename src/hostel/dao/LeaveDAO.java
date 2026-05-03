package hostel.dao;

import hostel.domain.LeaveRequest;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    /** Insert a new leave request */
    public boolean insertLeaveRequest(LeaveRequest lr) {
        String sql = "INSERT INTO LeaveRequests " +
                     "(leaveID,studentID,startDate,endDate,reason,status,duration) " +
                     "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, lr.getLeaveID());
            ps.setString(2, lr.getStudentID());
            ps.setDate  (3, Date.valueOf(lr.getStartDate()));
            ps.setDate  (4, Date.valueOf(lr.getEndDate()));
            ps.setString(5, lr.getReason());
            ps.setString(6, lr.getStatus());
            ps.setInt   (7, lr.getDuration());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] insertLeaveRequest error: " + e.getMessage());
            return false;
        }
    }

    /** Get all pending leave requests */
    public List<LeaveRequest> getPendingLeaves() {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM LeaveRequests WHERE status = 'Pending'";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveRequest lr = new LeaveRequest(
                    rs.getString("leaveID"),
                    rs.getString("studentID"),
                    rs.getDate("startDate").toLocalDate(),
                    rs.getDate("endDate").toLocalDate(),
                    rs.getString("reason")
                );
                lr.updateStatus(rs.getString("status"));
                list.add(lr);
            }
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] getPendingLeaves error: " + e.getMessage());
        }
        return list;
    }

    /** Get leave requests for a specific student (all statuses) */
    public List<LeaveRequest> getLeavesByStudent(String studentID) {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM LeaveRequests WHERE studentID = ? ORDER BY startDate DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest lr = new LeaveRequest(
                        rs.getString("leaveID"),
                        rs.getString("studentID"),
                        rs.getDate("startDate").toLocalDate(),
                        rs.getDate("endDate").toLocalDate(),
                        rs.getString("reason")
                    );
                    lr.updateStatus(rs.getString("status"));
                    list.add(lr);
                }
            }
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] getLeavesByStudent error: " + e.getMessage());
        }
        return list;
    }

    /** Get all pending leaves (alias) */
    public List<LeaveRequest> getAllPendingLeaves() {
        return getPendingLeaves();
    }

    /** Get a specific leave request by ID */
    public LeaveRequest getLeaveById(String leaveID) {
        String sql = "SELECT * FROM LeaveRequests WHERE leaveID = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, leaveID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LeaveRequest lr = new LeaveRequest(
                        rs.getString("leaveID"),
                        rs.getString("studentID"),
                        rs.getDate("startDate").toLocalDate(),
                        rs.getDate("endDate").toLocalDate(),
                        rs.getString("reason")
                    );
                    lr.updateStatus(rs.getString("status"));
                    return lr;
                }
            }
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] getLeaveById error: " + e.getMessage());
        }
        return null;
    }

    /** Update leave status (Approved / Rejected) */
    public boolean updateLeaveStatus(String leaveID, String status, String decision) {
        String sql = "UPDATE LeaveRequests SET status=?, managerDecision=? WHERE leaveID=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, decision);
            ps.setString(3, leaveID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] updateLeaveStatus error: " + e.getMessage());
            return false;
        }
    }

    /** Count approved leave days for a student in a given month (for billing) */
    public int getApprovedLeaveDays(String studentID, String yearMonth) {
        // yearMonth format: '2026-04'
        String sql = "SELECT SUM(duration) FROM LeaveRequests " +
                     "WHERE studentID=? AND status='Approved' " +
                     "AND FORMAT(startDate,'yyyy-MM')=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ps.setString(2, yearMonth);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[LeaveDAO] getApprovedLeaveDays error: " + e.getMessage());
        }
        return 0;
    }
}