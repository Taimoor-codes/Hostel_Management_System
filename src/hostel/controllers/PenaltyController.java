package hostel.controllers;

import hostel.dao.PenaltyDAO;
import hostel.domain.Penalty;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PenaltyController {

    private static final PenaltyDAO dao = new PenaltyDAO();
    private static int penaltyCounter = 0;

    public static Penalty imposePenalty(String studentId, String type, double amount, String description, String managerId) {
    	String penaltyId = "PEN-" + System.currentTimeMillis();
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        Penalty penalty = new Penalty(penaltyId, studentId, type, amount, description, managerId, date, "Unpaid");
        dao.insertPenalty(penalty);
        return penalty;
    }

    public static List<Penalty> getPenaltiesByStudent(String studentId) {
        return dao.getPenaltiesByStudent(studentId);
    }
}