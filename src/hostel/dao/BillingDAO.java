package hostel.dao;

import hostel.domain.MessBill;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillingDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }

    /** Save a generated mess bill to DB */
    public boolean saveBill(MessBill bill) {
        String sql = "INSERT INTO MessBills" +
                     "(billID,studentID,billingMonth,totalAmount," +
                     "attendanceCharges,leaveAdjustment,penaltyAmount,status,generatedDate)" +
                     " VALUES(?,?,?,?,?,?,?,'Unpaid',CAST(GETDATE() AS DATE))";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, bill.getBillID());
            ps.setString(2, bill.getStudentID());
            ps.setString(3, bill.getBillingMonth());
            ps.setDouble(4, bill.getTotalAmount());
            ps.setDouble(5, bill.getAttendanceCharges());
            ps.setDouble(6, bill.getLeaveAdjustment());
            ps.setDouble(7, bill.getPenaltyAmount());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillingDAO] saveBill error: " + e.getMessage());
            return false;
        }
    }

    /** Get all bills for a student */
    public List<MessBill> getBillsByStudent(String studentID) {
        List<MessBill> bills = new ArrayList<>();
        String sql = "SELECT * FROM MessBills WHERE studentID=? ORDER BY generatedDate DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bills.add(new MessBill(
                    rs.getString("billID"),     rs.getString("studentID"),
                    rs.getString("billingMonth"),
                    rs.getDouble("attendanceCharges"),
                    rs.getDouble("leaveAdjustment"),
                    rs.getDouble("penaltyAmount")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getBillsByStudent error: " + e.getMessage());
        }
        return bills;
    }

    /** Get total meals attended by a student in a month */
    public int getAttendanceCount(String studentID, String yearMonth) {
        String sql = "SELECT COUNT(*) FROM MealAttendance " +
                     "WHERE studentID=? AND isPresent=1 " +
                     "AND FORMAT(date,'yyyy-MM')=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ps.setString(2, yearMonth);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getAttendanceCount error: " + e.getMessage());
        }
        return 0;
    }

    /** Get total unpaid penalties for a student */
    public double getUnbilledPenalties(String studentID) {
        String sql = "SELECT SUM(amount) FROM Penalties WHERE studentID=? AND isPaid=0";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[BillingDAO] getUnbilledPenalties error: " + e.getMessage());
        }
        return 0.0;
    }
    public int getTotalBillCount() {
        try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM MessBills");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return 0;
    }

    public int getUnpaidBillCount() {
        try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM MessBills WHERE status='Unpaid'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return 0;
    }

    public double getTotalRevenue() {
        try (PreparedStatement ps = conn().prepareStatement("SELECT SUM(totalAmount) FROM MessBills WHERE status='Paid'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return 0;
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

