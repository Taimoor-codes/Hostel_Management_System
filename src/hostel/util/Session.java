package hostel.util;

public class Session {
    private static String currentUserID;
    private static String currentRole;
    private static String currentUsername;
    private static String currentStudentID;

    public static void login(String userID, String role, String username) {
        currentUserID   = userID;
        currentRole     = role;
        currentUsername = username;
    }

    public static void setStudentID(String studentID) {
        currentStudentID = studentID;
    }

    public static String getUserID()    { return currentUserID; }
    public static String getRole()      { return currentRole; }
    public static String getUsername()  { return currentUsername; }
    public static String getStudentID() { return currentStudentID; }

    public static void logout() {
        currentUserID    = null;
        currentRole      = null;
        currentUsername  = null;
        currentStudentID = null;
    }
}