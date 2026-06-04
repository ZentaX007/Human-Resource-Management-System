package hrms.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Helper to apply consistent styling to all JTables in the application.
 */
public class TableHelper {

    public static void styleTable(JTable table) {
        // General table appearance
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(UITheme.COLOR_SIDEBAR_BG);
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(100, 35));
        
        // Alternating row colors renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        // #EEF2F8 soft blue-gray
                        c.setBackground(new Color(238, 242, 248));
                    }
                    c.setForeground(UITheme.TEXT_PRIMARY);
                }
                
                // Add a little padding to cells
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }
}
