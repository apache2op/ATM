package prog.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections to MySQL.
 *
 * Settings come from src/main/resources/db.properties.
 * System properties or environment variables ATM_DB_URL, ATM_DB_USER and ATM_DB_PASSWORD
 * override the file (system properties are also used by the integration tests to point
 * at a separate test database).
 */
public final class DBConnection {

    private static final Properties PROPS = new Properties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            System.err.println("MySQL JDBC driver not found: " + ex.getMessage());
        }
        try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException ex) {
            System.err.println("Could not read db.properties: " + ex.getMessage());
        }
    }

    private DBConnection() {
        // utility class - never created
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("ATM_DB_URL", "db.url",
                "jdbc:mysql://localhost:3306/bankmanagementsystem?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = setting("ATM_DB_USER", "db.user", "root");
        String password = setting("ATM_DB_PASSWORD", "db.password", "root");
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String key, String propName, String defaultValue) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.trim().isEmpty()) {
            return systemValue.trim();
        }
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.trim().isEmpty()) {
            return envValue.trim();
        }
        return PROPS.getProperty(propName, defaultValue).trim();
    }
}
