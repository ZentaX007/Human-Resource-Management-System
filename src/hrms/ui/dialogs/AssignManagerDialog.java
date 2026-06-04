package hrms.ui.dialogs;

import hrms.db.DBConnection;
import hrms.util.UITheme;
import java.awt.Color;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;

/**
 * Dialog for assigning a manager to a department.
 * Enforces the rule that the manager must exist in the Employees table.
 */
public class AssignManagerDialog extends JDialog {
    private JTextField txtDeptId, txtManagerId;
    private boolean assigned = false;

    public AssignManagerDialog(JFrame parent) {
        super(parent, "Assign Manager", true);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.COLOR_PRIMARY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblDept = new JLabel("Department ID:");
        lblDept.setFont(UITheme.FONT_BODY);
        txtDeptId = new JTextField(10);

        JLabel lblManager = new JLabel("Manager (Employee ID):");
        lblManager.setFont(UITheme.FONT_BODY);
        txtManagerId = new JTextField(10);

        JButton btnAssign = new JButton("Assign");
        btnAssign.setBackground(UITheme.COLOR_ACTION_BTN);
        btnAssign.setForeground(UITheme.TEXT_PRIMARY);
        btnAssign.setFont(UITheme.FONT_TITLE);
        btnAssign.setFocusPainted(false);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_TITLE);
        btnCancel.setFocusPainted(false);

        btnAssign.addActionListener(e -> assignManager());
        btnCancel.addActionListener(e -> dispose());

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                .addComponent(lblDept)
                .addComponent(lblManager))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(txtDeptId)
                .addComponent(txtManagerId)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnAssign, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(btnCancel, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)))
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblDept)
                .addComponent(txtDeptId))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblManager)
                .addComponent(txtManagerId))
            .addGap(20)
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(btnAssign)
                .addComponent(btnCancel))
        );

        setContentPane(panel);
    }

    private void assignManager() {
        if (txtDeptId.getText().trim().isEmpty() || txtManagerId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both fields are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "No database connection.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (CallableStatement stmt = conn.prepareCall("{call sp_AssignManager(?, ?)}")) {
            stmt.setInt(1, Integer.parseInt(txtDeptId.getText().trim()));
            stmt.setInt(2, Integer.parseInt(txtManagerId.getText().trim()));
            
            stmt.execute();
            
            assigned = true;
            // Success, show a green-tinted message
            UIManager.put("OptionPane.messageForeground", UITheme.COLOR_SUCCESS);
            JOptionPane.showMessageDialog(this, "✔ Manager assigned successfully to department.", "Success", JOptionPane.INFORMATION_MESSAGE);
            UIManager.put("OptionPane.messageForeground", UITheme.TEXT_PRIMARY); // reset
            
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "IDs must be integers.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            // Check if the error message is the one from our stored procedure
            if (e.getMessage().contains("does not exist or is inactive")) {
                // Display a red-bordered message dialog with specific error text
                JPanel errPanel = new JPanel();
                errPanel.setBorder(new LineBorder(UITheme.COLOR_DELETE_BTN, 2));
                errPanel.setBackground(Color.WHITE);
                errPanel.add(new JLabel("<html><b style='color:#C0392B;'>❌ Assignment Failed:</b><br/>The specified Employee ID is not a valid active employee.<br/>Only existing employees can be managers.</html>"));
                
                JOptionPane.showMessageDialog(this, errPanel, "Assignment Rule Violation", JOptionPane.PLAIN_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isAssigned() {
        return assigned;
    }
}
