package hostel.controllers;

import hostel.dao.LeaveDAO;
import hostel.domain.LeaveRequest;
import hostel.domain.Policy;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * GRASP Controller : handles UC-02 (Request Leave) and UC-12 (Process Leave Decision)
 * GRASP Creator    : creates LeaveRequest objects
 * GRASP Info Expert: delegates to Policy for rule checking
 * GoF Facade       : single entry point for all leave operations
 */
public class LeaveController {

    private final LeaveDAO leaveDAO = new LeaveDAO();

    /** UC-02: Process a student leave request. Returns null on success, error string on failure. */
    public String processLeaveRequest(String studentID, LocalDate startDate,
                                      LocalDate endDate, String reason) {
        if (studentID == null || reason == null || reason.trim().isEmpty())
            return "All fields are required.";
        if (endDate.isBefore(startDate))
            return "End date cannot be before start date.";

        int duration = (int)(endDate.toEpochDay() - startDate.toEpochDay());

        // GRASP Info Expert: Policy checks the limit
        if (duration > Policy.getInstance().getMaxLeaveDays())
            return "Leave duration exceeds maximum allowed " +
                   Policy.getInstance().getMaxLeaveDays() + " days.";

        // GRASP Creator: create the LeaveRequest
        String leaveID = "LR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LeaveRequest lr = new LeaveRequest(leaveID, studentID, startDate, endDate, reason);

        return leaveDAO.insertLeaveRequest(lr) ? null : "Failed to save leave request.";
    }

    /** UC-12: Manager approves a leave request */
    public boolean approveLeave(String leaveID, String decision) {
        return leaveDAO.updateLeaveStatus(leaveID, "Approved", decision);
    }

    /** UC-12: Manager rejects a leave request */
    public boolean rejectLeave(String leaveID, String reason) {
        return leaveDAO.updateLeaveStatus(leaveID, "Rejected", reason);
    }

    /** Get all pending leaves for manager review */
    public List<LeaveRequest> getPendingLeaves() {
        return leaveDAO.getPendingLeaves();
    }

    // -------------------- Static API used by UI (convenience wrappers) --------------------
    public static LeaveRequest submitLeaveRequest(String studentID, String startStr, String endStr,
                                                  String reason, String details, int duration) {
        java.time.LocalDate start = java.time.LocalDate.parse(startStr);
        java.time.LocalDate end = java.time.LocalDate.parse(endStr);
        String leaveID = "LR-" + java.util.UUID.randomUUID().toString().substring(0,8).toUpperCase();
        LeaveRequest lr = new LeaveRequest(leaveID, studentID, start, end, reason);
        lr.setManagerDecision(details);
        boolean ok = new LeaveDAO().insertLeaveRequest(lr);
        return ok ? lr : null;
    }

    public static List<LeaveRequest> getLeavesByStudent(String studentID) {
        return new LeaveDAO().getLeavesByStudent(studentID);
    }

    public static List<LeaveRequest> getAllPendingLeaves() {
        return new LeaveDAO().getAllPendingLeaves();
    }

    public static boolean processLeave(String leaveID, String decision) {
        LeaveDAO dao = new LeaveDAO();
        if ("Approved".equalsIgnoreCase(decision)) return dao.updateLeaveStatus(leaveID, "Approved", "");
        else return dao.updateLeaveStatus(leaveID, "Rejected", "");
    }

    public static long getPendingLeaveCount(String studentID) {
        return new LeaveDAO().getLeavesByStudent(studentID).stream().filter(l -> "Pending".equalsIgnoreCase(l.getStatus())).count();
    }

    public static int getAllPendingCount() {
        return new LeaveDAO().getAllPendingLeaves().size();
    }
}