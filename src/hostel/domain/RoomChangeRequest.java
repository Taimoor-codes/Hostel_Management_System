package hostel.domain;

public class RoomChangeRequest {
    private String requestId;
    private String studentID;
    private String preferredBlock;
    private String roomType;
    private String reason;
    private String status;
    private String requestDate;

    public RoomChangeRequest(String requestId, String studentID, String preferredBlock,
                              String roomType, String reason, String status, String requestDate) {
        this.requestId      = requestId;
        this.studentID      = studentID;
        this.preferredBlock = preferredBlock;
        this.roomType       = roomType;
        this.reason         = reason;
        this.status         = status;
        this.requestDate    = requestDate;
    }

    public String getRequestId()      { return requestId; }
    public String getStudentID()      { return studentID; }
    public String getPreferredBlock() { return preferredBlock; }
    public String getRoomType()       { return roomType; }
    public String getReason()         { return reason; }
    public String getStatus()         { return status; }
    public String getRequestDate()    { return requestDate; }
}