package hostel.controllers;

import hostel.dao.BillingDAO;
import hostel.dao.LeaveDAO;
import hostel.domain.FinancialStatement;
import hostel.domain.MessBill;
import hostel.domain.Policy;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GRASP Controller  : handles UC-05 (Generate Monthly Mess Bill)
 * GRASP Creator     : creates MessBill objects
 * GRASP Info Expert : MessBill computes its own total
 * GoF Facade        : coordinates Attendance, Leave, Penalty subsystems
 * GoF Strategy      : billing calculation encapsulated in MessBill.computeTotal()
 */
public class BillingController {

    private final BillingDAO billingDAO = new BillingDAO();
    private final LeaveDAO   leaveDAO   = new LeaveDAO();

    // UC-05: Generate bill for one student
    public MessBill generateMonthlyBill(String studentID, String yearMonth) {
        double perMeal           = Policy.getInstance().getPerMealCharge();
        int    mealsAttended     = billingDAO.getAttendanceCount(studentID, yearMonth);
        double attendanceCharges = mealsAttended * perMeal;
        int    leaveDays         = leaveDAO.getApprovedLeaveDays(studentID, yearMonth);
        double leaveAdjustment   = leaveDays * 3 * perMeal;
        double penaltyAmount     = billingDAO.getUnbilledPenalties(studentID);

        String billID = "BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        MessBill bill = new MessBill(billID, studentID, yearMonth,
                                     attendanceCharges, leaveAdjustment, penaltyAmount);
        return billingDAO.saveBill(bill) ? bill : null;
    }

    public List<MessBill> getBillHistory(String studentID) {
        return billingDAO.getBillsByStudent(studentID);
    }

    // ── Static API used by UI ────────────────────────────────

    public static List<MessBill> generateAllBills(String month, String year) {
        String[] months = {"January","February","March","April","May","June",
                           "July","August","September","October","November","December"};
        String monthNum = "01";
        for (int i = 0; i < months.length; i++) {
            if (months[i].equalsIgnoreCase(month)) {
                monthNum = String.format("%02d", i + 1);
                break;
            }
        }
        String yearMonth = year + "-" + monthNum;

        List<MessBill> list = new ArrayList<>();
        String sql = "SELECT studentID, name FROM Students";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            BillingController bc = new BillingController();
            while (rs.next()) {
                String studentID = rs.getString("studentID");
                String name      = rs.getString("name");
                MessBill bill    = bc.generateMonthlyBill(studentID, yearMonth);
                if (bill != null) {
                    bill.setStudentName(name);
                    list.add(bill);
                }
            }
        } catch (SQLException e) {
            System.err.println("[BillingController] generateAllBills error: " + e.getMessage());
        }
        return list;
    }

    public static List<MessBill> getBillsForPeriod(String month, String year) {
        String[] months = {"January","February","March","April","May","June",
                           "July","August","September","October","November","December"};
        String monthNum = "01";
        for (int i = 0; i < months.length; i++) {
            if (months[i].equalsIgnoreCase(month)) {
                monthNum = String.format("%02d", i + 1);
                break;
            }
        }
        String yearMonth = year + "-" + monthNum;
        List<MessBill> list = new ArrayList<>();
        String sql = "SELECT b.*, s.name FROM MessBills b " +
                     "JOIN Students s ON b.studentID = s.studentID " +
                     "WHERE b.billingMonth = ?";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                MessBill bill = new MessBill(
                    rs.getString("billID"),
                    rs.getString("studentID"),
                    rs.getString("billingMonth"),
                    rs.getDouble("attendanceCharges"),
                    rs.getDouble("leaveAdjustment"),
                    rs.getDouble("penaltyAmount")
                );
                bill.setStudentName(rs.getString("name"));
                bill.setStatus(rs.getString("status"));
                list.add(bill);
            }
        } catch (SQLException e) {
            System.err.println("[BillingController] getBillsForPeriod error: " + e.getMessage());
        }
        return list;
    }

    public static boolean markBillPaid(String billId) {
        String sql = "UPDATE MessBills SET status='Paid' WHERE billID=?";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, billId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[BillingController] markBillPaid error: " + e.getMessage());
            return false;
        }
    }

    public static int getBillsGeneratedCount() {
        return new BillingDAO().getTotalBillCount();
    }

    public static int getPendingPaymentsCount() {
        return new BillingDAO().getUnpaidBillCount();
    }

    public static double getTotalRevenue() {
        return new BillingDAO().getTotalRevenue();
    }

    public static double getOutstandingAmount(String studentId) {
        return 0.0;
    }

    public static FinancialStatement generateStatement(String studentId, String month, String year) {
        String name = studentId;
        String sql = "SELECT name FROM Students WHERE studentID = ?";
        try (PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) name = rs.getString("name");
        } catch (SQLException e) {
            System.err.println("[BillingController] generateStatement error: " + e.getMessage());
        }
        double base               = 8000.0;
        double attendanceDeduction = 500.0;
        double leaveDeduction     = 300.0;
        double penalties          = 200.0;
        return new FinancialStatement(name, month, year, base,
                                       attendanceDeduction, leaveDeduction, penalties, "UNPAID");
    }
}