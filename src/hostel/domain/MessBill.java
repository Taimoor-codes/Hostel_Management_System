package hostel.domain;

public class MessBill {
    private String billId;
    private String studentId;
    private String studentName;
    private String billingMonth;
    private double baseCharges;
    private double leaveDeductions;
    private double penalties;
    private double total;
    private String status;

    public MessBill(String billId, String studentId, String billingMonth,
                    double baseCharges, double leaveDeductions, double penalties) {
        this.billId          = billId;
        this.studentId       = studentId;
        this.billingMonth    = billingMonth;
        this.baseCharges     = baseCharges;
        this.leaveDeductions = leaveDeductions;
        this.penalties       = penalties;
        this.total           = baseCharges - leaveDeductions + penalties;
        this.status          = "Unpaid";
    }

    // Primary getters (used by UI)
    public String getBillId()          { return billId; }
    public String getStudentId()       { return studentId; }
    public String getStudentName()     { return studentName; }
    public String getBillingMonth()    { return billingMonth; }
    public double getBaseCharges()     { return baseCharges; }
    public double getLeaveDeductions() { return leaveDeductions; }
    public double getPenalties()       { return penalties; }
    public double getTotal()           { return total; }
    public String getStatus()          { return status; }
    public void   setStatus(String s)  { this.status = s; }
    public void   setStudentName(String n) { this.studentName = n; }

    // Aliases used by BillingDAO
    public String getBillID()           { return billId; }
    public String getStudentID()        { return studentId; }
    public double getTotalAmount()      { return total; }
    public double getAttendanceCharges(){ return baseCharges; }
    public double getLeaveAdjustment()  { return leaveDeductions; }
    public double getPenaltyAmount()    { return penalties; }
}