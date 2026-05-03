package hostel.controllers;

import hostel.dao.ComplaintDAO;
import hostel.domain.Complaint;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ComplaintController {

    private static final ComplaintDAO dao = new ComplaintDAO();

    public static Complaint submitComplaint(String type, String description, 
                                             String urgency, String roomNumber, 
                                             String studentId) {
        Complaint c = new Complaint(studentId, type, description, urgency, roomNumber);
        String complaintId = "CMP-" + System.currentTimeMillis();
        c.setComplaintId(complaintId);
        c.setStatus("Submitted");
        c.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
        dao.insertComplaint(c);
        System.out.println("New complaint stored: " + c.getComplaintId());
        return c;
    }

    public static List<Complaint> getComplaintsByStudent(String studentId) {
        return dao.getAllComplaints().stream()
                .filter(c -> c.getStudentId().equalsIgnoreCase(studentId))
                .collect(Collectors.toList());
    }

    public static long getActiveComplaintCount(String studentId) {
        return dao.getAllComplaints().stream()
                .filter(c -> c.getStudentId().equalsIgnoreCase(studentId)
                          && !"Resolved".equalsIgnoreCase(c.getStatus()))
                .count();
    }

    public static int getAllPendingCount() {
        return (int) dao.getAllComplaints().stream()
                .filter(c -> !"Resolved".equalsIgnoreCase(c.getStatus()))
                .count();
    }

    public static List<Complaint> getAllComplaints() {
        return dao.getAllComplaints();
    }

    public static boolean assignComplaint(String complaintId, String staffId) {
        return dao.updateStatus(complaintId, "Assigned", staffId);
    }

    public static boolean updateComplaintStatus(String complaintId,
            String newStatus, String note) {
return dao.updateStatusOnly(complaintId, newStatus.trim());
}

    public static List<Complaint> getAssignedComplaints() {
        return dao.getAllComplaints().stream()
                .filter(c -> c.getAssignedStaffId() != null
                          && !c.getAssignedStaffId().trim().isEmpty())
                .collect(Collectors.toList());
    }
    
    
    
}