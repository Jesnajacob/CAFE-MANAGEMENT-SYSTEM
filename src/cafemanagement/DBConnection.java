package cafemanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java — Oracle JDBC connection factory.
 * Returns a NEW connection each call (no singleton).
 * This is safer with transactions and autoCommit changes.
 *
 * CONFIGURE THESE 5 VALUES TO MATCH YOUR ORACLE SETUP:
 */
public class DBConnection {

    private static final String HOST    = "localhost";
    private static final String PORT    = "1521";
    private static final String SID     = "XE";
    private static final String DB_USER = "C##JESNA";   // your Oracle username
    private static final String DB_PASS = "jesna";       // your Oracle password

    private static final String URL =
        "jdbc:oracle:thin:@" + HOST + ":" + PORT + ":" + SID;

    static {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            System.out.println("[DB] Oracle JDBC Driver loaded.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] ERROR: ojdbc8.jar not found in Libraries! " + e.getMessage());
        }
    }

    /**
     * Returns a FRESH connection every time.
     * Caller is responsible for closing it (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, DB_USER, DB_PASS);
        System.out.println("[DB] New connection opened.");
        return conn;
    }
}
