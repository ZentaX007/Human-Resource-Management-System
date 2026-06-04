package hrms.ui;

import hrms.db.DBConnection;
import hrms.ui.dialogs.AddEmployeeDialog;
import hrms.ui.dialogs.EditEmployeeDialog;
import hrms.util.TableHelper;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class EmployeePanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtSearch;

    public EmployeePanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        // Top Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(UITheme.COLOR_PRIMARY_BG);

        JButton btnAdd = new JButton("Add Employee");
        btnAdd.setBackground(UITheme.COLOR_ACTION_BTN);
        btnAdd.setFocusPainted(false);
        btnAdd.setFont(UITheme.FONT_TITLE);

        JButton btnEdit = new JButton("Edit");
        btnEdit.setFocusPainted(false);
        btnEdit.setFont(UITheme.FONT_TITLE);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBackground(UITheme.COLOR_DELETE_BTN);
        btnDelete.setForeground(UITheme.TEXT_PRIMARY);
        btnDelete.setFocusPainted(false);
        btnDelete.setFont(UITheme.FONT_TITLE);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFocusPainted(false);
        btnRefresh.setFont(UITheme.FONT_TITLE);

        txtSearch = new JTextField(20);
        txtSearch.setToolTipText("Search...");

        toolbar.add(btnAdd);
        toolbar.add(btnEdit);
        toolbar.add(btnDelete);
        toolbar.add(btnRefresh);
        toolbar.add(new JLabel("  Search:"));
        toolbar.add(txtSearch);

        // Table
        String[] columns = {"ID", "Name", "Email", "Phone", "Department", "Job Title", "Joined", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        TableHelper.styleTable(table);

        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(UITheme.COLOR_PRIMARY_BG);

        add(toolbar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> {
            AddEmployeeDialog dlg = new AddEmployeeDialog((javax.swing.JFrame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isAdded()) loadData();
        });

        btnEdit.addActionListener(e -> editEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnRefresh.addActionListener(e -> loadData());

        // Real-time search filter
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
            private void filter() {
                String text = txtSearch.getText();
                if (text.trim().length() == 0) {
                    rowSorter.setRowFilter(null);
                } else {
                    rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });
    }

    private void loadData() {
        tableModel.setRowCount(0);
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try (CallableStatement stmt = conn.prepareCall("{call sp_GetAllEmployees}");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("Emp_ID"));
                row.add(rs.getString("Emp_Name"));
                row.add(rs.getString("Email"));
                row.add(rs.getString("Phone"));
                row.add(rs.getString("Dept_Name"));
                row.add(rs.getString("Job_Title"));
                row.add(rs.getDate("Joining_Date"));
                row.add(rs.getBoolean("Is_Active") ? "Active" : "Inactive");
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Something went wrong loading employees. Check your DB connection.\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editEmployee() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int empId = (int) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);
        String email = (String) tableModel.getValueAt(modelRow, 2);
        String phone = (String) tableModel.getValueAt(modelRow, 3);
        String dept = (String) tableModel.getValueAt(modelRow, 4);
        String jobTitle = (String) tableModel.getValueAt(modelRow, 5);

        EditEmployeeDialog dlg = new EditEmployeeDialog((javax.swing.JFrame) SwingUtilities.getWindowAncestor(this), empId, name, email, phone, dept, jobTitle);
        dlg.setVisible(true);
        if (dlg.isUpdated()) loadData();
    }

    private void deleteEmployee() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int empId = (int) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = DBConnection.getInstance().getConnection();
            if (conn == null) return;
            try (CallableStatement stmt = conn.prepareCall("{call sp_DeleteEmployee(?)}")) {
                stmt.setInt(1, empId);
                stmt.execute();
                loadData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting employee: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
