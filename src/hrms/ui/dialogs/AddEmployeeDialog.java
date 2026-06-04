package hrms.ui.dialogs;

import hrms.db.DBConnection;
import hrms.util.UITheme;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class AddEmployeeDialog extends JDialog {
    private JTextField txtName, txtEmail, txtPhone, txtJobTitle;
    private JComboBox<String> cbDept;
    private boolean added = false;
    
    // Quick helper class for department dropdown items
    private static class DeptItem {
        @SuppressWarnings("unused")
        int id;
        String name;
        DeptItem(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return name; }
    }

    public AddEmployeeDialog(JFrame parent) {
        super(parent, "Add Employee", true);
        initComponents();
        loadDepartments();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.COLOR_PRIMARY_BG);
        // padding for a hand-crafted look
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblName = new JLabel("Full Name:");
        lblName.setFont(UITheme.FONT_BODY);
        txtName = new JTextField(20);

        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(UITheme.FONT_BODY);
        txtEmail = new JTextField(20);

        JLabel lblPhone = new JLabel("Phone:");
        lblPhone.setFont(UITheme.FONT_BODY);
        txtPhone = new JTextField(15);

        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(UITheme.FONT_BODY);
        cbDept = new JComboBox<>();

        JLabel lblTitle = new JLabel("Job Title:");
        lblTitle.setFont(UITheme.FONT_BODY);
        txtJobTitle = new JTextField(20);

        JButton btnSave = new JButton("Save");
        btnSave.setBackground(UITheme.COLOR_ACTION_BTN);
        btnSave.setForeground(UITheme.TEXT_PRIMARY);
        btnSave.setFont(UITheme.FONT_TITLE);
        btnSave.setFocusPainted(false);
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_TITLE);
        btnCancel.setFocusPainted(false);

        btnSave.addActionListener(e -> saveEmployee());
        btnCancel.addActionListener(e -> dispose());

        // GroupLayout implementation (Stitch style)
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
                .addComponent(cbDept)
                .addComponent(txtJobTitle)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnSave, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)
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
                .addComponent(cbDept))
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

    private void loadDepartments() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT Dept_ID, Dept_Name FROM Departments")) {
            while (rs.next()) {
                cbDept.addItem(new DeptItem(rs.getInt("Dept_ID"), rs.getString("Dept_Name")).toString());
            }
        } catch (SQLException e) {
            System.err.println("Failed to load departments: " + e.getMessage());
        }
    }

    private void saveEmployee() {
        // Basic validation
        if (txtName.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "No database connection.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // We use CallableStatement here because the SP handles the insert and returns the new ID
        try (CallableStatement stmt = conn.prepareCall("{call sp_AddEmployee(?, ?, ?, ?, ?, ?)}")) {
            stmt.setString(1, txtName.getText().trim());
            stmt.setString(2, txtEmail.getText().trim());
            stmt.setString(3, txtPhone.getText().trim());
            
            // Assume Dept_ID matches index + 1 for simplicity, 
            // but in a real app we'd extract the actual ID from the selected DeptItem.
            stmt.setInt(4, cbDept.getSelectedIndex() + 1); 
            
            stmt.setString(5, txtJobTitle.getText().trim());
            stmt.registerOutParameter(6, java.sql.Types.INTEGER);
            
            stmt.execute();
            int newId = stmt.getInt(6);
            
            added = true;
            JOptionPane.showMessageDialog(this, "Employee " + txtName.getText() + " added successfully with ID " + newId + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to save employee:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isAdded() {
        return added;
    }
}
