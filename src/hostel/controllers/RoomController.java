package hostel.controllers;

import hostel.dao.RoomDAO;
import hostel.domain.Policy;
import hostel.domain.Room;
import hostel.domain.RoomAllocation;
import hostel.domain.RoomChangeRequest;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class RoomController {

    private final RoomDAO roomDAO = new RoomDAO();

    // UC-15: Get all rooms
    public static List<Room> getAvailableRooms() {
        return new RoomDAO().getAllRooms();
    }

    // UC-04: Allocate room — called by AllocateRoomView
    public static RoomAllocation allocateRoom(String studentID, String roomID) {
        String allocationID = "ALLOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        boolean success = new RoomDAO().assignRoom(allocationID, studentID, roomID);
        if (!success) return null;
        return new RoomAllocation(allocationID, studentID, roomID, 
                                  java.time.LocalDate.now().toString());
    }

    // UC-06: Submit room change — called by RoomChangeRequestView with 4 params
    public static void submitRoomChangeRequest(String studentID, String block,
                                                String type, String reason) {
        int changeCount = new RoomDAO().getRoomChangeCount(studentID);
        if (changeCount >= Policy.getInstance().getMaxRoomChanges()) {
            throw new RuntimeException("You have exceeded the maximum " +
                    Policy.getInstance().getMaxRoomChanges() + " room change requests.");
        }
        String requestID = "RC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        // Combine block and type into reason prefix, preferredRoom is null
        String fullReason = "[Block: " + block + ", Type: " + type + "] " + reason;
        new RoomDAO().insertRoomChangeRequest(requestID, studentID, fullReason, null);
    }

    // Called by RoomChangeRequestView.loadRequestData()
    public static List<RoomChangeRequest> getRoomChangesByStudent(String studentID) {
        return new RoomDAO().getChangeRequestsByStudent(studentID);
    }

    // Called by RoomChangeRequestView to show usage count
    public static long getUsedRequestCount(String studentID) {
        return new RoomDAO().getRoomChangeCount(studentID);
    }
}