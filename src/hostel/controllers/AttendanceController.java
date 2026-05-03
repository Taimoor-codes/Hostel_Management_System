package hostel.controllers;

import hostel.dao.AttendanceDAO;
import hostel.domain.MealAttendance;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AttendanceController {

    private static final AttendanceDAO dao = new AttendanceDAO();
    private static final List<MealAttendance> attendanceRecords = new ArrayList<>();

    public static void recordAttendance(String date, String mealType, List<String> presentStudentIds) {
        for (String studentId : presentStudentIds) {
            MealAttendance record = new MealAttendance(date, mealType, studentId);
            attendanceRecords.add(record);
            dao.insertAttendance(record);
        }
    }

    public static List<MealAttendance> getAttendanceRecords() {
        return dao.getAllAttendance();
    }

    public static int getTodayAttendanceCount() {
        String today = LocalDate.now().toString();
        Set<String> uniqueStudents = dao.getAllAttendance().stream()
                .filter(r -> today.equals(r.getDate()))
                .map(MealAttendance::getStudentId)
                .collect(Collectors.toSet());
        return uniqueStudents.size();
    }

    public static int getActiveStudentsCount() {
        Set<String> uniqueStudents = new HashSet<>();
        for (MealAttendance record : dao.getAllAttendance()) {
            uniqueStudents.add(record.getStudentId());
        }
        return uniqueStudents.size();
    }

    public static int getAttendanceDaysCountThisMonth() {
        String monthPrefix = LocalDate.now().withDayOfMonth(1).toString().substring(0, 7);
        return (int) dao.getAllAttendance().stream()
                .filter(r -> r.getDate().startsWith(monthPrefix))
                .map(MealAttendance::getDate)
                .distinct()
                .count();
    }
}