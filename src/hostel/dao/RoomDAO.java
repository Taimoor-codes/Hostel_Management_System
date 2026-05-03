package hostel.dao;

import hostel.domain.Room;
import hostel.domain.RoomChangeRequest;
import hostel.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    private Connection conn() {
        return DBConnection.getInstance().getConnection();
    }
    
    public List<RoomChangeRequest> getChangeRequestsByStudent(String studentID) {
        List<RoomChangeRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM RoomChangeRequests WHERE studentID=? ORDER BY requestDate DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new RoomChangeRequest(
                    rs.getString("requestID"),
                    rs.getString("studentID"),
                    "",   // preferredBlock not stored separately
                    "",   // roomType not stored separately
                    rs.getString("reason"),
                    rs.getString("status"),
                    rs.getString("requestDate")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getChangeRequestsByStudent error: " + e.getMessage());
        }
        return list;
    }

    /** Get all rooms (for availability check UC-15) */
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM Rooms");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(new Room(
                    rs.getString("roomID"),
                    rs.getString("roomNumber"),
                    rs.getString("block"),
                    rs.getString("floor"),
                    rs.getString("type"),
                    rs.getInt("capacity"),
                    rs.getInt("currentOccupancy"),
                    rs.getString("gender"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getAllRooms error: " + e.getMessage());
        }
        return rooms;
    }

    /** Assign a room to a student — uses a transaction */
    public boolean assignRoom(String allocationID, String studentID, String roomID) {
        String insertSQL = "INSERT INTO RoomAllocations(allocationID,studentID,roomID,allocationDate,status)" +
                           " VALUES(?,?,?,CAST(GETDATE() AS DATE),'Active')";
        String updateSQL = "UPDATE Rooms SET currentOccupancy = currentOccupancy + 1 WHERE roomID=?";
        try {
            conn().setAutoCommit(false);
            try (PreparedStatement ps1 = conn().prepareStatement(insertSQL);
                 PreparedStatement ps2 = conn().prepareStatement(updateSQL)) {
                ps1.setString(1, allocationID);
                ps1.setString(2, studentID);
                ps1.setString(3, roomID);
                ps1.executeUpdate();
                ps2.setString(1, roomID);
                ps2.executeUpdate();
                conn().commit();
                return true;
            } catch (SQLException e) {
                conn().rollback();
                System.err.println("[RoomDAO] assignRoom error: " + e.getMessage());
                return false;
            } finally {
                conn().setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("[RoomDAO] transaction error: " + e.getMessage());
            return false;
        }
    }

    /** Count how many room changes a student has made */
    public int getRoomChangeCount(String studentID) {
        String sql = "SELECT COUNT(*) FROM RoomChangeRequests " +
                     "WHERE studentID=? AND status IN ('Pending','Approved')";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, studentID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[RoomDAO] getRoomChangeCount error: " + e.getMessage());
        }
        return 0;
    }

    /** Insert a room change request */
    public boolean insertRoomChangeRequest(String requestID, String studentID,
            String reason, String preferredRoom) {
String sql = "INSERT INTO RoomChangeRequests" +
"(requestID,studentID,reason,status,requestDate,preferredRoom)" +
" VALUES(?,?,?,'Pending',CAST(GETDATE() AS DATE),?)";
try (PreparedStatement ps = conn().prepareStatement(sql)) {
ps.setString(1, requestID);
ps.setString(2, studentID);
ps.setString(3, reason);
// Only set preferredRoom if it's a valid roomID, otherwise null
if (preferredRoom == null || preferredRoom.trim().isEmpty()) {
ps.setNull(4, java.sql.Types.VARCHAR);
} else {
ps.setString(4, preferredRoom);
}
return ps.executeUpdate() > 0;
} catch (SQLException e) {
System.err.println("[RoomDAO] insertRoomChangeRequest error: " + e.getMessage());
return false;
}
}
}