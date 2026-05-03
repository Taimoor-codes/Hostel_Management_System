package hostel.controllers;

import hostel.dao.UserDAO;
import hostel.domain.User;
import hostel.util.Session;
import java.util.ArrayList;
import java.util.List;

public class AuthController {

    private static class Credential {
        final String username;
        final String password;
        final String role;
        Credential(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }

    private static final List<Credential> DUMMY_USERS = new ArrayList<>();
    static {
        DUMMY_USERS.add(new Credential("student1",  "pass123", "Student"));
        DUMMY_USERS.add(new Credential("manager1",  "pass123", "Hostel Manager"));
        DUMMY_USERS.add(new Credential("mess1",     "pass123", "Mess Supervisor"));
        DUMMY_USERS.add(new Credential("staff1",    "pass123", "Maintenance Staff"));
        DUMMY_USERS.add(new Credential("accounts1", "pass123", "Accounts"));
    }

    public static User authenticate(String username, String password, String role) {
        if (username == null || password == null || role == null) return null;

        for (Credential cred : DUMMY_USERS) {
            if (cred.username.equalsIgnoreCase(username) &&
                cred.password.equals(password) &&
                cred.role.equalsIgnoreCase(role)) {

                // Set session
                Session.login(cred.username, cred.role, cred.username);

                // Set studentID from DB
                new UserDAO().validateLogin(username, password);

                return new User(cred.username, cred.role);
            }
        }
        return null;
    }
}