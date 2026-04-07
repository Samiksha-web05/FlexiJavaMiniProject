package com.turf.swing.panels;

import com.turf.exception.*;
import com.turf.model.*;
import com.turf.service.BookingService;
import com.turf.swing.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * UserDashboard — Main window for regular users.
 * Has sidebar navigation and a card layout for each section.
 */
public class UserDashboard extends JFrame {

    private BookingService service;
    private User           user;
    private JPanel         contentArea;
    private CardLayout     contentCards;
    private SidebarPanel   sidebar;

    // Panel references (to refresh data when revisited)
    private JPanel turfPanel;
    private JPanel bookPanel;
    private JPanel myBookPanel;

    public UserDashboard(BookingService service, User user) {
        this.service = service;
        this.user    = user;

        setTitle("Turf Booking — " + user.getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG_DARK);

        // Sidebar
        sidebar = new SidebarPanel("TurfBook", user.getName() + " · User");
        sidebar.addItem("turfs",    "🏟",  "Browse Turfs");
        sidebar.addItem("book",     "📅",  "Book a Slot");
        sidebar.addItem("mybookings","📋", "My Bookings");
        sidebar.addItem("cancel",   "❌",  "Cancel Booking");
        sidebar.addItem("logout",   "🚪",  "Logout");
        sidebar.setOnSelect(this::onNavSelect);
//        sidebar.build();

        // Content area
        contentCards = new CardLayout();
        contentArea  = new JPanel(contentCards);
        contentArea.setBackground(AppTheme.BG_DARK);

        turfPanel   = buildTurfBrowserPanel();
        bookPanel   = buildBookSlotPanel();
        myBookPanel = buildMyBookingsPanel();

        contentArea.add(turfPanel,   "turfs");
        contentArea.add(bookPanel,   "book");
        contentArea.add(myBookPanel, "mybookings");
        contentArea.add(buildCancelPanel(), "cancel");

        root.add(sidebar,     BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);

        setContentPane(root);
        sidebar.build();  // ✅ correct place
        contentCards.show(contentArea, "turfs"); // optional
    }

    private void onNavSelect(String key) {
        if ("logout".equals(key)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame(service);
            } else {
                sidebar.selectByKey("turfs");
            }
            return;
        }

        if ("mybookings".equals(key)) {
            refreshMyBookings();
        }

        contentCards.show(contentArea, key);
    }
    
    // ──────────────────────────────────────────────────────────
    //  PANEL 1: Browse Turfs
    // ──────────────────────────────────────────────────────────
    private JPanel buildTurfBrowserPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(new EmptyBorder(28, 28, 28, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_DARK);
        JLabel title = AppTheme.titleLabel("Available Turfs");
        header.add(title, BorderLayout.WEST);

        // Search box
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setBackground(AppTheme.BG_DARK);
        PlaceholderTextField search = new PlaceholderTextField("Search by city...");
        search.setPreferredSize(new Dimension(200, 36));
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(0, 10, 0, 10)
        ));
        JButton searchBtn = AppTheme.secondaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(90, 36));
        JButton clearBtn  = AppTheme.secondaryButton("All");
        clearBtn.setPreferredSize(new Dimension(70, 36));
        searchRow.add(search); searchRow.add(searchBtn); searchRow.add(clearBtn);
        header.add(searchRow, BorderLayout.EAST);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        p.add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID","Name","City","Area","Surface","Price/Hr","Capacity","Status"};
        StyledTable table = new StyledTable(cols, loadTurfData(null));
        JScrollPane sp = AppTheme.scrollPane(table);
        p.add(sp, BorderLayout.CENTER);

        // Search actions
        searchBtn.addActionListener(e -> {
            String city = search.getText().trim();
            table.setData(loadTurfData(city.isEmpty() ? null : city));
        });
        clearBtn.addActionListener(e -> {
            search.clearAndReset();
            table.setData(loadTurfData(null));
        });
        search.addActionListener(e -> searchBtn.doClick());

        // Bottom note
        JLabel note = AppTheme.mutedLabel("Click 'Book a Slot' in the sidebar to reserve your favourite turf.");
        note.setBorder(new EmptyBorder(10, 0, 0, 0));
        p.add(note, BorderLayout.SOUTH);

        return p;
    }

    private Object[][] loadTurfData(String city) {
        try {
            List<Turf> turfs = (city == null) ? service.getAllTurfs() : service.getTurfsByCity(city);
            Object[][] data = new Object[turfs.size()][8];
            for (int i = 0; i < turfs.size(); i++) {
                Turf t = turfs.get(i);
                data[i] = new Object[]{
                    t.getId(), t.getName(), t.getCity(), t.getArea(),
                    t.getSurfaceType(), "₹" + String.format("%.0f", t.getPricePerHour()),
                    t.getCapacity(), t.getStatus()
                };
            }
            return data;
        } catch (DatabaseException e) {
            return new Object[0][8];
        }
    }

    // ──────────────────────────────────────────────────────────
    //  PANEL 2: Book a Slot
    // ──────────────────────────────────────────────────────────
    private JPanel buildBookSlotPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(AppTheme.BG_DARK);
        outer.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = AppTheme.titleLabel("Book a Slot");
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        outer.add(title, BorderLayout.NORTH);

        // Step form card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(28, 32, 28, 32)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(8, 4, 8, 4);

        // Step 1: Pick turf
        addFormLabel(card, gc, 0, "Step 1 — Select Turf");
        JComboBox<String> turfCombo = new JComboBox<>();
        turfCombo.setBackground(AppTheme.BG_INPUT);
        turfCombo.setForeground(AppTheme.TEXT_PRIMARY);
        turfCombo.setFont(AppTheme.FONT_BODY);
        turfCombo.setPreferredSize(new Dimension(320, AppTheme.INPUT_HEIGHT));
        loadTurfsIntoCombo(turfCombo);
        addFormField(card, gc, 1, turfCombo);

        // Step 2: Date
        addFormLabel(card, gc, 2, "Step 2 — Select Date");
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        PlaceholderTextField dateField = new PlaceholderTextField(today);
        dateField.setPreferredSize(new Dimension(320, AppTheme.INPUT_HEIGHT));
        dateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(0, 12, 0, 12)
        ));
        addFormField(card, gc, 3, dateField);

        // Step 3: Available slots
        addFormLabel(card, gc, 4, "Step 3 — Choose Available Slot");
        JComboBox<String> slotCombo = new JComboBox<>();
        slotCombo.setBackground(AppTheme.BG_INPUT);
        slotCombo.setForeground(AppTheme.TEXT_PRIMARY);
        slotCombo.setFont(AppTheme.FONT_BODY);
        slotCombo.setPreferredSize(new Dimension(320, AppTheme.INPUT_HEIGHT));
        addFormField(card, gc, 5, slotCombo);

        // Load slots button
        JButton loadSlots = AppTheme.secondaryButton("Load Available Slots");
        loadSlots.setPreferredSize(new Dimension(200, 36));
        gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 2;
        card.add(loadSlots, gc);

        // Price display
        JLabel priceLabel = new JLabel("Price will appear here");
        priceLabel.setFont(AppTheme.FONT_H3);
        priceLabel.setForeground(AppTheme.ACCENT_GREEN);
        gc.gridy = 7;
        card.add(priceLabel, gc);

        // Confirm button
        JButton confirmBtn = AppTheme.primaryButton("Confirm Booking ✓");
        confirmBtn.setPreferredSize(new Dimension(200, AppTheme.BTN_HEIGHT));
        gc.gridy = 8;
        card.add(confirmBtn, gc);

        // Storage for slot IDs
        int[]    slotIds  = new int[50];
        int[]    turfIds  = new int[50];
        double[] prices   = new double[50];
        int[]    slotIdx  = {0};

        loadSlots.addActionListener(e -> {
            String turfEntry = (String) turfCombo.getSelectedItem();
            String date      = dateField.getText().trim();
            if (turfEntry == null || date.isEmpty() || !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                showError("Please select a turf and enter a valid date (YYYY-MM-DD)."); return;
            }
            int turfId = Integer.parseInt(turfEntry.split(" - ")[0]);
            slotCombo.removeAllItems();
            slotIdx[0] = 0;
            try {
                List<TimeSlot> slots = service.getAvailableSlots(turfId, date);
                if (slots.isEmpty()) {
                    slotCombo.addItem("No slots available for this date");
                    priceLabel.setText("No available slots");
                    return;
                }
                for (int i = 0; i < slots.size(); i++) {
                    TimeSlot s = slots.get(i);
                    slotCombo.addItem(s.getId() + "  |  " + s.getStartTime() + " – " + s.getEndTime()
                        + "  |  ₹" + String.format("%.0f", s.getPricePerHour()));
                    slotIds[i]  = s.getId();
                    turfIds[i]  = turfId;
                    prices[i]   = s.getPricePerHour();
                    slotIdx[0]  = slots.size();
                }
                priceLabel.setText("₹" + String.format("%.0f", prices[0]) + " per hour");
            } catch (DatabaseException ex) {
                showError(ex.getMessage());
            }
        });

        slotCombo.addActionListener(e -> {
            int idx = slotCombo.getSelectedIndex();
            if (idx >= 0 && idx < slotIdx[0])
                priceLabel.setText("₹" + String.format("%.0f", prices[idx]) + " per hour");
        });

        confirmBtn.addActionListener(e -> {
            int idx = slotCombo.getSelectedIndex();
            if (idx < 0 || slotIdx[0] == 0) { showError("Please load and select a slot first."); return; }
            String turfEntry = (String) turfCombo.getSelectedItem();
            String date      = dateField.getText().trim();
            int turfId = Integer.parseInt(turfEntry.split(" - ")[0]);
            int slotId = slotIds[idx];

            int confirm = JOptionPane.showConfirmDialog(this,
                "<html><b>Confirm Booking?</b><br><br>"
                + "Turf: " + turfEntry + "<br>"
                + "Date: " + date + "<br>"
                + "Slot: " + slotCombo.getSelectedItem() + "<br>"
                + "Amount: ₹" + String.format("%.0f", prices[idx]) + "</html>",
                "Confirm Booking", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                boolean ok = service.createBooking(user.getId(), turfId, slotId, date);
                if (ok) {
                    showSuccess("Booking confirmed! Booking logged by database trigger.");
                    slotCombo.removeAllItems();
                    priceLabel.setText("Price will appear here");
                }
            } catch (SlotUnavailableException ex) {
                showError("Slot just got booked by someone else! Please reload slots.");
            } catch (TurfNotFoundException ex) {
                showError(ex.getMessage());
            } catch (TurfAppException ex) {
                showError(ex.getMessage());
            }
        });

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private void loadTurfsIntoCombo(JComboBox<String> combo) {
        try {
            for (Turf t : service.getAllTurfs())
                combo.addItem(t.getId() + " - " + t.getName() + " (" + t.getCity() + ")");
        } catch (DatabaseException ignored) {}
    }

    // ──────────────────────────────────────────────────────────
    //  PANEL 3: My Bookings
    // ──────────────────────────────────────────────────────────
    private JPanel buildMyBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_DARK);
        header.add(AppTheme.titleLabel("My Bookings"), BorderLayout.WEST);
        JButton refresh = AppTheme.secondaryButton("↺  Refresh");
        refresh.setPreferredSize(new Dimension(110, 36));
        header.add(refresh, BorderLayout.EAST);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"Booking ID","Turf","City","Date","Time","Amount","Status"};
        StyledTable table = new StyledTable(cols, new Object[0][7]);
        p.add(AppTheme.scrollPane(table), BorderLayout.CENTER);

        // store reference for refresh
        myBookPanel = p;
        p.putClientProperty("table", table);
        refresh.addActionListener(e -> refreshMyBookings());

        return p;
    }

    private void refreshMyBookings() {
        if (myBookPanel == null) return;
        StyledTable table = (StyledTable) myBookPanel.getClientProperty("table");
        if (table == null) return;
        try {
            List<Booking> bookings = service.getMyBookings(user.getId());
            Object[][] data = new Object[bookings.size()][7];
            for (int i = 0; i < bookings.size(); i++) {
                Booking b = bookings.get(i);
                data[i] = new Object[]{
                    b.getId(), b.getTurfName(), b.getCity(), b.getBookingDate(),
                    b.getStartTime() + " – " + b.getEndTime(),
                    "₹" + String.format("%.0f", b.getTotalAmount()), b.getStatus()
                };
            }
            table.setData(data);
        } catch (DatabaseException e) {
            showError(e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────
    //  PANEL 4: Cancel Booking
    // ──────────────────────────────────────────────────────────
    private JPanel buildCancelPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(AppTheme.BG_DARK);
        outer.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = AppTheme.titleLabel("Cancel a Booking");
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        outer.add(title, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(32, 36, 32, 36)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 4, 10, 4);

        JLabel note = new JLabel("<html><span style='color:#94a3b8'>Only <b>BOOKED</b> bookings can be cancelled.</span></html>");
        note.setFont(AppTheme.FONT_BODY);
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        card.add(note, gc);

        addFormLabel(card, gc, 1, "Booking ID to Cancel");
        PlaceholderTextField idField = new PlaceholderTextField("Enter booking ID");
        idField.setPreferredSize(new Dimension(300, AppTheme.INPUT_HEIGHT));
        idField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(0, 12, 0, 12)
        ));
        addFormField(card, gc, 2, idField);

        JButton cancelBtn = AppTheme.dangerButton("Cancel Booking");
        cancelBtn.setPreferredSize(new Dimension(180, AppTheme.BTN_HEIGHT));
        gc.gridy = 3;
        card.add(cancelBtn, gc);

        cancelBtn.addActionListener(e -> {
            String idText = idField.getText().trim();
            if (idText.isEmpty()) { showError("Please enter a Booking ID."); return; }
            int bookingId;
            try { bookingId = Integer.parseInt(idText); }
            catch (NumberFormatException ex) { showError("Invalid Booking ID."); return; }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel booking #" + bookingId + "? This cannot be undone.",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                service.cancelBooking(bookingId, user.getId());
                showSuccess("Booking #" + bookingId + " cancelled. Trigger logged the cancellation.");
                idField.clearAndReset();
                refreshMyBookings();
            } catch (BookingNotFoundException ex) {
                showError(ex.getMessage());
            } catch (TurfAppException ex) {
                showError(ex.getMessage());
            }
        });

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ── Shared form helpers ───────────────────────────────────
    private void addFormLabel(JPanel p, GridBagConstraints gc, int row, String text) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(AppTheme.TEXT_SECONDARY);
        p.add(l, gc);
    }

    private void addFormField(JPanel p, GridBagConstraints gc, int row, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        p.add(field, gc);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
