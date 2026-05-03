package hostel.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton DB Connection Manager.
 * All DAO classes call DBConnection.getInstance().getConnection()
 * GoF Pattern: Singleton
 */
public class DBConnection {

    // ── Connection details ─────────────────────────────────────
	private static final String URL =
		    "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;" +
		    "databaseName=HostelDB;" +
		    "encrypt=false;";
    private static final String USER     = "sa";
    private static final String PASSWORD = "HostelPass123!";  // ← change to your sa password

    // ── Singleton instance ────────────────────────────────────
    private static DBConnection instance = null;
    private Connection connection = null;

    // Private constructor — no one else can create this
    private DBConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DB] Connected to HostelDB successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB ERROR] JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Connection failed: " + e.getMessage());
        }
    }

    // ── Get the single instance ───────────────────────────────
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // ── Get the Connection object ─────────────────────────────
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Reconnect failed: " + e.getMessage());
        }
        return connection;
    }

    // ── Close connection (call at app exit) ───────────────────
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB ERROR] Close failed: " + e.getMessage());
        }
    }
}