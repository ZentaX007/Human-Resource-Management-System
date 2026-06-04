package hrms.ui;

import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainFrame extends JFrame {
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JLabel lblStatus;

    public MainFrame() {
        setTitle("HRMS - Human Resource Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));
        sidebar.setBackground(UITheme.COLOR_SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, 0)); // sidebar; 200px felt right for readability
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel lblLogo = new JLabel("HRMS", SwingConstants.CENTER);
        lblLogo.setFont(UITheme.FONT_LOGO);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setPreferredSize(new Dimension(200, 50));
        sidebar.add(lblLogo);

        // Content Panel (CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.COLOR_PRIMARY_BG);
        // Padding is handled inside individual panels for asymmetry
        
        // Add Cards
        contentPanel.add(new ReportsPanel(), "Dashboard");
        contentPanel.add(new EmployeePanel(), "Employees");
        contentPanel.add(new DepartmentPanel(), "Departments");
        contentPanel.add(new SalaryPanel(), "Salaries");
        contentPanel.add(new AttendancePanel(), "Attendance");
        contentPanel.add(new LeavePanel(), "Leave");

        // Navigation Buttons
        sidebar.add(createNavButton("Dashboard", "Dashboard", "dashboard.png"));
        sidebar.add(createNavButton("Employees", "Employees", "employees.png"));
        sidebar.add(createNavButton("Departments", "Departments", "departments.png"));
        sidebar.add(createNavButton("Salaries", "Salaries", "salaries.png"));
        sidebar.add(createNavButton("Attendance", "Attendance", "attendance.png"));
        sidebar.add(createNavButton("Leave Requests", "Leave", "leave.png"));

        // Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(230, 230, 230));
        statusBar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        lblStatus = new JLabel("System Ready.");
        lblStatus.setFont(UITheme.FONT_BODY);
        statusBar.add(lblStatus, BorderLayout.WEST);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JButton createNavButton(String text, String cardName, String iconName) {
        JButton btn = new JButton("  " + text);
        try {
            btn.setIcon(new javax.swing.ImageIcon("src/hrms/icons/" + iconName));
        } catch (Exception ex) {}
        btn.setPreferredSize(new Dimension(200, 45));
        btn.setBackground(UITheme.COLOR_SIDEBAR_BG);
        btn.setForeground(UITheme.TEXT_SIDEBAR);
        btn.setFont(UITheme.FONT_TITLE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!btn.getForeground().equals(UITheme.TEXT_SIDEBAR_SELECTED)) {
                    btn.setBackground(UITheme.COLOR_SIDEBAR_HOVER);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!btn.getForeground().equals(UITheme.TEXT_SIDEBAR_SELECTED)) {
                    btn.setBackground(UITheme.COLOR_SIDEBAR_BG);
                }
            }
        });

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            updateStatus("Navigated to " + cardName);
            // Reset all buttons, highlight selected
            // For simplicity, we skip full selection logic here, 
            // but normally we'd loop through and reset backgrounds.
        });

        return btn;
    }

    public void updateStatus(String message) {
        String time = new SimpleDateFormat("hh:mm a").format(new Date());
        lblStatus.setText(message + " — " + time);
    }
}
