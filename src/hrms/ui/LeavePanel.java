package hrms.ui;

import hrms.db.DBConnection;
import hrms.ui.dialogs.ApplyLeaveDialog;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class LeavePanel extends JPanel {
    private JTable requestsTable;
    private DefaultTableModel tableModel;

    public LeavePanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_TITLE);

        // Tab 1: Apply Leave (Employee view sim)
        JPanel pnlApply = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        pnlApply.setBackground(UITheme.COLOR_PRIMARY_BG);
        JButton btnApply = new JButton("Apply for Leave");
        btnApply.setBackground(UITheme.COLOR_ACTION_BTN);
        btnApply.setFont(UITheme.FONT_TITLE);
        btnApply.setFocusPainted(false);
        btnApply.addActionListener(e -> {
            ApplyLeaveDialog dlg = new ApplyLeaveDialog((javax.swing.JFrame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isApplied()) loadRequests();
        });
        pnlApply.add(btnApply);

        // Tab 2: Manage Requests (Manager/HR view)
        JPanel pnlManage = new JPanel(new BorderLayout());
        pnlManage.setBackground(UITheme.COLOR_PRIMARY_BG);

        JPanel manageToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        manageToolbar.setBackground(UITheme.COLOR_PRIMARY_BG);
        
        JButton btnApprove = new JButton("Approve Selected");
        btnApprove.setBackground(UITheme.COLOR_SUCCESS);
        btnApprove.setForeground(java.awt.Color.WHITE);
        btnApprove.setFont(UITheme.FONT_TITLE);
        btnApprove.setFocusPainted(false);

        JButton btnReject = new JButton("Reject Selected");
        btnReject.setBackground(UITheme.COLOR_DELETE_BTN);
        btnReject.setForeground(java.awt.Color.WHITE);
        btnReject.setFont(UITheme.FONT_TITLE);
        btnReject.setFocusPainted(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(UITheme.FONT_TITLE);
        btnRefresh.setFocusPainted(false);

        manageToolbar.add(btnApprove);
        manageToolbar.add(btnReject);
        manageToolbar.add(btnRefresh);

        String[] cols = {"Leave ID", "Employee", "Start Date", "End Date", "Reason", "Status", "Applied On"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        requestsTable = new JTable(tableModel);
        TableHelper.styleTable(requestsTable);
        JScrollPane scrollPane = new JScrollPane(requestsTable);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(UITheme.COLOR_PRIMARY_BG);

        pnlManage.add(manageToolbar, BorderLayout.NORTH);
        pnlManage.add(scrollPane, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadRequests());
        btnApprove.addActionListener(e -> updateStatus("Approved"));
        btnReject.addActionListener(e -> updateStatus("Rejected"));

        tabbedPane.addTab("Apply Leave", pnlApply);
        tabbedPane.addTab("Manage Requests", pnlManage);
        tabbedPane.setForegroundAt(1, java.awt.Color.BLACK);

        add(tabbedPane, BorderLayout.CENTER);
        
        loadRequests();
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        String query = "SELECT l.Leave_ID, e.Emp_Name, l.Start_Date, l.End_Date, l.Reason, l.Status, l.Applied_On " +
                       "FROM Leave_Requests l JOIN Employees e ON l.Emp_ID = e.Emp_ID " +
                       "ORDER BY l.Applied_On DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("Leave_ID"));
                row.add(rs.getString("Emp_Name"));
                row.add(rs.getDate("Start_Date"));
                row.add(rs.getDate("End_Date"));
                row.add(rs.getString("Reason"));
                row.add(rs.getString("Status"));
                row.add(rs.getTimestamp("Applied_On"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load leave requests: " + e.getMessage());
        }
    }

    private void updateStatus(String status) {
        int viewRow = requestsTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a leave request first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int modelRow = requestsTable.convertRowIndexToModel(viewRow);
        int leaveId = (int) tableModel.getValueAt(modelRow, 0);
        String currentStatus = (String) tableModel.getValueAt(modelRow, 5);

        if (!"Pending".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "This request is already " + currentStatus + ".", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try (PreparedStatement pstmt = conn.prepareStatement("UPDATE Leave_Requests SET Status = ? WHERE Leave_ID = ?")) {
            pstmt.setString(1, status);
            pstmt.setInt(2, leaveId);
            pstmt.executeUpdate();
            loadRequests();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update status: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
