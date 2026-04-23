package hostel.controllers;

import hostel.domain.User;
import java.util.HashMap;
import java.util.Map;

/**
 * Authentication controller with a hardcoded dummy user list.
 * The implementation is deliberately simple and modular so it can be
 * replaced with a DB-backed DAO later with minimal UI changes.
 */
public class AuthController {

	private static final Map<String, Credential> DUMMY_USERS = new HashMap<>();

	static {
		// username -> (password, role)
		DUMMY_USERS.put("student1", new Credential("pass123", "Student"));
		DUMMY_USERS.put("manager1", new Credential("pass123", "Hostel Manager"));
		DUMMY_USERS.put("mess1", new Credential("pass123", "Mess Supervisor"));
		DUMMY_USERS.put("staff1", new Credential("pass123", "Maintenance Staff"));
		DUMMY_USERS.put("accounts1", new Credential("pass123", "Accounts"));
	}

	/**
	 * Authenticate against the dummy user store.
	 * @return a User object when credentials match, otherwise null
	 */
	public static User authenticate(String username, String password, String role) {
		if (username == null || password == null || role == null) return null;
		Credential cred = DUMMY_USERS.get(username);
		if (cred != null && cred.password.equals(password) && cred.role.equals(role)) {
			return new User(username, role);
		}
		return null;
	}

	private static class Credential {
		final String password;
		final String role;

		Credential(String password, String role) {
			this.password = password;
			this.role = role;
		}
	}
}
