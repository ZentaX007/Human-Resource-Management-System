package hrms.ui.dialogs;

import hrms.db.DBConnection;
import hrms.util.UITheme;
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

public class EditEmployeeDialog extends JDialog {
    private JTextField txtName, txtEmail, txtPhone, txtJobTitle, txtDeptId;
    private int empId;
    private boolean updated = false;

    public EditEmployeeDialog(JFrame parent, int empId, String name, String email, String phone, String dept, String jobTitle) {
        super(parent, "Edit Employee (ID: " + empId + ")", true);
        this.empId = empId;
        initComponents(name, email, phone, dept, jobTitle);
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents(String name, String email, String phone, String dept, String jobTitle) {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.COLOR_PRIMARY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblName = new JLabel("Full Name:");
        lblName.setFont(UITheme.FONT_BODY);
        txtName = new JTextField(name, 20);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(UITheme.FONT_BODY);
        txtEmail = new JTextField(email, 20);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setFont(UITheme.FONT_BODY);
        txtPhone = new JTextField(phone, 15);

        JLabel lblDept = new JLabel("Dept ID:");
        lblDept.setFont(UITheme.FONT_BODY);
        // Using ID directly for simplicity since we don't have the full object here
        txtDeptId = new JTextField("1", 5); // default to 1

        JLabel lblTitle = new JLabel("Job Title:");
        lblTitle.setFont(UITheme.FONT_BODY);
        txtJobTitle = new JTextField(jobTitle, 20);

        JButton btnSave = new JButton("Update");
        btnSave.setBackground(UITheme.COLOR_ACTION_BTN);
        btnSave.setFont(UITheme.FONT_TITLE);
        btnSave.setFocusPainted(false);
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_TITLE);
        btnCancel.setFocusPainted(false);

        btnSave.addActionListener(e -> updateEmployee());
        btnCancel.addActionListener(e -> dispose());

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                .addComponent(lblName)
                .addComponent(lblEmail)
                .addComponent(lblPhone)
                .addComponent(lblDept)
                .addComponent(lblTitle))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(txtName)
                .addComponent(txtEmail)
                .addComponent(txtPhone)
                .addComponent(txtDeptId)
                .addComponent(txtJobTitle)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnSave, GroupLayout.PREFERRED_SIZE, 90, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(btnCancel, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)))
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblName)
                .addComponent(txtName))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblEmail)
                .addComponent(txtEmail))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblPhone)
                .addComponent(txtPhone))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblDept)
                .addComponent(txtDeptId))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblTitle)
                .addComponent(txtJobTitle))
            .addGap(20)
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(btnSave)
                .addComponent(btnCancel))
        );

        setContentPane(panel);
    }

    private void updateEmployee() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try (CallableStatement stmt = conn.prepareCall("{call sp_UpdateEmployee(?, ?, ?, ?, ?, ?)}")) {
            stmt.setInt(1, empId);
            stmt.setString(2, txtName.getText().trim());
            stmt.setString(3, txtEmail.getText().trim());
            stmt.setString(4, txtPhone.getText().trim());
            stmt.setInt(5, Integer.parseInt(txtDeptId.getText().trim()));
            stmt.setString(6, txtJobTitle.getText().trim());
            
            stmt.execute();
            updated = true;
            dispose();
            
        } catch (SQLException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Update failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isUpdated() {
        return updated;
    }
}
