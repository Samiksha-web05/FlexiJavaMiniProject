package com.turf.swing.panels;

import com.turf.exception.*;
import com.turf.model.User;
import com.turf.service.BookingService;
import com.turf.swing.components.AppTheme;
import com.turf.swing.components.PlaceholderTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * LoginFrame — The first window shown.
 * Has two tabs: Login and Register.
 * On success, opens UserDashboard or AdminDashboard.
 */
public class LoginFrame extends JFrame {

    private BookingService service;
    private JPanel         cardPanel;
    private CardLayout     cards;

    // Login fields
    private PlaceholderTextField loginEmail;
    private JPasswordField       loginPass;

    // Register fields
    private PlaceholderTextField regName;
    private PlaceholderTextField regEmail;
    private PlaceholderTextField regPhone;
    private JPasswordField       regPass;

    public LoginFrame(BookingService service) {
        this.service = service;
        setTitle("Turf Booking System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true); // borderless window for modern look

        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.BG_DARK);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true));

        // Close button top-right
        JButton closeBtn = new JButton("✕");
        closeBtn.setForeground(AppTheme.TEXT_SECONDARY);
        closeBtn.setBackground(AppTheme.BG_DARK);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        topBar.setBackground(AppTheme.BG_DARK);
        topBar.add(closeBtn);

        // Enable window dragging
        addWindowDrag(root);

        // ── Left hero panel ────────────────────────────────────
        JPanel hero = buildHeroPanel();

        // ── Right form panel ───────────────────────────────────
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(AppTheme.BG_DARK);
        formContainer.add(topBar, BorderLayout.NORTH);

        cards = new CardLayout();
        cardPanel = new JPanel(cards);
        cardPanel.setBackground(AppTheme.BG_DARK);
        cardPanel.add(buildLoginPanel(),    "LOGIN");
        cardPanel.add(buildRegisterPanel(), "REGISTER");
        formContainer.add(cardPanel, BorderLayout.CENTER);

        root.add(hero, BorderLayout.WEST);
        root.add(formContainer, BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setOpaque(false);
        setBackground(new Color(0, 0, 0, 0));
    }

    // ── Hero (left half) ──────────────────────────────────────
    private JPanel buildHeroPanel() {
        JPanel hero = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dark green gradient
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(15, 23, 42),
                    0, getHeight(), new Color(6, 78, 59)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                // Decorative circles
                g2.setColor(new Color(52, 211, 153, 18));
                g2.fillOval(-60, -60, 300, 300);
                g2.setColor(new Color(52, 211, 153, 10));
                g2.fillOval(100, 300, 400, 400);
                g2.dispose();
            }
        };
        hero.setPreferredSize(new Dimension(420, 0));
        hero.setLayout(new GridBagLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Big emoji icon
        JLabel icon = new JLabel("⚽", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Turf Booking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(AppTheme.TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Management System");
        sub.setFont(AppTheme.FONT_H2);
        sub.setForeground(AppTheme.ACCENT_GREEN);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><center>Book football turfs,<br>manage slots, track revenue</center></html>");
        desc.setFont(AppTheme.FONT_BODY);
        desc.setForeground(AppTheme.TEXT_SECONDARY);
        desc.setAlignmentX(CENTER_ALIGNMENT);
        desc.setBorder(new EmptyBorder(16, 0, 0, 0));

        content.add(icon);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(sub);
        content.add(desc);

        hero.add(content);
        return hero;
    }

    // ── Login form (right half) ───────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.BG_DARK);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_DARK);
        form.setBorder(new EmptyBorder(20, 50, 20, 50));

        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(AppTheme.FONT_TITLE);
        heading.setForeground(AppTheme.TEXT_PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = AppTheme.mutedLabel("Sign in to your account");
        sub.setBorder(new EmptyBorder(4, 0, 28, 0));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        loginEmail = new PlaceholderTextField("Email address");
        loginEmail.setMaximumSize(new Dimension(340, AppTheme.INPUT_HEIGHT));
        loginEmail.setAlignmentX(LEFT_ALIGNMENT);
        styleField(loginEmail);

        loginPass = AppTheme.styledPassword("Password");
        loginPass.setMaximumSize(new Dimension(340, AppTheme.INPUT_HEIGHT));
        loginPass.setAlignmentX(LEFT_ALIGNMENT);

        JButton loginBtn = AppTheme.primaryButton("Sign In");
        loginBtn.setMaximumSize(new Dimension(340, AppTheme.BTN_HEIGHT));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        // Allow pressing Enter
        loginPass.addActionListener(e -> doLogin());

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(AppTheme.BG_DARK);
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel noAcc = AppTheme.mutedLabel("Don't have an account? ");
        JButton toReg = new JButton("Register");
        toReg.setForeground(AppTheme.ACCENT_GREEN);
        toReg.setBackground(AppTheme.BG_DARK);
        toReg.setBorderPainted(false);
        toReg.setContentAreaFilled(false);
        toReg.setFocusPainted(false);
        toReg.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toReg.addActionListener(e -> cards.show(cardPanel, "REGISTER"));
        switchRow.add(noAcc);
        switchRow.add(toReg);

        form.add(heading);
        form.add(sub);
        form.add(labelFor("Email"));
        form.add(Box.createVerticalStrut(4));
        form.add(loginEmail);
        form.add(Box.createVerticalStrut(14));
        form.add(labelFor("Password"));
        form.add(Box.createVerticalStrut(4));
        form.add(loginPass);
        form.add(Box.createVerticalStrut(24));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(16));
        form.add(switchRow);

        p.add(form);
        return p;
    }

    // ── Register form ─────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(AppTheme.BG_DARK);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(AppTheme.BG_DARK);
        form.setBorder(new EmptyBorder(20, 50, 20, 50));

        JLabel heading = new JLabel("Create Account");
        heading.setFont(AppTheme.FONT_TITLE);
        heading.setForeground(AppTheme.TEXT_PRIMARY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = AppTheme.mutedLabel("Join and start booking turfs");
        sub.setBorder(new EmptyBorder(4, 0, 24, 0));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        regName  = new PlaceholderTextField("Full name");
        regEmail = new PlaceholderTextField("Email address");
        regPhone = new PlaceholderTextField("Phone number");
        regPass  = AppTheme.styledPassword("Password (min 4 chars)");

        Dimension fd = new Dimension(340, AppTheme.INPUT_HEIGHT);
        for (PlaceholderTextField f : new PlaceholderTextField[]{regName, regEmail, regPhone}) {
            f.setMaximumSize(fd); f.setAlignmentX(LEFT_ALIGNMENT); styleField(f);
        }
        regPass.setMaximumSize(fd); regPass.setAlignmentX(LEFT_ALIGNMENT);

        JButton regBtn = AppTheme.primaryButton("Create Account");
        regBtn.setMaximumSize(new Dimension(340, AppTheme.BTN_HEIGHT));
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.addActionListener(e -> doRegister());

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(AppTheme.BG_DARK);
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel hasAcc = AppTheme.mutedLabel("Already have an account? ");
        JButton toLog = new JButton("Sign In");
        toLog.setForeground(AppTheme.ACCENT_GREEN);
        toLog.setBackground(AppTheme.BG_DARK);
        toLog.setBorderPainted(false);
        toLog.setContentAreaFilled(false);
        toLog.setFocusPainted(false);
        toLog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toLog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toLog.addActionListener(e -> cards.show(cardPanel, "LOGIN"));
        switchRow.add(hasAcc);
        switchRow.add(toLog);

        form.add(heading);
        form.add(sub);
        form.add(labelFor("Full Name"));
        form.add(Box.createVerticalStrut(4));
        form.add(regName);
        form.add(Box.createVerticalStrut(12));
        form.add(labelFor("Email"));
        form.add(Box.createVerticalStrut(4));
        form.add(regEmail);
        form.add(Box.createVerticalStrut(12));
        form.add(labelFor("Phone"));
        form.add(Box.createVerticalStrut(4));
        form.add(regPhone);
        form.add(Box.createVerticalStrut(12));
        form.add(labelFor("Password"));
        form.add(Box.createVerticalStrut(4));
        form.add(regPass);
        form.add(Box.createVerticalStrut(20));
        form.add(regBtn);
        form.add(Box.createVerticalStrut(12));
        form.add(switchRow);

        p.add(form);
        return p;
    }

    // ── Actions ───────────────────────────────────────────────
    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pass  = new String(loginPass.getPassword()).trim();

        if (email.isEmpty() || pass.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }
        try {
            User user = service.loginUser(email, pass);
            dispose();
            if ("ADMIN".equals(user.getRole())) {
                SwingUtilities.invokeLater(() -> new AdminDashboard(service, user));
            } else {
                SwingUtilities.invokeLater(() -> new UserDashboard(service, user));
            }
        } catch (InvalidLoginException e) {
            showError(e.getMessage());
        }
    }

    private void doRegister() {
        String name  = regName.getText().trim();
        String email = regEmail.getText().trim();
        String phone = regPhone.getText().trim();
        String pass  = new String(regPass.getPassword()).trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        try {
            boolean ok = service.registerUser(name, email, phone, pass);
            if (ok) {
                showSuccess("Account created! You can now sign in.");
                cards.show(cardPanel, "LOGIN");
            }
        } catch (TurfAppException e) {
            showError(e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────
    private void styleField(JTextField f) {
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(0, 12, 0, 12)
        ));
    }

    private JLabel labelFor(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(AppTheme.TEXT_SECONDARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addWindowDrag(JComponent comp) {
        final int[] offset = new int[2];
        comp.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                offset[0] = e.getX(); offset[1] = e.getY();
            }
        });
        comp.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                setLocation(e.getXOnScreen() - offset[0], e.getYOnScreen() - offset[1]);
            }
        });
    }
}
