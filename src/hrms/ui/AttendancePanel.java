package hrms.ui;

import hrms.db.DBConnection;
import hrms.util.TableHelper;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.Vector;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

public class AttendancePanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JSpinner dateSpinner;
    private JLabel lblStats;

    public AttendancePanel() {
        initComponents();
        loadEmployees();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        toolbar.setBackground(UITheme.COLOR_PRIMARY_BG);

        JLabel lblDate = new JLabel("Attendance Date: ");
        lblDate.setFont(UITheme.FONT_TITLE);
        
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(UITheme.FONT_BODY);

        JButton btnLoad = new JButton("Load Date");
        btnLoad.setFont(UITheme.FONT_TITLE);
        btnLoad.setFocusPainted(false);

        JButton btnSave = new JButton("Save Attendance");
        btnSave.setBackground(UITheme.COLOR_ACTION_BTN);
        btnSave.setFont(UITheme.FONT_TITLE);
        btnSave.setFocusPainted(false);

        toolbar.add(lblDate);
        toolbar.add(dateSpinner);
        toolbar.add(btnLoad);
        toolbar.add(btnSave);

        // Table
        String[] cols = {"Emp ID", "Employee Name", "Department", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) {
                return column == 3; // Only status is editable
            }
        };
        table = new JTable(tableModel);
        TableHelper.styleTable(table);

        // Status Combo Box Editor
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Present", "Absent", "Leave"});
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(cbStatus));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(UITheme.COLOR_PRIMARY_BG);

        // Stats Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UITheme.COLOR_PRIMARY_BG);
        lblStats = new JLabel("Present: 0 | Absent: 0 | Leave: 0");
        lblStats.setFont(UITheme.FONT_TITLE);
        footer.add(lblStats);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> loadEmployees());
        btnSave.addActionListener(e -> saveAttendance());
        
        // Listen to table changes to update stats dynamically
        tableModel.addTableModelListener(e -> updateStats());
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        // Note: For a real app, you'd load existing attendance for the selected date if it exists,
        // otherwise load all active employees with a default status.
        String query = "SELECT e.Emp_ID, e.Emp_Name, d.Dept_Name " +
                       "FROM Employees e JOIN Departments d ON e.Dept_ID = d.Dept_ID " +
                       "WHERE e.Is_Active = 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("Emp_ID"));
                row.add(rs.getString("Emp_Name"));
                row.add(rs.getString("Dept_Name"));
                row.add("Present"); // Default status
                tableModel.addRow(row);
            }
            updateStats();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load employees for attendance: " + e.getMessage());
        }
    }

    private void updateStats() {
        int present = 0, absent = 0, leave = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String status = (String) tableModel.getValueAt(i, 3);
            if ("Present".equals(status)) present++;
            else if ("Absent".equals(status)) absent++;
            else if ("Leave".equals(status)) leave++;
        }
        lblStats.setText(String.format("Present: %d | Absent: %d | Leave: %d", present, absent, leave));
    }

    private void saveAttendance() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        Date selectedDate = (Date) dateSpinner.getValue();
        java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

        // Stop editing if active so we get the latest value
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }

        try (CallableStatement stmt = conn.prepareCall("{call sp_MarkAttendance(?, ?, ?)}")) {
            conn.setAutoCommit(false); // Batching
            
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                int empId = (int) tableModel.getValueAt(i, 0);
                String status = (String) tableModel.getValueAt(i, 3);
                
                stmt.setInt(1, empId);
                stmt.setDate(2, sqlDate);
                stmt.setString(3, status);
                stmt.addBatch();
            }
            
            stmt.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);
            
            JOptionPane.showMessageDialog(this, "Attendance saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving attendance: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
