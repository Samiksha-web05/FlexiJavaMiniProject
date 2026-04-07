package com.turf.swing.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SidebarPanel — Left navigation sidebar with clickable menu items.
 * Used by both UserDashboard and AdminDashboard.
 * Call addItem() to register nav items, then setOnSelect() callback.
 */
public class SidebarPanel extends JPanel {

    public interface SelectionListener { void onSelect(String itemKey); }

    private List<NavItem> items = new ArrayList<>();
    private NavItem       selected;
    private SelectionListener listener;
    private String        appTitle;
    private String        userLabel;

    public SidebarPanel(String appTitle, String userLabel) {
        this.appTitle  = appTitle;
        this.userLabel = userLabel;
        setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 0));
        setBackground(AppTheme.BG_SIDEBAR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AppTheme.BORDER_COLOR));
    }

    public void addItem(String key, String icon, String label) {
        NavItem item = new NavItem(key, icon, label);
        items.add(item);
        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { selectItem(item); }
            @Override public void mouseEntered(MouseEvent e) { if (item != selected) { item.setHover(true); item.repaint(); } }
            @Override public void mouseExited (MouseEvent e) { item.setHover(false); item.repaint(); }
        });
    }

    public void build() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppTheme.BG_SIDEBAR);
        top.setBorder(new EmptyBorder(24, 16, 16, 16));

        // Logo area
        JLabel logo = new JLabel("⚽ " + appTitle);
        logo.setFont(AppTheme.FONT_H2);
        logo.setForeground(AppTheme.ACCENT_GREEN);
        top.add(logo, BorderLayout.NORTH);

        // User label
        JLabel user = new JLabel(userLabel);
        user.setFont(AppTheme.FONT_SMALL);
        user.setForeground(AppTheme.TEXT_SECONDARY);
        user.setBorder(new EmptyBorder(6, 0, 0, 0));
        top.add(user, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Nav items
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(AppTheme.BG_SIDEBAR);
        nav.setBorder(new EmptyBorder(8, 0, 8, 0));
        for (NavItem item : items) nav.add(item);

        add(nav, BorderLayout.CENTER);

        // Select first item by default
        if (!items.isEmpty()) selectItem(items.get(0));
    }

    public void setOnSelect(SelectionListener l) { this.listener = l; }

    public void selectByKey(String key) {
        for (NavItem item : items) if (item.key.equals(key)) { selectItem(item); break; }
    }

    private void selectItem(NavItem item) {
        if (selected != null) { selected.setSelected(false); selected.repaint(); }
        selected = item;
        selected.setSelected(true);
        selected.repaint();
        if (listener != null) listener.onSelect(item.key);
    }

    // ── Inner NavItem ──────────────────────────────────────────
    private static class NavItem extends JPanel {
        String  key;
        String  icon;
        String  label;
        boolean isSelected = false;
        boolean isHover    = false;

        NavItem(String key, String icon, String label) {
            this.key   = key;
            this.icon  = icon;
            this.label = label;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 48));
            setPreferredSize(new Dimension(AppTheme.SIDEBAR_WIDTH, 48));
        }

        void setSelected(boolean v) { isSelected = v; }
        void setHover(boolean v)    { isHover = v; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isSelected) {
                // Green left bar + subtle fill
                g2.setColor(new Color(52, 211, 153, 30));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(AppTheme.ACCENT_GREEN);
                g2.fillRoundRect(0, 8, 4, 32, 4, 4);
            } else if (isHover) {
                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // Icon
            g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
            g2.setColor(isSelected ? AppTheme.ACCENT_GREEN : AppTheme.TEXT_SECONDARY);
            g2.drawString(icon, 20, 30);

            // Label
            g2.setFont(AppTheme.FONT_SIDEBAR);
            g2.setColor(isSelected ? AppTheme.TEXT_PRIMARY : AppTheme.TEXT_SECONDARY);
            g2.drawString(label, 46, 30);

            g2.dispose();
        }
    }
}
