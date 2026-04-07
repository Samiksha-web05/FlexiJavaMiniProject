package com.turf.swing.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * RoundedButton — Custom JButton with rounded corners and hover animation.
 * Used by AppTheme.primaryButton(), secondaryButton(), dangerButton().
 */
public class RoundedButton extends JButton {

    private Color normalBg;
    private Color hoverBg;
    private Color fgColor;
    private int   radius;
    private boolean hovered = false;

    public RoundedButton(String text, Color bg, Color fg, int radius) {
        super(text);
        this.normalBg = bg;
        this.fgColor  = fg;
        this.radius   = radius;
        // Slightly lighter shade on hover
        this.hoverBg  = bg.brighter();

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(fg);
        setBackground(bg);
        setFont(AppTheme.FONT_H3);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = hovered ? hoverBg : normalBg;

        if (getModel().isPressed()) {
            // Darken slightly when clicked
            bg = bg.darker();
        }

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Draw text
        FontMetrics fm = g2.getFontMetrics(getFont());
        int x = (getWidth()  - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.setFont(getFont());
        g2.setColor(fgColor);
        g2.drawString(getText(), x, y);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width + 32, 120), Math.max(d.height, AppTheme.BTN_HEIGHT));
    }
}
