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

public class AddSalaryDialog extends JDialog {
    private JComboBox<String> cbEmployee;
    private JTextField txtBasic, txtBonus, txtDate;
    private boolean added = false;
    
    private static class EmpItem {
        int id;
        String name;
        EmpItem(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return id + " - " + name; }
    }

    public AddSalaryDialog(JFrame parent) {
        super(parent, "Add Salary Record", true);
        initComponents();
        loadEmployees();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setBackground(UITheme.COLOR_PRIMARY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblEmp = new JLabel("Employee:");
        cbEmployee = new JComboBox<>();
        
        JLabel lblBasic = new JLabel("Basic Salary:");
        txtBasic = new JTextField(15);
        
        JLabel lblBonus = new JLabel("Bonus:");
        txtBonus = new JTextField("0.00", 15);
        
        JLabel lblDate = new JLabel("Effective Date (YYYY-MM-DD):");
        txtDate = new JTextField(java.time.LocalDate.now().toString(), 15);

        JButton btnSave = new JButton("Save");
        btnSave.setBackground(UITheme.COLOR_ACTION_BTN);
        btnSave.setFont(UITheme.FONT_TITLE);
        btnSave.setFocusPainted(false);
        
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_TITLE);
        btnCancel.setFocusPainted(false);

        btnSave.addActionListener(e -> saveSalary());
        btnCancel.addActionListener(e -> dispose());

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(true);
        layout.setAutoCreateContainerGaps(true);

        layout.setHorizontalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                .addComponent(lblEmp)
                .addComponent(lblBasic)
                .addComponent(lblBonus)
                .addComponent(lblDate))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(cbEmployee)
                .addComponent(txtBasic)
                .addComponent(txtBonus)
                .addComponent(txtDate)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(btnSave, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)
                    .addGap(10)
                    .addComponent(btnCancel, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)))
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblEmp)
                .addComponent(cbEmployee))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblBasic)
                .addComponent(txtBasic))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblBonus)
                .addComponent(txtBonus))
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(lblDate)
                .addComponent(txtDate))
            .addGap(20)
            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                .addComponent(btnSave)
                .addComponent(btnCancel))
        );

        setContentPane(panel);
    }

    private void loadEmployees() {
        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT Emp_ID, Emp_Name FROM Employees WHERE Is_Active = 1")) {
            while (rs.next()) {
                cbEmployee.addItem(new EmpItem(rs.getInt("Emp_ID"), rs.getString("Emp_Name")).toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void saveSalary() {
        if (cbEmployee.getSelectedItem() == null || txtBasic.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Employee and Basic Salary are required.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getInstance().getConnection();
        if (conn == null) return;

        try (CallableStatement stmt = conn.prepareCall("{call sp_AddSalary(?, ?, ?, ?)}")) {
            // Extract ID from string like "1001 - Alice Smith"
            String sel = cbEmployee.getSelectedItem().toString();
            int empId = Integer.parseInt(sel.split(" - ")[0]);
            
            stmt.setInt(1, empId);
            stmt.setBigDecimal(2, new java.math.BigDecimal(txtBasic.getText().trim()));
            stmt.setBigDecimal(3, new java.math.BigDecimal(txtBonus.getText().trim()));
            stmt.setDate(4, java.sql.Date.valueOf(txtDate.getText().trim()));
            
            stmt.execute();
            added = true;
            dispose();
            
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Failed to save salary: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isAdded() {
        return added;
    }
}
