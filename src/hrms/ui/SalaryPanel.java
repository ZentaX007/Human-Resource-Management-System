package hrms.ui;

import hrms.db.DBConnection;
import hrms.ui.dialogs.AddSalaryDialog;
import hrms.util.TableHelper;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SalaryPanel extends JPanel {
    private JTable reportTable;
    private DefaultTableModel tableModel;

    public SalaryPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_TITLE);

        // Tab 1: Actions (Add Salary)
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        pnlActions.setBackground(UITheme.COLOR_PRIMARY_BG);
        JButton btnAdd = new JButton("Add Salary Record");
        btnAdd.setBackground(UITheme.COLOR_ACTION_BTN);
        btnAdd.setFont(UITheme.FONT_TITLE);
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(e -> {
            AddSalaryDialog dlg = new AddSalaryDialog((javax.swing.JFrame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isAdded()) loadReport();
        });
        pnlActions.add(btnAdd);

        // Tab 2: Report
        JPanel pnlReport = new JPanel(new BorderLayout());
        pnlReport.setBackground(UITheme.COLOR_PRIMARY_BG);

        JPanel reportToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        reportToolbar.setBackground(UITheme.COLOR_PRIMARY_BG);
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(UITheme.FONT_TITLE);
        btnRefresh.setFocusPainted(false);
        JButton btnExport = new JButton("Export Report");
        btnExport.setFont(UITheme.FONT_TITLE);
        btnExport.setFocusPainted(false);

        reportToolbar.add(btnRefresh);
        reportToolbar.add(btnExport);

        String[] cols = {"Employee Name", "Department", "Basic Salary", "Bonus", "Total Salary"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        reportTable = new JTable(tableModel);
        TableHelper.styleTable(reportTable);
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(UITheme.COLOR_PRIMARY_BG);

        pnlReport.add(reportToolbar, BorderLayout.NORTH);
        pnlReport.add(scrollPane, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadReport());
        btnExport.addActionListener(e -> exportReport());

        tabbedPane.addTab("Salary Actions", pnlActions);
        tabbedPane.addTab("Salary Report", pnlReport);

        add(tabbedPane, BorderLayout.CENTER);

        // Initial load
        loadReport();
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try (CallableStatement stmt = conn.prepareCall("{call sp_GetSalaryReport}");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("Emp_Name"));
                row.add(rs.getString("Dept_Name"));
                row.add(rs.getBigDecimal("Basic_Salary"));
                row.add(rs.getBigDecimal("Bonus"));
                row.add(rs.getBigDecimal("Total_Salary"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load salary report: " + e.getMessage());
        }
    }

    private void exportReport() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No data to export.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String fileName = "salary_report_" + dateStr + ".txt";
        File file = new File(fileName);

        try (FileWriter fw = new FileWriter(file)) {
            fw.write("HRMS SALARY REPORT\n");
            fw.write("Generated on: " + new Date().toString() + "\n");
            fw.write("--------------------------------------------------------------------------------\n");
            fw.write(String.format("%-25s %-20s %-12s %-10s %-12s\n", "Employee Name", "Department", "Basic", "Bonus", "Total"));
            fw.write("--------------------------------------------------------------------------------\n");

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                fw.write(String.format("%-25s %-20s %-12s %-10s %-12s\n",
                        tableModel.getValueAt(i, 0),
                        tableModel.getValueAt(i, 1),
                        tableModel.getValueAt(i, 2),
                        tableModel.getValueAt(i, 3),
                        tableModel.getValueAt(i, 4)));
            }
            fw.write("--------------------------------------------------------------------------------\n");
            fw.write("End of Report\n");

            JOptionPane.showMessageDialog(this, "Report exported successfully to:\n" + file.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to write file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
