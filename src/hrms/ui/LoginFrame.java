package hrms.ui;

import hrms.db.DBConnection;
import hrms.util.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame() {
        setTitle("HRMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initComponents();
        pack();
        setLocationRelativeTo(null); // center on screen
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(400, 300));
        
        // Header Panel with dark navy background
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.COLOR_SIDEBAR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        JLabel lblLogo = new JLabel("HRMS", SwingConstants.CENTER);
        lblLogo.setFont(UITheme.FONT_LOGO);
        lblLogo.setForeground(Color.WHITE);
        
        JLabel lblSub = new JLabel("Human Resource Management System", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SIDEBAR);
        
        headerPanel.add(lblLogo, BorderLayout.CENTER);
        headerPanel.add(lblSub, BorderLayout.SOUTH);
        
        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setBackground(UITheme.COLOR_PRIMARY_BG);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(UITheme.FONT_TITLE);
        txtUser = new JTextField(15);
        
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(UITheme.FONT_TITLE);
        txtPass = new JPasswordField(15);
        
        JButton btnLogin = new JButton("Login");
        btnLogin.setBackground(UITheme.COLOR_ACTION_BTN);
        btnLogin.setForeground(UITheme.TEXT_PRIMARY);
        btnLogin.setFont(UITheme.FONT_TITLE);
        btnLogin.setFocusPainted(false);
        
        btnLogin.addActionListener(e -> doLogin());
        
        // GroupLayout for form
        GroupLayout layout = new GroupLayout(formPanel);
        formPanel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);
        
        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                .addComponent(lblUser)
                .addComponent(lblPass))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(txtUser)
                .addComponent(txtPass)
                .addComponent(btnLogin, GroupLayout.PREFERRED_SIZE, 100, GroupLayout.PREFERRED_SIZE))
        );
        
        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblUser)
                .addComponent(txtUser))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblPass)
                .addComponent(txtPass))
            .addGap(20)
            .addComponent(btnLogin)
        );

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
        
        // Allow Enter key to trigger login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        
        // Hardcoded demo credentials as requested
        if ("admin".equals(user) && "admin123".equals(pass)) {
            // Attempt DB connection
            DBConnection connMgr = DBConnection.getInstance();
            if (connMgr.isConnected()) {
                dispose(); // close login window
                new MainFrame().setVisible(true);
            } else {
                int retry = JOptionPane.showConfirmDialog(this, 
                    "Invalid Database Connection. The database might not be configured correctly.\n"
                  + "Please check the DBConnection.java file for correct credentials.\n\n"
                  + "Would you like to retry the connection?", 
                    "Database Error", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                if (retry == JOptionPane.YES_OPTION) {
                    connMgr.reconnect();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.WARNING_MESSAGE);
        }
    }
}
