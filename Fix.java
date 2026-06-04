import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Fix {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:sqlserver://localhost:1433;databaseName=HRMS;encrypt=true;trustServerCertificate=true;integratedSecurity=false;user=sa;password=samitaj8970@;";
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.execute("DELETE FROM Attendance WHERE Emp_ID IN (SELECT Emp_ID FROM Employees WHERE Email LIKE 'test.regression%');");
            s.execute("DELETE FROM Salaries WHERE Emp_ID IN (SELECT Emp_ID FROM Employees WHERE Email LIKE 'test.regression%');");
            s.execute("UPDATE Departments SET Manager_ID = NULL WHERE Manager_ID IN (SELECT Emp_ID FROM Employees WHERE Email LIKE 'test.regression%');");
            s.execute("DELETE FROM Employees WHERE Email LIKE 'test.regression%';");
            System.out.println("Cleanup done.");
        }
    }
}
