package hrms.util;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * Central configuration for UI colors, fonts, and styles.
 * This gives the application its warm, hand-crafted "human" feel.
 */
public class UITheme {
    // Color Palette
    public static final Color COLOR_PRIMARY_BG = new Color(245, 244, 240); // #F5F4F0 off-white
    public static final Color COLOR_SIDEBAR_BG = new Color(27, 42, 74);    // #1B2A4A dark navy
    public static final Color COLOR_SIDEBAR_HOVER = new Color(44, 62, 107); // #2C3E6B
    public static final Color COLOR_ACTION_BTN = new Color(232, 168, 56);  // #E8A838 amber
    public static final Color COLOR_DELETE_BTN = new Color(192, 57, 43);   // #C0392B soft red
    public static final Color COLOR_SUCCESS = new Color(39, 174, 96);      // #27AE60 muted green
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(30, 30, 30);
    public static final Color TEXT_SIDEBAR = new Color(220, 220, 220);
    public static final Color TEXT_SIDEBAR_SELECTED = new Color(27, 42, 74);
    
    // Fonts
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI Semibold", Font.BOLD, 15);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_LOGO = new Font("Segoe UI", Font.BOLD, 28);
    
    // UI Margins & Borders
    // Purposely asymmetric padding for that hand-crafted look
    public static final Border BORDER_CONTENT = BorderFactory.createEmptyBorder(12, 16, 12, 20);
    public static final Border BORDER_ROUNDED = BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true);

    // Fallbacks just in case Segoe UI isn't perfectly available on all systems
    static {
        // Here we could dynamically check for font availability if we wanted,
        // but passing standard names usually works or falls back gracefully.
    }
}
