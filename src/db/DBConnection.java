package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Switched to H2 embedded database in MySQL compatibility mode!
    // This allows the website to run perfectly on ANY computer without needing to install MySQL Server manually.
    // The driver automatically loads the schema.sql and data.sql scripts directly into memory identically to MySQL logic!
    private static final String URL = "jdbc:h2:mem:insurance_db;DB_CLOSE_DELAY=-1;MODE=MySQL";
    private static final String USER = "sa";
    private static final String PASSWORD = ""; 
    private static boolean isInitialized = false;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        if (!isInitialized) {
            isInitialized = true;
            try (java.sql.Statement st = conn.createStatement()) {
                st.execute("RUNSCRIPT FROM 'database/schema.sql'");
                st.execute("RUNSCRIPT FROM 'database/data.sql'");
            }
        }
        return conn;
    }
}
