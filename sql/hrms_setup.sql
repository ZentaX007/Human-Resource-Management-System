CREATE DATABASE HRMS;

USE HRMS;
-- DEPARTMENTS TABLE
CREATE TABLE Departments (
    Dept_ID    INT IDENTITY(1,1) PRIMARY KEY,
    Dept_Name  NVARCHAR(100) NOT NULL UNIQUE,
    Manager_ID INT NULL  -- FK to Employees, set after employees inserted
);

-- EMPLOYEES TABLE
CREATE TABLE Employees (
    Emp_ID       INT IDENTITY(1001,1) PRIMARY KEY,
    Emp_Name     NVARCHAR(150) NOT NULL,
    Email        NVARCHAR(200) UNIQUE,
    Phone        NVARCHAR(20),
    Dept_ID      INT NOT NULL REFERENCES Departments(Dept_ID),
    Job_Title    NVARCHAR(100),
    Joining_Date DATE NOT NULL DEFAULT GETDATE(),
    Is_Active    BIT NOT NULL DEFAULT 1
);

-- After Departments + Employees both exist, add the FK:
ALTER TABLE Departments
    ADD CONSTRAINT FK_Dept_Manager
    FOREIGN KEY (Manager_ID) REFERENCES Employees(Emp_ID);

-- SALARIES TABLE
CREATE TABLE Salaries (
    Salary_ID    INT IDENTITY(1,1) PRIMARY KEY,
    Emp_ID       INT NOT NULL REFERENCES Employees(Emp_ID),
    Basic_Salary DECIMAL(12,2) NOT NULL,
    Bonus        DECIMAL(12,2) DEFAULT 0,
    Effective_Date DATE NOT NULL DEFAULT GETDATE()
);

-- ATTENDANCE TABLE
CREATE TABLE Attendance (
    Att_ID  INT IDENTITY(1,1) PRIMARY KEY,
    Emp_ID  INT NOT NULL REFERENCES Employees(Emp_ID),
    Att_Date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    Status  NVARCHAR(10) NOT NULL CHECK (Status IN ('Present','Absent','Leave')),
    CONSTRAINT UQ_Emp_Date UNIQUE (Emp_ID, Att_Date)
);

-- LEAVE_REQUESTS TABLE
CREATE TABLE Leave_Requests (
    Leave_ID    INT IDENTITY(1,1) PRIMARY KEY,
    Emp_ID      INT NOT NULL REFERENCES Employees(Emp_ID),
    Start_Date  DATE NOT NULL,
    End_Date    DATE NOT NULL,
    Reason      NVARCHAR(300),
    Status      NVARCHAR(20) NOT NULL DEFAULT 'Pending'
        CHECK (Status IN ('Pending','Approved','Rejected')),
    Applied_On  DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- RULE: Only an existing Employee can be assigned as Manager.
-- If the given Manager_ID does not exist in Employees, raise an error.
CREATE OR ALTER PROCEDURE sp_AssignManager
    @Dept_ID    INT,
    @Manager_ID INT
AS
BEGIN
    SET NOCOUNT ON;

    -- Check that the proposed manager actually exists as an Employee
    IF NOT EXISTS (SELECT 1 FROM Employees WHERE Emp_ID = @Manager_ID AND Is_Active = 1)
    BEGIN
        RAISERROR('Cannot assign manager: Employee ID %d does not exist or is inactive.', 16, 1, @Manager_ID);
        RETURN;
    END

    -- Assign
    UPDATE Departments
    SET Manager_ID = @Manager_ID
    WHERE Dept_ID = @Dept_ID;

    PRINT 'Manager assigned successfully.';
END;
GO

-- Add Employee SP
CREATE OR ALTER PROCEDURE sp_AddEmployee
    @Emp_Name NVARCHAR(150),
    @Email NVARCHAR(200),
    @Phone NVARCHAR(20),
    @Dept_ID INT,
    @Job_Title NVARCHAR(100),
    @Emp_ID INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO Employees (Emp_Name, Email, Phone, Dept_ID, Job_Title, Joining_Date, Is_Active)
    VALUES (@Emp_Name, @Email, @Phone, @Dept_ID, @Job_Title, GETDATE(), 1);
    
    SET @Emp_ID = SCOPE_IDENTITY();
END;
GO

-- Update Employee SP
CREATE OR ALTER PROCEDURE sp_UpdateEmployee
    @Emp_ID INT,
    @Emp_Name NVARCHAR(150),
    @Email NVARCHAR(200),
    @Phone NVARCHAR(20),
    @Dept_ID INT,
    @Job_Title NVARCHAR(100)
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE Employees
    SET Emp_Name = @Emp_Name, Email = @Email, Phone = @Phone, Dept_ID = @Dept_ID, Job_Title = @Job_Title
    WHERE Emp_ID = @Emp_ID;
END;
GO

-- Delete Employee SP (Soft Delete)
CREATE OR ALTER PROCEDURE sp_DeleteEmployee
    @Emp_ID INT
AS
BEGIN
    SET NOCOUNT ON;
    
    -- FLAW FIX: If this employee is a manager, remove them from that role
    UPDATE Departments
    SET Manager_ID = NULL
    WHERE Manager_ID = @Emp_ID;

    UPDATE Employees
    SET Is_Active = 0
    WHERE Emp_ID = @Emp_ID;
END;
GO

-- Get All Employees SP
CREATE OR ALTER PROCEDURE sp_GetAllEmployees
AS
BEGIN
    SET NOCOUNT ON;
    SELECT e.Emp_ID, e.Emp_Name, e.Email, e.Phone, d.Dept_Name, e.Job_Title, e.Joining_Date, e.Is_Active 
    FROM Employees e
    JOIN Departments d ON e.Dept_ID = d.Dept_ID
    WHERE e.Is_Active = 1;
END;
GO

-- Add Salary SP
CREATE OR ALTER PROCEDURE sp_AddSalary
    @Emp_ID INT,
    @Basic_Salary DECIMAL(12,2),
    @Bonus DECIMAL(12,2),
    @Effective_Date DATE
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO Salaries (Emp_ID, Basic_Salary, Bonus, Effective_Date)
    VALUES (@Emp_ID, @Basic_Salary, @Bonus, @Effective_Date);
END;
GO

-- Get Salary Report SP
CREATE OR ALTER PROCEDURE sp_GetSalaryReport
AS
BEGIN
    SET NOCOUNT ON;
    SELECT e.Emp_Name, d.Dept_Name, s.Basic_Salary, s.Bonus, (s.Basic_Salary + s.Bonus) AS Total_Salary
    FROM Salaries s
    JOIN Employees e ON s.Emp_ID = e.Emp_ID
    JOIN Departments d ON e.Dept_ID = d.Dept_ID;
END;
GO

-- Mark Attendance SP
CREATE OR ALTER PROCEDURE sp_MarkAttendance
    @Emp_ID INT,
    @Att_Date DATE,
    @Status NVARCHAR(10)
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM Attendance WHERE Emp_ID = @Emp_ID AND Att_Date = @Att_Date)
    BEGIN
        UPDATE Attendance
        SET Status = @Status
        WHERE Emp_ID = @Emp_ID AND Att_Date = @Att_Date;
    END
    ELSE
    BEGIN
        INSERT INTO Attendance (Emp_ID, Att_Date, Status)
        VALUES (@Emp_ID, @Att_Date, @Status);
    END
END;
GO

-- Get Dept Stats SP
CREATE OR ALTER PROCEDURE sp_GetDeptStats
AS
BEGIN
    SET NOCOUNT ON;
    SELECT d.Dept_Name, 
           COUNT(e.Emp_ID) AS Employee_Count, 
           COALESCE(AVG(s.Basic_Salary), 0) AS Avg_Salary
    FROM Departments d
    LEFT JOIN Employees e ON d.Dept_ID = e.Dept_ID AND e.Is_Active = 1
    LEFT JOIN Salaries s ON e.Emp_ID = s.Emp_ID
    GROUP BY d.Dept_Name;
END;
GO

-- SEED DATA
INSERT INTO Departments (Dept_Name) VALUES ('Human Resources'), ('Engineering'), ('Sales'), ('Marketing');

INSERT INTO Employees (Emp_Name, Email, Phone, Dept_ID, Job_Title, Joining_Date, Is_Active)
VALUES 
('Alice Smith', 'alice.smith@example.com', '555-0101', 1, 'HR Manager', GETDATE(), 1),
('Bob Jones', 'bob.jones@example.com', '555-0102', 2, 'Senior Developer', GETDATE(), 1),
('Charlie Brown', 'charlie.brown@example.com', '555-0103', 2, 'Software Engineer', GETDATE(), 1),
('Diana Prince', 'diana.prince@example.com', '555-0104', 3, 'Sales Lead', GETDATE(), 1),
('Evan Wright', 'evan.wright@example.com', '555-0105', 4, 'Marketing Specialist', GETDATE(), 1);

-- Set Managers (Alice is HR Manager, Bob is Engineering Manager)
UPDATE Departments SET Manager_ID = 1001 WHERE Dept_ID = 1;
UPDATE Departments SET Manager_ID = 1002 WHERE Dept_ID = 2;

-- Seed Salaries
INSERT INTO Salaries (Emp_ID, Basic_Salary, Bonus, Effective_Date)
VALUES 
(1001, 85000.00, 5000.00, GETDATE()),
(1002, 110000.00, 10000.00, GETDATE()),
(1003, 90000.00, 5000.00, GETDATE()),
(1004, 75000.00, 15000.00, GETDATE()),
(1005, 65000.00, 2000.00, GETDATE());

-- Seed Attendance
INSERT INTO Attendance (Emp_ID, Att_Date, Status)
VALUES 
(1001, CAST(GETDATE() AS DATE), 'Present'),
(1002, CAST(GETDATE() AS DATE), 'Present'),
(1003, CAST(GETDATE() AS DATE), 'Leave'),
(1004, CAST(GETDATE() AS DATE), 'Absent'),
(1005, CAST(GETDATE() AS DATE), 'Present');
GO
