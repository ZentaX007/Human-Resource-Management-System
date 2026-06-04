package hrms.ui.dialogs;

import hrms.db.DBConnection;
import hrms.util.UITheme;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class ApplyLeaveDialog extends JDialog {
    private JTextField txtEmpId, txtStartDate, txtEndDate;
    private JTextArea txtReason;
    private boolean applied = false;

    public ApplyLeaveDialog(JFrame parent) {
        super(parent, "Apply for Leave", true);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.COLOR_PRIMARY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblEmp = new JLabel("Employee ID:");
        txtEmpId = new JTextField(10);

        JLabel lblStart = new JLabel("Start Date (YYYY-MM-DD):");
        txtStartDate = new JTextField(10);
        
        JLabel lblEnd = new JLabel("End Date (YYYY-MM-DD):");
        txtEndDate = new JTextField(10);

        JLabel lblReason = new JLabel("Reason:");
        txtReason = new JTextArea(4, 20);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        JScrollPane scrollReason = new JScrollPane(txtReason);

        JButton btnApply = new JButton("Apply");
        btnApply.setBackground(UITheme.COLOR_ACTION_BTN);
        btnApply.setFont(UITheme.FONT_TITLE);
        btnApply.setFocusPainted(false);
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_TITLE);
        btnCancel.setFocusPainted(false);

        btnApply.addActionListener(e -> applyLeave());
        btnCancel.addActionListener(e -> dispose());

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                .addComponent(lblEmp)
                .addComponent(lblStart)
                .addComponent(lblEnd)
                .addComponent(lblReason))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(txtEmpId)
                .addComponent(txtStartDate)
                .addComponent(txtEndDate)
                .addComponent(scrollReason)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnApply, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(btnCancel, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)))
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblEmp)
                .addComponent(txtEmpId))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblStart)
                .addComponent(txtStartDate))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblEnd)
                .addComponent(txtEndDate))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(lblReason)
                .addComponent(scrollReason))
            .addGap(20)
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(btnApply)
                .addComponent(btnCancel))
        );

        setContentPane(panel);
    }

    private void applyLeave() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        String sql = "INSERT INTO Leave_Requests (Emp_ID, Start_Date, End_Date, Reason) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, Integer.parseInt(txtEmpId.getText().trim()));
            pstmt.setDate(2, java.sql.Date.valueOf(txtStartDate.getText().trim()));
            pstmt.setDate(3, java.sql.Date.valueOf(txtEndDate.getText().trim()));
            pstmt.setString(4, txtReason.getText().trim());
            
            pstmt.executeUpdate();
            applied = true;
            JOptionPane.showMessageDialog(this, "Leave application submitted.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Failed to apply for leave: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isApplied() {
        return applied;
    }
}
