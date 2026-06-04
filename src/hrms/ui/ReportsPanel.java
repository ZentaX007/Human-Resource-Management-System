package hrms.ui;

import hrms.db.DBConnection;
import hrms.util.TableHelper;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class ReportsPanel extends JPanel {
    private JLabel lblTotalEmp;
    private JLabel lblAvgSalary;
    private JTable deptTable;
    private DefaultTableModel tableModel;

    public ReportsPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.COLOR_PRIMARY_BG);
        setBorder(UITheme.BORDER_CONTENT);

        // Top Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(UITheme.COLOR_PRIMARY_BG);
        JLabel title = new JLabel("HR Dashboard & Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UITheme.COLOR_SIDEBAR_BG);
        
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.setFont(UITheme.FONT_TITLE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadData());
        
        headerPanel.add(title);
        headerPanel.add(btnRefresh);

        // KPI Cards (Tiles)
        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        cardsPanel.setBackground(UITheme.COLOR_PRIMARY_BG);

        // Card 1: Total Employees
        JPanel card1 = createCard("Total Active Employees");
        lblTotalEmp = new JLabel("0", SwingConstants.CENTER);
        lblTotalEmp.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTotalEmp.setForeground(UITheme.COLOR_ACTION_BTN);
        card1.add(lblTotalEmp, BorderLayout.CENTER);

        // Card 2: Average Salary
        JPanel card2 = createCard("Average Salary");
        lblAvgSalary = new JLabel("PKR 0", SwingConstants.CENTER);
        lblAvgSalary.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblAvgSalary.setForeground(UITheme.COLOR_SUCCESS);
        card2.add(lblAvgSalary, BorderLayout.CENTER);

        cardsPanel.add(card1);
        cardsPanel.add(card2);

        // Department Stats Table
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(UITheme.COLOR_PRIMARY_BG);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JLabel tblTitle = new JLabel("Department-wise Statistics");
        tblTitle.setFont(UITheme.FONT_HEADER);
        tablePanel.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"Department", "Employee Count", "Average Salary (PKR)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        deptTable = new JTable(tableModel);
        TableHelper.styleTable(deptTable);
        JScrollPane scrollPane = new JScrollPane(deptTable);
        scrollPane.setBorder(UITheme.BORDER_ROUNDED);
        scrollPane.getViewport().setBackground(Color.WHITE);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Assemble
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
        centerWrapper.setBackground(UITheme.COLOR_PRIMARY_BG);
        centerWrapper.add(cardsPanel);
        centerWrapper.add(tablePanel);
        
        add(centerWrapper, BorderLayout.CENTER);
    }

    // Custom Rounded Panel for KPI Cards
    private JPanel createCard(String titleText) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2.setColor(new Color(200, 200, 200));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(250, 120));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        return card;
    }

    private void loadData() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try {
            // 1. Total Employees
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Employees WHERE Is_Active = 1")) {
                if (rs.next()) {
                    lblTotalEmp.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // 2. Avg Salary
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT AVG(Basic_Salary) FROM Salaries")) {
                if (rs.next()) {
                    // Fallback to simple formatting if PK locale doesn't show properly
                    String avg = String.format("PKR %,.2f", rs.getDouble(1));
                    lblAvgSalary.setText(avg);
                }
            }

            // 3. Dept Stats Table
            tableModel.setRowCount(0);
            try (CallableStatement stmt = conn.prepareCall("{call sp_GetDeptStats}");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("Dept_Name"));
                    row.add(rs.getInt("Employee_Count"));
                    row.add(String.format("%,.2f", rs.getDouble("Avg_Salary")));
                    tableModel.addRow(row);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load dashboard data: " + e.getMessage());
        }
    }
}
