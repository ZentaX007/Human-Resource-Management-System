package hrms.ui;

import hrms.db.DBConnection;
import hrms.ui.dialogs.AssignManagerDialog;
import hrms.util.TableHelper;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class DepartmentPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;

    public DepartmentPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(UITheme.COLOR_PRIMARY_BG);

        JButton btnAdd = new JButton("Add Dept");
        btnAdd.setFont(UITheme.FONT_TITLE);
        btnAdd.setFocusPainted(false);

        JButton btnAssign = new JButton("Assign Manager");
        btnAssign.setBackground(UITheme.COLOR_ACTION_BTN);
        btnAssign.setFont(UITheme.FONT_TITLE);
        btnAssign.setFocusPainted(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(UITheme.FONT_TITLE);
        btnRefresh.setFocusPainted(false);

        toolbar.add(btnAdd);
        toolbar.add(btnAssign);
        toolbar.add(btnRefresh);

        // Table
        String[] columns = {"Dept ID", "Department Name", "Manager Name"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        TableHelper.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(UITheme.COLOR_PRIMARY_BG);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> {
            String deptName = JOptionPane.showInputDialog(this, "Enter new Department Name:");
            if (deptName != null && !deptName.trim().isEmpty()) {
                addDepartment(deptName.trim());
            }
        });

        btnAssign.addActionListener(e -> {
            AssignManagerDialog dlg = new AssignManagerDialog((javax.swing.JFrame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isAssigned()) loadData();
        });

        btnRefresh.addActionListener(e -> loadData());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        String query = "SELECT d.Dept_ID, d.Dept_Name, e.Emp_Name AS Manager_Name " +
                       "FROM Departments d " +
                       "LEFT JOIN Employees e ON d.Manager_ID = e.Emp_ID";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("Dept_ID"));
                row.add(rs.getString("Dept_Name"));
                String mgr = rs.getString("Manager_Name");
                row.add(mgr == null ? "None" : mgr);
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load departments: " + e.getMessage());
        }
    }

    private void addDepartment(String name) {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;
        try (PreparedStatement pstmt = conn.prepareStatement("INSERT INTO Departments (Dept_Name) VALUES (?)")) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding department: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
