package hostel.domain;

import java.time.LocalDate;

public class LeaveRequest {
    private String    leaveID;
    private String    studentID;
    private LocalDate startDate;
    private LocalDate endDate;
    private String    reason;
    private String    status;   // Pending / Approved / Rejected
    private int       duration;
    private String    managerDecision;

    public LeaveRequest(String leaveID, String studentID,
                        LocalDate startDate, LocalDate endDate,
                        String reason) {
        this.leaveID   = leaveID;
        this.studentID = studentID;
        this.startDate = startDate;
        this.endDate   = endDate;
        this.reason    = reason;
        this.status    = "Pending";
        this.duration  = (int)(endDate.toEpochDay() - startDate.toEpochDay());
    }

    public void updateStatus(String newStatus) { this.status = newStatus; }

    // Original getters (some code may rely on these exact names)
    public String    getLeaveID()         { return leaveID; }
    public String    getStudentID()       { return studentID; }
    public LocalDate getStartDate()       { return startDate; }
    public LocalDate getEndDate()         { return endDate; }
    public String    getReason()          { return reason; }
    public String    getStatus()          { return status; }
    public int       getDuration()        { return duration; }
    public String    getManagerDecision() { return managerDecision; }
    public void      setManagerDecision(String d) { this.managerDecision = d; }

    // UI-friendly aliases expected by views (camel-case Id)
    public String getLeaveId() { return leaveID; }
    public String getStudentId() { return studentID; }
    // String representations for table display
    public String getStartDateStr() { return startDate == null ? "" : startDate.toString(); }
    public String getEndDateStr() { return endDate == null ? "" : endDate.toString(); }
}