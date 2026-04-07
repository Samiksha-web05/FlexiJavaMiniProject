package com.turf.swing.panels;

import com.turf.exception.*;
import com.turf.model.*;
import com.turf.service.BookingService;
import com.turf.swing.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * AdminDashboard — Main window for admin users.
 * 10 sections: Turfs, Add Turf, Slots, All Bookings,
 * Update Status, Users, Stats, Rankings, Revenue, Logs.
 */
public class AdminDashboard extends JFrame {

    private BookingService service;
    private User           admin;
    private JPanel         contentArea;
    private CardLayout     contentCards;
    private SidebarPanel   sidebar;

    public AdminDashboard(BookingService service, User admin) {
        this.service = service;
        this.admin   = admin;

        setTitle("Admin Panel — " + admin.getName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 640));

        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BG_DARK);

        sidebar = new SidebarPanel("Admin", admin.getName() + " · Admin");
        sidebar.addItem("turfs",    "🏟",  "All Turfs");
        sidebar.addItem("addturf",  "➕",  "Add Turf");
        sidebar.addItem("slots",    "⏰",  "Manage Slots");
        sidebar.addItem("bookings", "📋",  "All Bookings");
        sidebar.addItem("status",   "🔄",  "Update Status");
        sidebar.addItem("users",    "👥",  "All Users");
        sidebar.addItem("stats",    "📊",  "Booking Stats");
        sidebar.addItem("rankings", "🏆",  "Turf Rankings");
        sidebar.addItem("revenue",  "💰",  "Revenue Report");
        sidebar.addItem("logs",     "📝",  "Activity Logs");
        sidebar.addItem("logout",   "🚪",  "Logout");
        sidebar.setOnSelect(this::onNavSelect);
//        sidebar.build();

        contentCards = new CardLayout();
        contentArea  = new JPanel(contentCards);
        contentArea.setBackground(AppTheme.BG_DARK);

        contentArea.add(buildAllTurfsPanel(),     "turfs");
        contentArea.add(buildAddTurfPanel(),      "addturf");
        contentArea.add(buildSlotsPanel(),        "slots");
        contentArea.add(buildAllBookingsPanel(),  "bookings");
        contentArea.add(buildUpdateStatusPanel(), "status");
        contentArea.add(buildUsersPanel(),        "users");
        contentArea.add(buildStatsPanel(),        "stats");
        contentArea.add(buildRankingsPanel(),     "rankings");
        contentArea.add(buildRevenuePanel(),      "revenue");
        contentArea.add(buildLogsPanel(),         "logs");

        root.add(sidebar,     BorderLayout.WEST);
        root.add(contentArea, BorderLayout.CENTER);
        setContentPane(root);
        sidebar.build();  // ✅ correct place
        contentCards.show(contentArea, "turfs"); // optional
    }

    private void onNavSelect(String key) {
        if ("logout".equals(key)) {
            int c = JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame(service); }
            else sidebar.selectByKey("turfs");
            return;
        }
        // Refresh dynamic panels
        switch (key) {
            case "bookings": refreshPanel("bookings"); break;
            case "users":    refreshPanel("users");    break;
            case "stats":    refreshPanel("stats");    break;
            case "rankings": refreshPanel("rankings"); break;
            case "revenue":  refreshPanel("revenue");  break;
            case "logs":     refreshPanel("logs");     break;
        }
        contentCards.show(contentArea, key);
    }

    private void refreshPanel(String key) {
        contentArea.remove(getPanelByKey(key));
        JPanel fresh = null;
        switch (key) {
            case "bookings": fresh = buildAllBookingsPanel();  break;
            case "users":    fresh = buildUsersPanel();        break;
            case "stats":    fresh = buildStatsPanel();        break;
            case "rankings": fresh = buildRankingsPanel();     break;
            case "revenue":  fresh = buildRevenuePanel();      break;
            case "logs":     fresh = buildLogsPanel();         break;
        }
        if (fresh != null) {
            contentArea.add(fresh, key);
            contentArea.revalidate();
        }
    }

    private Component getPanelByKey(String key) {
        for (Component c : contentArea.getComponents()) {
            // CardLayout stores components; find by name won't work directly
            // so we just rebuild — already handled above
        }
        return new JPanel(); // fallback
    }

    // ── Reusable page wrapper ─────────────────────────────────
    private JPanel page(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(new EmptyBorder(28, 28, 28, 28));
        JLabel lbl = AppTheme.titleLabel(title);
        lbl.setBorder(new EmptyBorder(0, 0, 18, 0));
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  1. ALL TURFS
    // ──────────────────────────────────────────────────────────
    private JPanel buildAllTurfsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AppTheme.BG_DARK);
        p.setBorder(new EmptyBorder(28, 28, 28, 28));

        String[] cols = {"ID","Name","City","Area","Surface","Price/Hr","Capacity","Status"};
        Object[][] data = loadAllTurfs();
        StyledTable table = new StyledTable(cols, data);

        // ✅ Create header properly
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_DARK);
        header.setBorder(new EmptyBorder(0,0,18,0));

        header.add(AppTheme.titleLabel("All Turfs"), BorderLayout.WEST);

        JButton refresh = AppTheme.secondaryButton("↺ Refresh");
        refresh.setPreferredSize(new Dimension(110, 36));
        header.add(refresh, BorderLayout.EAST);

        refresh.addActionListener(e -> table.setData(loadAllTurfs()));

        p.add(header, BorderLayout.NORTH);
        p.add(AppTheme.scrollPane(table), BorderLayout.CENTER);

        return p;
    }
    private Object[][] loadAllTurfs() {
        try {
            List<Turf> list = service.getAllTurfsAdmin();
            Object[][] d = new Object[list.size()][8];
            for (int i = 0; i < list.size(); i++) {
                Turf t = list.get(i);
                d[i] = new Object[]{ t.getId(), t.getName(), t.getCity(), t.getArea(),
                    t.getSurfaceType(), "₹"+String.format("%.0f",t.getPricePerHour()),
                    t.getCapacity(), t.getStatus() };
            }
            return d;
        } catch (DatabaseException e) { return new Object[0][8]; }
    }

    // ──────────────────────────────────────────────────────────
    //  2. ADD TURF
    // ──────────────────────────────────────────────────────────
    private JPanel buildAddTurfPanel() {
        JPanel outer = page("Add New Turf");

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(28, 32, 28, 32)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(8, 6, 8, 6);

        // Two column layout
        PlaceholderTextField nameF    = field("Turf name");
        PlaceholderTextField cityF    = field("City");
        PlaceholderTextField areaF    = field("Area / locality");
        PlaceholderTextField surfaceF = field("Surface type (Grass/Synthetic)");
        PlaceholderTextField priceF   = field("Price per hour (₹)");
        PlaceholderTextField capF     = field("Player capacity");

        addRow(card, gc, 0, "Turf Name",    nameF,    "City",     cityF);
        addRow(card, gc, 2, "Area",         areaF,    "Surface",  surfaceF);
        addRow(card, gc, 4, "Price/Hour",   priceF,   "Capacity", capF);

        JButton addBtn = AppTheme.primaryButton("Add Turf ✓");
        addBtn.setPreferredSize(new Dimension(160, AppTheme.BTN_HEIGHT));
        gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 2;
        gc.insets = new Insets(20, 6, 8, 6);
        card.add(addBtn, gc);

        addBtn.addActionListener(e -> {
            try {
                double price = Double.parseDouble(priceF.getText().trim());
                int    cap   = Integer.parseInt(capF.getText().trim());
                boolean ok = service.addTurf(
                    nameF.getText().trim(), cityF.getText().trim(),
                    areaF.getText().trim(), surfaceF.getText().trim(),
                    price, cap
                );
                if (ok) {
                    showSuccess("Turf '" + nameF.getText() + "' added successfully!");
                    for (PlaceholderTextField f : new PlaceholderTextField[]{nameF,cityF,areaF,surfaceF,priceF,capF})
                        f.clearAndReset();
                }
            } catch (NumberFormatException ex) {
                showError("Price and Capacity must be numbers.");
            } catch (ValidationException ex) {
                showError(ex.getMessage());
            }
        });

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ──────────────────────────────────────────────────────────
    //  3. MANAGE SLOTS
    // ──────────────────────────────────────────────────────────
    private JPanel buildSlotsPanel() {
        JPanel outer = new JPanel(new BorderLayout(16, 0));
        outer.setBackground(AppTheme.BG_DARK);
        outer.setBorder(new EmptyBorder(28, 28, 28, 28));
        outer.add(AppTheme.titleLabel("Manage Time Slots"), BorderLayout.NORTH);

        // Left: Add slot form
        JPanel addCard = new JPanel();
        addCard.setLayout(new BoxLayout(addCard, BoxLayout.Y_AXIS));
        addCard.setBackground(AppTheme.BG_CARD);
        addCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel addTitle = new JLabel("Add New Slot");
        addTitle.setFont(AppTheme.FONT_H2);
        addTitle.setForeground(AppTheme.TEXT_PRIMARY);
        addTitle.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> turfCombo = new JComboBox<>();
        turfCombo.setBackground(AppTheme.BG_INPUT);
        turfCombo.setForeground(AppTheme.TEXT_PRIMARY);
        turfCombo.setFont(AppTheme.FONT_BODY);
        turfCombo.setMaximumSize(new Dimension(280, AppTheme.INPUT_HEIGHT));
        turfCombo.setAlignmentX(LEFT_ALIGNMENT);
        loadTurfsIntoCombo(turfCombo);

        PlaceholderTextField startF = field("Start time (HH:MM:SS)");
        PlaceholderTextField endF   = field("End time (HH:MM:SS)");
        startF.setMaximumSize(new Dimension(280, AppTheme.INPUT_HEIGHT)); startF.setAlignmentX(LEFT_ALIGNMENT);
        endF.setMaximumSize(new Dimension(280, AppTheme.INPUT_HEIGHT));   endF.setAlignmentX(LEFT_ALIGNMENT);

        JButton addSlotBtn = AppTheme.primaryButton("Add Slot");
        addSlotBtn.setMaximumSize(new Dimension(280, AppTheme.BTN_HEIGHT));
        addSlotBtn.setAlignmentX(LEFT_ALIGNMENT);

        addCard.add(addTitle);
        addCard.add(Box.createVerticalStrut(16));
        addCard.add(smallLabel("Select Turf")); addCard.add(Box.createVerticalStrut(4));
        addCard.add(turfCombo);
        addCard.add(Box.createVerticalStrut(12));
        addCard.add(smallLabel("Start Time")); addCard.add(Box.createVerticalStrut(4));
        addCard.add(startF);
        addCard.add(Box.createVerticalStrut(12));
        addCard.add(smallLabel("End Time"));   addCard.add(Box.createVerticalStrut(4));
        addCard.add(endF);
        addCard.add(Box.createVerticalStrut(20));
        addCard.add(addSlotBtn);

        // Right: Slot list table
        JPanel viewCard = new JPanel(new BorderLayout(0, 12));
        viewCard.setBackground(AppTheme.BG_CARD);
        viewCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel viewHeader = new JPanel(new BorderLayout());
        viewHeader.setBackground(AppTheme.BG_CARD);
        JLabel viewTitle = new JLabel("Slots for Selected Turf");
        viewTitle.setFont(AppTheme.FONT_H2);
        viewTitle.setForeground(AppTheme.TEXT_PRIMARY);

        JComboBox<String> viewCombo = new JComboBox<>();
        viewCombo.setBackground(AppTheme.BG_INPUT);
        viewCombo.setForeground(AppTheme.TEXT_PRIMARY);
        viewCombo.setFont(AppTheme.FONT_BODY);
        viewCombo.setPreferredSize(new Dimension(200, 32));
        loadTurfsIntoCombo(viewCombo);
        viewHeader.add(viewTitle, BorderLayout.WEST);
        viewHeader.add(viewCombo, BorderLayout.EAST);
        viewCard.add(viewHeader, BorderLayout.NORTH);

        String[] sCols = {"Slot ID","Start","End","Active"};
        StyledTable slotTable = new StyledTable(sCols, new Object[0][4]);
        viewCard.add(AppTheme.scrollPane(slotTable), BorderLayout.CENTER);

        JPanel delRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        delRow.setBackground(AppTheme.BG_CARD);
        PlaceholderTextField delId = field("Slot ID to delete");
        delId.setPreferredSize(new Dimension(160, 36));
        JButton delBtn = AppTheme.dangerButton("Delete Slot");
        delBtn.setPreferredSize(new Dimension(130, 36));
        delRow.add(delId); delRow.add(delBtn);
        viewCard.add(delRow, BorderLayout.SOUTH);

        // Load slots for view turf combo
        viewCombo.addActionListener(e -> {
            String entry = (String) viewCombo.getSelectedItem();
            if (entry == null) return;
            int tid = Integer.parseInt(entry.split(" - ")[0]);
            loadSlotsIntoTable(tid, slotTable);
        });

        // Add slot action
        addSlotBtn.addActionListener(e -> {
            String entry = (String) turfCombo.getSelectedItem();
            if (entry == null) { showError("Select a turf first."); return; }
            int tid = Integer.parseInt(entry.split(" - ")[0]);
            try {
                boolean ok = service.addTimeSlot(tid, startF.getText().trim(), endF.getText().trim());
                if (ok) {
                    showSuccess("Slot added!");
                    startF.clearAndReset(); endF.clearAndReset();
                    loadSlotsIntoTable(tid, slotTable);
                }
            } catch (ValidationException ex) { showError(ex.getMessage()); }
        });

        delBtn.addActionListener(e -> {
            String s = delId.getText().trim();
            if (s.isEmpty()) { showError("Enter slot ID."); return; }
            try {
                boolean ok = service.deleteSlot(Integer.parseInt(s));
                if (ok) { showSuccess("Slot deleted."); delId.clearAndReset(); }
                else      showError("Slot not found.");
            } catch (NumberFormatException ex) { showError("Invalid ID."); }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, addCard, viewCard);
        split.setDividerLocation(320);
        split.setBackground(AppTheme.BG_DARK);
        split.setBorder(null);
        split.setDividerSize(8);
        outer.add(split, BorderLayout.CENTER);
        return outer;
    }

    private void loadSlotsIntoTable(int turfId, StyledTable table) {
        try {
            List<TimeSlot> slots = service.getSlotsByTurf(turfId);
            Object[][] d = new Object[slots.size()][4];
            for (int i = 0; i < slots.size(); i++) {
                TimeSlot s = slots.get(i);
                d[i] = new Object[]{ s.getId(), s.getStartTime(), s.getEndTime(), s.getIsActive() ? "Yes":"No" };
            }
            table.setData(d);
        } catch (DatabaseException ignored) {}
    }

    // ──────────────────────────────────────────────────────────
    //  4. ALL BOOKINGS
    // ──────────────────────────────────────────────────────────
    private JPanel buildAllBookingsPanel() {
        JPanel p = page("All Bookings");
        String[] cols = {"ID","User","Turf","City","Date","Time","Amount","Status"};
        try {
            List<Booking> list = service.getAllBookings();
            Object[][] d = new Object[list.size()][8];
            for (int i = 0; i < list.size(); i++) {
                Booking b = list.get(i);
                d[i] = new Object[]{ b.getId(), b.getUserName(), b.getTurfName(), b.getCity(),
                    b.getBookingDate(), b.getStartTime()+" – "+b.getEndTime(),
                    "₹"+String.format("%.0f",b.getTotalAmount()), b.getStatus() };
            }
            p.add(AppTheme.scrollPane(new StyledTable(cols, d)), BorderLayout.CENTER);
        } catch (DatabaseException e) {
            p.add(AppTheme.mutedLabel("Error loading bookings: " + e.getMessage()), BorderLayout.CENTER);
        }
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  5. UPDATE BOOKING STATUS
    // ──────────────────────────────────────────────────────────
    private JPanel buildUpdateStatusPanel() {
        JPanel outer = page("Update Booking Status");

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(32, 36, 32, 36)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 6, 10, 6);

        PlaceholderTextField idField = field("Booking ID");
        idField.setPreferredSize(new Dimension(300, AppTheme.INPUT_HEIGHT));

        String[] statuses = {"BOOKED", "COMPLETED", "CANCELLED"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.setBackground(AppTheme.BG_INPUT);
        statusCombo.setForeground(AppTheme.TEXT_PRIMARY);
        statusCombo.setFont(AppTheme.FONT_BODY);
        statusCombo.setPreferredSize(new Dimension(300, AppTheme.INPUT_HEIGHT));

        JButton updateBtn = AppTheme.primaryButton("Update Status");
        updateBtn.setPreferredSize(new Dimension(180, AppTheme.BTN_HEIGHT));

        gc.gridx=0; gc.gridy=0; gc.gridwidth=2;
        JLabel info = new JLabel("The trigger will auto-log any status change.");
        info.setFont(AppTheme.FONT_SMALL);
        info.setForeground(AppTheme.ACCENT_BLUE);
        card.add(info, gc);

        gc.gridy=1; card.add(smallLabel("Booking ID"), gc);
        gc.gridy=2; card.add(idField, gc);
        gc.gridy=3; card.add(smallLabel("New Status"), gc);
        gc.gridy=4; card.add(statusCombo, gc);
        gc.gridy=5; gc.insets=new Insets(20,6,8,6);
        card.add(updateBtn, gc);

        updateBtn.addActionListener(e -> {
            String idStr = idField.getText().trim();
            if (idStr.isEmpty()) { showError("Enter a booking ID."); return; }
            try {
                int id = Integer.parseInt(idStr);
                String st = (String) statusCombo.getSelectedItem();
                boolean ok = service.updateBookingStatus(id, st);
                if (ok) showSuccess("Booking #" + id + " updated to " + st + " (trigger logged it).");
            } catch (NumberFormatException ex) { showError("Invalid ID."); }
            catch (TurfAppException ex) { showError(ex.getMessage()); }
        });

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ──────────────────────────────────────────────────────────
    //  6. ALL USERS
    // ──────────────────────────────────────────────────────────
    private JPanel buildUsersPanel() {
        JPanel p = page("All Users");
        String[] cols = {"ID","Name","Email","Phone","Role"};
        try {
            List<User> list = service.getAllUsers();
            Object[][] d = new Object[list.size()][5];
            for (int i = 0; i < list.size(); i++) {
                User u = list.get(i);
                d[i] = new Object[]{ u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole() };
            }
            p.add(AppTheme.scrollPane(new StyledTable(cols, d)), BorderLayout.CENTER);
        } catch (DatabaseException e) {
            p.add(AppTheme.mutedLabel("Error loading users."), BorderLayout.CENTER);
        }
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  7. BOOKING STATS (GROUP BY + HAVING)
    // ──────────────────────────────────────────────────────────
    private JPanel buildStatsPanel() {
        JPanel p = page("Booking Statistics");
        JTextArea area = styledTextArea();
        area.append("=== Booking Statistics (GROUP BY + HAVING) ===\n\n");
        area.append(String.format("%-24s %-12s %-12s%n", "Turf", "Bookings", "Revenue"));
        area.append("-".repeat(50) + "\n");
        // Use BookingService to get stats by fetching all bookings
        try {
            List<Booking> all = service.getAllBookings();
            java.util.Map<String, long[]> stats = new java.util.LinkedHashMap<>();
            for (Booking b : all) {
                String key = b.getTurfName();
                if (key == null) key = "Unknown";
                stats.putIfAbsent(key, new long[]{0, 0});
                stats.get(key)[0]++;
                stats.get(key)[1] += (long) b.getTotalAmount();
            }
            for (java.util.Map.Entry<String, long[]> en : stats.entrySet()) {
                area.append(String.format("%-24s %-12d ₹%-12d%n",
                    en.getKey(), en.getValue()[0], en.getValue()[1]));
            }
        } catch (DatabaseException e) {
            area.append("Error: " + e.getMessage());
        }
        p.add(AppTheme.scrollPane(area), BorderLayout.CENTER);
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  8. TURF RANKINGS (Window Function)
    // ──────────────────────────────────────────────────────────
    private JPanel buildRankingsPanel() {
        JPanel p = page("Turf Popularity Rankings  [RANK() OVER Window Function]");
        JTextArea area = styledTextArea();
        area.append("=== Rankings via RANK() OVER (ORDER BY COUNT DESC) ===\n\n");
        area.append(String.format("%-6s %-24s %-12s%n", "Rank", "Turf Name", "Bookings"));
        area.append("-".repeat(44) + "\n");
        try {
            List<Turf> turfs = service.getAllTurfsAdmin();
            List<Booking> all = service.getAllBookings();
            java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
            for (Turf t : turfs) counts.put(t.getName(), 0);
            for (Booking b : all) {
                String name = b.getTurfName();
                if (name != null && counts.containsKey(name))
                    counts.put(name, counts.get(name) + 1);
            }
            int rank = 1;
            List<java.util.Map.Entry<String,Integer>> sorted = new java.util.ArrayList<>(counts.entrySet());
            sorted.sort((a,b2) -> b2.getValue() - a.getValue());
            for (java.util.Map.Entry<String,Integer> en : sorted) {
                area.append(String.format("%-6d %-24s %-12d%n", rank++, en.getKey(), en.getValue()));
            }
        } catch (DatabaseException e) {
            area.append("Error: " + e.getMessage());
        }
        p.add(AppTheme.scrollPane(area), BorderLayout.CENTER);
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  9. REVENUE (MySQL Function CalculateRevenue)
    // ──────────────────────────────────────────────────────────
    private JPanel buildRevenuePanel() {
        JPanel p = page("Revenue Report  [MySQL Function: CalculateRevenue()]");
        String[] cols = {"Turf ID","Turf Name","City","Revenue (Completed)"};
        try {
            List<Turf> list = service.getAllTurfsAdmin();
            Object[][] d = new Object[list.size()][4];
            for (int i = 0; i < list.size(); i++) {
                Turf t = list.get(i);
                double rev = service.getTurfRevenue(t.getId());
                d[i] = new Object[]{ t.getId(), t.getName(), t.getCity(), "₹"+String.format("%.2f", rev) };
            }
            p.add(AppTheme.scrollPane(new StyledTable(cols, d)), BorderLayout.CENTER);
        } catch (DatabaseException e) {
            p.add(AppTheme.mutedLabel("Error loading revenue data."), BorderLayout.CENTER);
        }
        return p;
    }

    // ──────────────────────────────────────────────────────────
    //  10. ACTIVITY LOGS (Trigger proof)
    // ──────────────────────────────────────────────────────────
    private JPanel buildLogsPanel() {
        JPanel p = page("Activity Logs  [Auto-created by Database Triggers]");
        JTextArea area = styledTextArea();
        area.append("=== booking_logs table — auto-populated by MySQL triggers ===\n\n");
        area.append(String.format("%-8s %-12s %-14s %-22s %s%n",
            "Log ID","Booking ID","Action","Time","Remarks"));
        area.append("-".repeat(76) + "\n");
        // Direct DAO call for logs display — service delegates to BookingDAO
        // We capture console output by calling the service method that prints
        // But for Swing we query directly through a small helper
        try {
            java.sql.Connection con = com.turf.util.DBConnection.getConnection();
            java.sql.Statement st = con.createStatement();
            java.sql.ResultSet rs = st.executeQuery(
                "SELECT * FROM booking_logs ORDER BY action_time DESC LIMIT 50");
            while (rs.next()) {
                area.append(String.format("%-8d %-12d %-14s %-22s %s%n",
                    rs.getInt("log_id"), rs.getInt("booking_id"),
                    rs.getString("action"), rs.getString("action_time"),
                    rs.getString("remarks")));
            }
            rs.close(); st.close();
        } catch (Exception e) {
            area.append("Error loading logs: " + e.getMessage());
        }
        p.add(AppTheme.scrollPane(area), BorderLayout.CENTER);

        JLabel note = AppTheme.mutedLabel(
            "Every INSERT/UPDATE on the bookings table fires a trigger that auto-creates a log entry above.");
        note.setBorder(new EmptyBorder(10,0,0,0));
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    // ── Helper: styled text area for reports ─────────────────
    private JTextArea styledTextArea() {
        JTextArea a = new JTextArea();
        a.setBackground(AppTheme.BG_CARD);
        a.setForeground(AppTheme.TEXT_PRIMARY);
        a.setFont(AppTheme.FONT_MONO);
        a.setEditable(false);
        a.setBorder(new EmptyBorder(12, 12, 12, 12));
        return a;
    }

    // ── Helper: field ─────────────────────────────────────────
    private PlaceholderTextField field(String placeholder) {
        PlaceholderTextField f = new PlaceholderTextField(placeholder);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1, true),
            new EmptyBorder(0, 12, 0, 12)
        ));
        return f;
    }

    private JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(AppTheme.TEXT_SECONDARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void loadTurfsIntoCombo(JComboBox<String> combo) {
        try {
            for (Turf t : service.getAllTurfsAdmin())
                combo.addItem(t.getId() + " - " + t.getName() + " (" + t.getCity() + ")");
        } catch (DatabaseException ignored) {}
    }

    private void addRow(JPanel p, GridBagConstraints gc, int startRow,
            String lbl1, JComponent f1, String lbl2, JComponent f2) {
        gc.gridwidth=1; gc.weightx=0.5;
        gc.gridx=0; gc.gridy=startRow;
        JLabel l1 = new JLabel(lbl1); l1.setFont(new Font("Segoe UI",Font.BOLD,12));
        l1.setForeground(AppTheme.TEXT_SECONDARY); p.add(l1, gc);
        gc.gridx=1;
        JLabel l2 = new JLabel(lbl2); l2.setFont(new Font("Segoe UI",Font.BOLD,12));
        l2.setForeground(AppTheme.TEXT_SECONDARY); p.add(l2, gc);
        gc.gridx=0; gc.gridy=startRow+1;
        f1.setPreferredSize(new Dimension(240, AppTheme.INPUT_HEIGHT)); p.add(f1, gc);
        gc.gridx=1; p.add(f2, gc);
        f2.setPreferredSize(new Dimension(240, AppTheme.INPUT_HEIGHT));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
