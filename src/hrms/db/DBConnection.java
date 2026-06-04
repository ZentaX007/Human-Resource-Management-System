package hrms.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager for SQL Server.
 */
public class DBConnection {
    private static DBConnection instance;
    private Connection connection;
    
    // Connection string for SQL Server 2022
    // Integrated Security = false means using SQL Server auth.
    // If you use Windows Auth, change integratedSecurity=true and remove user/password.
    private final String url = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=HRMS;"
            + "encrypt=true;"
            + "trustServerCertificate=true;"
            + "integratedSecurity=false;"
            + "user=sa;"
            + "password=samitaj8970@;"; // User must configure this
            
    private DBConnection() {
        connect();
    }
    
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }
    
    private void connect() {
        try {
            // Load driver just in case
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(url);
            System.out.println("Database connected successfully.");
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            connection = null;
        }
    }
    
    public Connection getConnection() {
        if (!isConnected()) {
            System.out.println("Connection lost. Reconnecting...");
            connect();
        }
        return connection;
    }
    
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    public void reconnect() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException e) { /* ignored */ }
        }
        connect();
    }
}
