package sms;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/student_management_db";
    private static final String DEFAULT_USER = "root";

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
        } catch (IOException ignored) {
            // Use defaults if db.properties is not present
        }

        String url = props.getProperty("db.url", DEFAULT_URL).trim();
        String user = props.getProperty("db.user", DEFAULT_USER).trim();
        String password = props.getProperty("db.password", "").trim();

        return DriverManager.getConnection(url, user, password);
    }
}
