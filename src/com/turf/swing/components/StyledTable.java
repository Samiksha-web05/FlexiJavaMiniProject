package com.turf.swing.components;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/**
 * StyledTable — Pre-configured JTable with dark theme, alternating rows,
 * centered headers, and no editable cells.
 */
public class StyledTable extends JTable {

    public StyledTable(String[] columns, Object[][] data) {
        super(new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        style();
    }

    public StyledTable(DefaultTableModel model) {
        super(model);
        style();
    }

    private void style() {
        setBackground(AppTheme.BG_CARD);
        setForeground(AppTheme.TEXT_PRIMARY);
        setFont(AppTheme.FONT_TABLE);
        setRowHeight(40);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(AppTheme.BORDER_COLOR);
        setSelectionBackground(new Color(52, 211, 153, 60));
        setSelectionForeground(AppTheme.TEXT_PRIMARY);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);

        // Style header
        JTableHeader header = getTableHeader();
        header.setBackground(AppTheme.BG_DARK);
        header.setForeground(AppTheme.ACCENT_GREEN);
        header.setFont(AppTheme.FONT_H3);
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AppTheme.ACCENT_GREEN));
        header.setPreferredSize(new Dimension(header.getWidth(), 44));

        // Center header text
        DefaultTableCellRenderer centerHeader = new DefaultTableCellRenderer();
        centerHeader.setHorizontalAlignment(SwingConstants.CENTER);
        centerHeader.setBackground(AppTheme.BG_DARK);
        centerHeader.setForeground(AppTheme.ACCENT_GREEN);
        centerHeader.setFont(AppTheme.FONT_H3);
        for (int i = 0; i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setHeaderRenderer(centerHeader);
        }

        // Alternating row renderer
        setDefaultRenderer(Object.class, new AlternatingRowRenderer());
    }

    /** Refreshes table with new data while keeping the same columns. */
    public void setData(Object[][] data) {
        DefaultTableModel m = (DefaultTableModel) getModel();
        m.setRowCount(0);
        for (Object[] row : data) m.addRow(row);
    }

    /** Renderer that alternates row background and centers all cells. */
    private static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

            if (isSelected) {
                setBackground(new Color(52, 211, 153, 80));
                setForeground(AppTheme.TEXT_PRIMARY);
            } else {
                setBackground(row % 2 == 0 ? AppTheme.BG_CARD : new Color(22, 33, 52));
                setForeground(AppTheme.TEXT_PRIMARY);
            }

            // Color-code status column
            if (value != null) {
                String v = value.toString();
                switch (v) {
                    case "BOOKED":    setForeground(AppTheme.STATUS_BOOKED);    break;
                    case "CANCELLED": setForeground(AppTheme.STATUS_CANCELLED); break;
                    case "COMPLETED": setForeground(AppTheme.STATUS_COMPLETED); break;
                    case "ACTIVE":    setForeground(AppTheme.ACCENT_GREEN);     break;
                    case "INACTIVE":  setForeground(AppTheme.ACCENT_RED);       break;
                }
            }
            return this;
        }
    }
}
