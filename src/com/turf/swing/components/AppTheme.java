package com.turf.swing.components;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * AppTheme — Central design system.
 * Every color, font, and style lives here.
 * Change values here to restyle the entire application instantly.
 */
public class AppTheme {

    // ── Palette ────────────────────────────────────────────────
    public static final Color BG_DARK        = new Color(15,  23,  42);   // main window bg
    public static final Color BG_CARD        = new Color(30,  41,  59);   // card/panel bg
    public static final Color BG_INPUT       = new Color(51,  65,  85);   // input field bg
    public static final Color BG_SIDEBAR     = new Color(15,  23,  42);   // sidebar bg
    public static final Color BG_ROW_ALT     = new Color(30,  41,  59);   // table alt row

    public static final Color ACCENT_GREEN   = new Color(52,  211, 153);  // primary CTA
    public static final Color ACCENT_BLUE    = new Color(96,  165, 250);  // info / links
    public static final Color ACCENT_ORANGE  = new Color(251, 146,  60);  // warnings
    public static final Color ACCENT_RED     = new Color(248,  113, 113); // danger / cancel
    public static final Color ACCENT_PURPLE  = new Color(167, 139, 250);  // special

    public static final Color TEXT_PRIMARY   = new Color(248, 250, 252);  // white-ish
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);  // muted
    public static final Color TEXT_HINT      = new Color( 71,  85, 105);  // placeholder

    public static final Color BORDER_COLOR   = new Color( 51,  65,  85);
    public static final Color DIVIDER        = new Color( 30,  41,  59);

    // Status colors
    public static final Color STATUS_BOOKED    = new Color(52,  211, 153);
    public static final Color STATUS_CANCELLED = new Color(248, 113, 113);
    public static final Color STATUS_COMPLETED = new Color(96,  165, 250);

    // ── Fonts ──────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font FONT_H1      = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_H2      = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_H3      = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 13);
    public static final Font FONT_SIDEBAR = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BADGE   = new Font("Segoe UI", Font.BOLD,  11);

    // ── Dimensions ─────────────────────────────────────────────
    public static final int  SIDEBAR_WIDTH  = 220;
    public static final int  CORNER_RADIUS  = 12;
    public static final int  BTN_HEIGHT     = 42;
    public static final int  INPUT_HEIGHT   = 40;

    // ── Apply global Swing defaults ────────────────────────────
    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",              BG_DARK);
        UIManager.put("Frame.background",              BG_DARK);
        UIManager.put("OptionPane.background",         BG_CARD);
        UIManager.put("OptionPane.messageForeground",  TEXT_PRIMARY);
        UIManager.put("Button.background",             ACCENT_GREEN);
        UIManager.put("Button.foreground",             BG_DARK);
        UIManager.put("Button.font",                   FONT_H3);
        UIManager.put("Label.foreground",              TEXT_PRIMARY);
        UIManager.put("Label.font",                    FONT_BODY);
        UIManager.put("TextField.background",          BG_INPUT);
        UIManager.put("TextField.foreground",          TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",     ACCENT_GREEN);
        UIManager.put("TextField.font",                FONT_BODY);
        UIManager.put("PasswordField.background",      BG_INPUT);
        UIManager.put("PasswordField.foreground",      TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", ACCENT_GREEN);
        UIManager.put("ComboBox.background",           BG_INPUT);
        UIManager.put("ComboBox.foreground",           TEXT_PRIMARY);
        UIManager.put("ComboBox.font",                 FONT_BODY);
        UIManager.put("Table.background",              BG_CARD);
        UIManager.put("Table.foreground",              TEXT_PRIMARY);
        UIManager.put("Table.gridColor",               BORDER_COLOR);
        UIManager.put("Table.selectionBackground",     ACCENT_GREEN);
        UIManager.put("Table.selectionForeground",     BG_DARK);
        UIManager.put("Table.font",                    FONT_TABLE);
        UIManager.put("TableHeader.background",        BG_DARK);
        UIManager.put("TableHeader.foreground",        ACCENT_GREEN);
        UIManager.put("TableHeader.font",              FONT_H3);
        UIManager.put("ScrollBar.background",          BG_DARK);
        UIManager.put("ScrollBar.thumb",               BG_INPUT);
        UIManager.put("ScrollBar.track",               BG_DARK);
        UIManager.put("ScrollPane.background",         BG_DARK);
        UIManager.put("Viewport.background",           BG_CARD);
        UIManager.put("ToolTip.background",            BG_CARD);
        UIManager.put("ToolTip.foreground",            TEXT_PRIMARY);
    }

    // ── Factory helpers ────────────────────────────────────────

    /** Styled primary button (green). */
    public static JButton primaryButton(String text) {
        JButton btn = new RoundedButton(text, ACCENT_GREEN, BG_DARK, CORNER_RADIUS);
        btn.setFont(FONT_H3);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, BTN_HEIGHT));
        return btn;
    }

    /** Styled danger button (red). */
    public static JButton dangerButton(String text) {
        JButton btn = new RoundedButton(text, ACCENT_RED, TEXT_PRIMARY, CORNER_RADIUS);
        btn.setFont(FONT_H3);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, BTN_HEIGHT));
        return btn;
    }

    /** Styled secondary button (blue outline). */
    public static JButton secondaryButton(String text) {
        JButton btn = new RoundedButton(text, BG_INPUT, ACCENT_BLUE, CORNER_RADIUS);
        btn.setFont(FONT_H3);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, BTN_HEIGHT));
        return btn;
    }

    /** Styled text field. */
    public static JTextField styledField(String placeholder) {
        JTextField f = new PlaceholderTextField(placeholder);
        f.setPreferredSize(new Dimension(260, INPUT_HEIGHT));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        return f;
    }

    /** Styled password field. */
    public static JPasswordField styledPassword(String placeholder) {
        JPasswordField f = new JPasswordField();
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_GREEN);
        f.setFont(FONT_BODY);
        f.setPreferredSize(new Dimension(260, INPUT_HEIGHT));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        return f;
    }

    /** Card panel with rounded corners and card background. */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        return p;
    }

    /** Label styled as a section title. */
    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H1);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    /** Small muted label. */
    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    /** Status badge — colored pill label. */
    public static JLabel statusBadge(String status) {
        JLabel badge = new JLabel(" " + status + " ", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(FONT_BADGE);
        switch (status.toUpperCase()) {
            case "BOOKED":    badge.setBackground(new Color(52,211,153,60));
                              badge.setForeground(STATUS_BOOKED); break;
            case "CANCELLED": badge.setBackground(new Color(248,113,113,60));
                              badge.setForeground(STATUS_CANCELLED); break;
            case "COMPLETED": badge.setBackground(new Color(96,165,250,60));
                              badge.setForeground(STATUS_COMPLETED); break;
            default:          badge.setBackground(BG_INPUT);
                              badge.setForeground(TEXT_SECONDARY);
        }
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));
        return badge;
    }

    /** Styled scrollpane. */
    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(BG_DARK);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        sp.getViewport().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setBackground(BG_DARK);
        sp.getHorizontalScrollBar().setBackground(BG_DARK);
        return sp;
    }
}
