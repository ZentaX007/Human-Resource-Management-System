package hrms;

import hrms.ui.LoginFrame;
import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Main application entry point.
 */
public class Main {
    public static void main(String[] args) {
        // Set System L&F
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Override some defaults for our hand-crafted look
            UIManager.put("Button.font", new Font("Segoe UI Semibold", Font.PLAIN, 14));
            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
            
            // Customizing option pane to match our palette
            UIManager.put("OptionPane.background", new Color(245, 244, 240));
            UIManager.put("Panel.background", new Color(245, 244, 240));
            
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ex) {
            System.err.println("Failed to initialize System Look and Feel: " + ex.getMessage());
        }

        // Launch Login Frame
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
