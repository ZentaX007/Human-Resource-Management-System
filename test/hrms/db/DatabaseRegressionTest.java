package hrms.db;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DatabaseRegressionTest {

    private static Connection conn;
    private static int testEmpId = -1;

    @BeforeClass
    public static void setUp() {
        conn = DBConnection.getInstance().getConnection();
        assertNotNull("Database connection should not be null", conn);
    }

    @AfterClass
    public static void tearDown() {
        // Clean up the test employee if it exists
        if (testEmpId != -1 && conn != null) {
            try (Statement stmt = conn.createStatement()) {
                // Hard delete just for test cleanup to not pollute the DB
                stmt.execute("UPDATE Departments SET Manager_ID = NULL WHERE Manager_ID = " + testEmpId);
                stmt.execute("DELETE FROM Attendance WHERE Emp_ID = " + testEmpId);
                stmt.execute("DELETE FROM Salaries WHERE Emp_ID = " + testEmpId);
                stmt.execute("DELETE FROM Employees WHERE Emp_ID = " + testEmpId);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    public void test1_AddEmployee() {
        try (CallableStatement stmt = conn.prepareCall("{call sp_AddEmployee(?, ?, ?, ?, ?, ?)}")) {
            stmt.setString(1, "Test Regression User");
            stmt.setString(2, "test.regression@example.com");
            stmt.setString(3, "555-TEST");
            stmt.setInt(4, 1); // HR Dept
            stmt.setString(5, "QA Tester");
            stmt.registerOutParameter(6, java.sql.Types.INTEGER);
            stmt.execute();

            testEmpId = stmt.getInt(6);
            assertTrue("Emp_ID should be greater than 0", testEmpId > 0);

            // Verify it exists in DB
            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT * FROM Employees WHERE Emp_ID = " + testEmpId)) {
                assertTrue("Employee should be found in DB", rs.next());
                assertEquals("Test Regression User", rs.getString("Emp_Name"));
                assertEquals(1, rs.getInt("Is_Active"));
            }
        } catch (SQLException e) {
            fail("AddEmployee failed: " + e.getMessage());
        }
    }

    @Test
    public void test2_UpdateEmployee() {
        // Depends on test1
        assertTrue("Test Emp ID should be set", testEmpId > 0);
        try (CallableStatement stmt = conn.prepareCall("{call sp_UpdateEmployee(?, ?, ?, ?, ?, ?)}")) {
            stmt.setInt(1, testEmpId);
            stmt.setString(2, "Test Regression Updated");
            stmt.setString(3, "test.regression.updated@example.com");
            stmt.setString(4, "555-UPDT");
            stmt.setInt(5, 2); // Eng Dept
            stmt.setString(6, "QA Lead");
            stmt.execute();

            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT * FROM Employees WHERE Emp_ID = " + testEmpId)) {
                assertTrue(rs.next());
                assertEquals("Test Regression Updated", rs.getString("Emp_Name"));
                assertEquals(2, rs.getInt("Dept_ID"));
            }
        } catch (SQLException e) {
            fail("UpdateEmployee failed: " + e.getMessage());
        }
    }

    @Test
    public void test3_AssignManagerValidation() {
        // Attempt to assign a non-existent employee as manager (e.g. ID 999999)
        try (CallableStatement stmt = conn.prepareCall("{call sp_AssignManager(?, ?)}")) {
            stmt.setInt(1, 1); // Dept 1
            stmt.setInt(2, 999999); // Invalid Emp
            stmt.execute();
            fail("Should have thrown an exception due to invalid manager ID");
        } catch (SQLException e) {
            // Expected! Check if it contains our RAISERROR message
            assertTrue("Exception should contain custom error message. Actual: " + e.getMessage(), 
                       e.getMessage().contains("Cannot assign manager"));
        }
    }

    @Test
    public void test4_MarkAttendanceUpsert() {
        assertTrue("Test Emp ID should be set", testEmpId > 0);
        try (CallableStatement stmt = conn.prepareCall("{call sp_MarkAttendance(?, ?, ?)}")) {
            // Insert first time
            stmt.setInt(1, testEmpId);
            stmt.setDate(2, java.sql.Date.valueOf("2025-01-01"));
            stmt.setString(3, "Present");
            stmt.execute();

            // Insert same date again, should update, not throw Primary Key constraint error
            stmt.setString(3, "Absent");
            stmt.execute();

            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT Status FROM Attendance WHERE Emp_ID = " + testEmpId + " AND Att_Date = '2025-01-01'")) {
                assertTrue(rs.next());
                assertEquals("Absent", rs.getString("Status"));
            }
        } catch (SQLException e) {
            fail("MarkAttendance UPSERT failed: " + e.getMessage());
        }
    }

    @Test
    public void test5_DeleteEmployee() {
        assertTrue("Test Emp ID should be set", testEmpId > 0);
        try (CallableStatement stmt = conn.prepareCall("{call sp_DeleteEmployee(?)}")) {
            stmt.setInt(1, testEmpId);
            stmt.execute();

            try (Statement checkStmt = conn.createStatement();
                 ResultSet rs = checkStmt.executeQuery("SELECT Is_Active FROM Employees WHERE Emp_ID = " + testEmpId)) {
                assertTrue(rs.next());
                assertEquals("Is_Active should be 0", 0, rs.getInt("Is_Active"));
            }
        } catch (SQLException e) {
            fail("DeleteEmployee failed: " + e.getMessage());
        }
    }

    @Test
    public void test6_DeleteManagerFlaw() {
        // We will assign testEmpId as manager of Dept 3, then delete them to expose a flaw.
        try (Statement stmt = conn.createStatement()) {
            // First reactivate
            stmt.execute("UPDATE Employees SET Is_Active = 1 WHERE Emp_ID = " + testEmpId);
            // Assign as manager
            stmt.execute("UPDATE Departments SET Manager_ID = " + testEmpId + " WHERE Dept_ID = 3");
            
            // Now soft delete the employee
            stmt.execute("EXEC sp_DeleteEmployee " + testEmpId);
            
            // Check if they are still the manager!
            try (ResultSet rs = stmt.executeQuery("SELECT Manager_ID FROM Departments WHERE Dept_ID = 3")) {
                if (rs.next()) {
                    int managerId = rs.getInt("Manager_ID");
                    if (!rs.wasNull() && managerId == testEmpId) {
                        fail("FLAW DETECTED: Employee was soft-deleted, but they are still listed as the active Manager of Department 3!");
                    }
                }
            }
        } catch (SQLException e) {
            fail("Flaw test failed: " + e.getMessage());
        }
    }
}
