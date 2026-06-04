# 🏢 Human Resource Management System (HRMS)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL_Server_2022-CC2927?style=for-the-badge&logo=microsoft-sql-server&logoColor=white)
![NetBeans](https://img.shields.io/badge/Apache_NetBeans-1B6AC6?style=for-the-badge&logo=apache-netbeans&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit4-25A162?style=for-the-badge&logo=junit5&logoColor=white)

A robust, enterprise-grade desktop application designed for managing employee data, departmental structures, salaries, daily attendance, and leave requests. It features a modern, hand-crafted user interface, completely stepping away from the standard, rigid desktop looks by utilizing custom padding, palettes, and typography.

---

## 🏗️ Architecture & Technology Stack

The application is structured logically to separate UI, business logic, and database access:
* **Language**: Java (JDK 11+)
* **GUI Framework**: Java Swing (Hand-coded `GroupLayout` for organic, asymmetric designs)
* **Database**: Microsoft SQL Server 2022 (Connected via `mssql-jdbc`)
* **Architecture**: JDBC Singleton, Stored Procedures for core business logic, UI-DB separation.
* **Testing**: JUnit 4 (Automated database regression testing to ensure referential integrity).
* **Build System**: Apache Ant (Native NetBeans Project)

### Package Structure
1. **`hrms.Main`**: The entry point. It standardizes the `Segoe UI` fonts and launches the `LoginFrame`.
2. **`hrms.db.DBConnection`**: A singleton class managing the JDBC connection to SQL Server. It handles connecting, reconnecting, and connection state checks.
3. **`hrms.ui`**: Contains all the main views (Panels and Frames). We use a `CardLayout` in the `MainFrame` to seamlessly switch between modules.
4. **`hrms.ui.dialogs`**: Contains all popup modules (`JDialog`s) like `AddEmployeeDialog` or `AssignManagerDialog`. This keeps our main UI code clean and modular.
5. **`hrms.util`**: Contains utilities like `UITheme` (defining the corporate color palette and padding) and `TableHelper` (applying consistent, beautiful styles to all grids).

---

## 🧩 Core Modules & Walkthrough

### 📊 Dashboard (ReportsPanel)
The Dashboard provides a high-level overview of HR statistics.
- **KPI Cards**: Displays Total Active Employees and Average Salary using custom, rounded UI cards.
- **Department Statistics**: A data table showing employee counts and average salaries grouped by department.

### 👥 Employees (EmployeePanel)
The core employee management interface.
- **CRUD Operations**: Add, Edit, and soft-Delete employees.
- **Search**: Features real-time filtering via `TableRowSorter`.
- **Validation**: Ensures all critical fields are populated before saving to the database.

### 🏢 Departments (DepartmentPanel)
Manages the organizational structure.
- **Department Creation**: Quickly add new departments.
- **Manager Assignment**: Uses `sp_AssignManager` stored procedure. It strictly validates that only **existing, active employees** can be assigned as managers.

### 💰 Salaries (SalaryPanel)
Handles employee compensation and reporting.
- **Add Record**: Attach basic salaries and bonuses to specific employees with effective dates.
- **Reporting**: Computes Total Salary and provides an `Export Report` feature which writes the current view to a cleanly formatted `.txt` file on disk.

### 📅 Attendance (AttendancePanel)
Tracks daily employee presence.
- **Batch Processing**: Displays all active employees for a selected date. 
- **Bulk Save**: Users can mark individuals as Present/Absent/Leave and commit the entire batch to the database at once using JDBC batch execution.

### ✈️ Leave Requests (LeavePanel)
Manages employee time-off requests.
- **Apply for Leave**: Allows input of date ranges and reasons.
- **Manager Review**: Allows HR or Managers to quickly `Approve` or `Reject` pending requests.

---

## 🗄️ Database Design & Security

The database (`HRMS_DB`) relies heavily on relational integrity and stored procedures. All core business logic and validations are enforced at the database level using Stored Procedures. This abstracts business logic away from the Java code, improving security and performance.

### Key Rules Enforced
* **Soft Deletes**: Deleting an employee doesn't drop the row; it sets `Is_Active = 0`. This ensures historical attendance and salary records remain intact.
* **Data Integrity**: Uses triggers and `RAISERROR` in procedures like `sp_AssignManager` to prevent invalid states.

---

## 🧪 Regression Testing

To ensure rock-solid data integrity, we integrated **JUnit 4** into the project.
- A comprehensive suite (`DatabaseRegressionTest.java`) systematically tests our stored procedures directly mimicking UI behaviors.
- **Flaw Discovered & Fixed**: The regression suite uncovered a hidden edge case where soft-deleting an employee who was currently a Department Manager left the department with an inactive "ghost" manager. This broke referential integrity.
- **The Fix**: We updated `sp_DeleteEmployee` so it now actively strips the employee of any managerial titles (`UPDATE Departments SET Manager_ID = NULL`) before applying the soft delete. All 6 regression tests now pass seamlessly!

---

## 🚀 Setup & Installation

### 1. Database Setup
1. Open SQL Server Management Studio (SSMS).
2. Execute the `sql/hrms_setup.sql` script to automatically create the `HRMS` database, tables, stored procedures, and seed data.

### 2. Configure JDBC Connection
Ensure the JDBC connection string matches your local SQL Server instance. Open `src/hrms/db/DBConnection.java` and modify the credentials:
```java
private final String url = "jdbc:sqlserver://localhost:1433;"
        + "databaseName=HRMS;"
        + "encrypt=true;"
        + "trustServerCertificate=true;"
        + "integratedSecurity=false;" // set to true if using Windows Auth
        + "user=sa;"
        + "password=YourPassword123!;";
```

### 3. Add Dependencies
Ensure the SQL Server JDBC driver, `junit-4.13.2.jar`, and `hamcrest-core-1.3.jar` are inside the `lib/` directory.

### 4. Build and Run
Open the project in **Apache NetBeans**. The `build.xml` will automatically resolve the `lib/` dependencies. Click **Run**.

> **Demo Login Credentials**
> Username: `admin`
> Password: `admin123`

---
*Built with ❤️ using Java Swing.*
