package com.turf.swing.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * PlaceholderTextField — JTextField that shows grey hint text when empty.
 */
public class PlaceholderTextField extends JTextField {

    private String placeholder;
    private boolean showingPlaceholder = true;

    public PlaceholderTextField(String placeholder) {
        super();
        this.placeholder = placeholder;
        setBackground(AppTheme.BG_INPUT);
        setForeground(AppTheme.TEXT_HINT);
        setCaretColor(AppTheme.ACCENT_GREEN);
        setFont(AppTheme.FONT_BODY);
        setText(placeholder);

        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (showingPlaceholder) {
                    setText("");
                    setForeground(AppTheme.TEXT_PRIMARY);
                    showingPlaceholder = false;
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (getText().isEmpty()) {
                    setText(placeholder);
                    setForeground(AppTheme.TEXT_HINT);
                    showingPlaceholder = true;
                }
            }
        });
    }

    /** Returns actual text, or empty string if placeholder is showing. */
    @Override
    public String getText() {
        String t = super.getText();
        return showingPlaceholder ? "" : t;
    }

    public boolean isPlaceholderShowing() { return showingPlaceholder; }

    public void clearAndReset() {
        setText(placeholder);
        setForeground(AppTheme.TEXT_HINT);
        showingPlaceholder = true;
    }
}
