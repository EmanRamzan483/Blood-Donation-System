package com.blooddonation.ui;

import com.blooddonation.database.sql.AdminDAO;
import com.blooddonation.database.sql.UserDAO;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.models.Admin;
import com.blooddonation.models.Notification;
import com.blooddonation.models.User;
import com.blooddonation.services.DonorService;
import com.blooddonation.services.DonationService;
import com.blooddonation.services.HospitalService;
import com.blooddonation.services.NotificationService;
import com.blooddonation.utils.DateUtils;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin Panel: system stats, user management, sync utilities, notifications.
 */
public class AdminPanel extends JPanel {

    private final AdminDAO adminDAO               = new AdminDAO();
    private final UserDAO  userDAO                = new UserDAO();
    private final DonorService donorService       = new DonorService();
    private final HospitalService hospitalService = new HospitalService();
    private final DonationService donationService = new DonationService();
    private final NotificationService notifService = new NotificationService();
    private final DatabaseSyncManager syncManager  = new DatabaseSyncManager();

    public AdminPanel() {
        setLayout(new BorderLayout());
        setBackground(SwingUtils.BG_PANEL);
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("  ⚙️ Admin Panel", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_AMBER);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(SwingUtils.BG_PANEL);
        tabs.setForeground(SwingUtils.TEXT_PRIMARY);
        tabs.setFont(SwingUtils.FONT_BODY);

        tabs.addTab("📊 Statistics", buildStatsTab());
        tabs.addTab("👥 Users",      buildUsersTab());
        tabs.addTab("🔄 Sync",       buildSyncTab());
        tabs.addTab("🔔 Notifications", buildNotificationsTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── Statistics Tab ────────────────────────────────────────────────────────
    private JPanel buildStatsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(SwingUtils.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        JLabel[] cards = {
            buildStatCard("Total Donors", "—", SwingUtils.ACCENT_RED),
            buildStatCard("Available Donors", "—", SwingUtils.ACCENT_GREEN),
            buildStatCard("Hospitals", "—", SwingUtils.ACCENT_TEAL),
            buildStatCard("Total Donations", "—", SwingUtils.ACCENT_AMBER)
        };

        for (int i = 0; i < cards.length; i++) {
            gbc.gridx = i % 2; gbc.gridy = i / 2; gbc.weightx = 0.5; gbc.weighty = 0.5;
            p.add(cards[i], gbc);
        }

        JButton refreshBtn = SwingUtils.createPrimaryButton("🔄 Refresh Statistics");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 0;
        p.add(refreshBtn, gbc);

        refreshBtn.addActionListener(e -> refreshStats(cards));
        refreshStats(cards);
        return p;
    }

    private JLabel buildStatCard(String label, String value, Color accent) {
        JLabel card = new JLabel("<html><center><span style='font-size:28px; color:#" +
                Integer.toHexString(accent.getRGB()).substring(2) + "'>" + value + "</span><br/>" +
                "<span style='font-size:13px; color:#a0a0b9'>" + label + "</span></center></html>", JLabel.CENTER);
        card.setOpaque(true);
        card.setBackground(SwingUtils.BG_CARD);
        card.setPreferredSize(new Dimension(200, 120));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return card;
    }

    private void refreshStats(JLabel[] cards) {
        SwingWorker<int[], Void> w = new SwingWorker<>() {
            @Override protected int[] doInBackground() throws Exception {
                return new int[]{
                    donorService.getTotalDonorCount(),
                    donorService.getAvailableDonorCount(),
                    hospitalService.getTotalCount(),
                    donationService.getTotalCount()
                };
            }
            @Override protected void done() {
                try {
                    int[] vals = get();
                    String[] labels = {"Total Donors", "Available Donors", "Hospitals", "Total Donations"};
                    Color[] accents = {SwingUtils.ACCENT_RED, SwingUtils.ACCENT_GREEN, SwingUtils.ACCENT_TEAL, SwingUtils.ACCENT_AMBER};
                    for (int i = 0; i < cards.length; i++) {
                        final int val = vals[i]; final String lbl = labels[i]; final Color c = accents[i];
                        cards[i].setText("<html><center><span style='font-size:34px; color:#" +
                                Integer.toHexString(c.getRGB()).substring(2) + "'>" + val + "</span><br/>" +
                                "<span style='font-size:13px; color:#a0a0b9'>" + lbl + "</span></center></html>");
                    }
                } catch (Exception e) { /* ignore */ }
            }
        };
        w.execute();
    }

    // ── Users Tab ─────────────────────────────────────────────────────────────
    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SwingUtils.BG_PANEL);

        String[] cols = {"UserID", "Name", "Age", "Gender", "Phone", "Email", "Type"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        SwingUtils.styleTable(table);
        p.add(SwingUtils.createScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.setBackground(SwingUtils.BG_DARK);
        JButton refreshBtn = SwingUtils.createSecondaryButton("🔄 Load Users");
        JButton addAdminBtn = SwingUtils.createPrimaryButton("➕ Add Admin");
        btns.add(refreshBtn); btns.add(addAdminBtn);
        p.add(btns, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> {
            SwingWorker<List<User>, Void> w = new SwingWorker<>() {
                @Override protected List<User> doInBackground() throws Exception { return userDAO.getAll(); }
                @Override protected void done() {
                    try {
                        model.setRowCount(0);
                        for (User u : get())
                            model.addRow(new Object[]{u.getUserId(), u.getName(), u.getAge(), u.getGender(), u.getPhone(), u.getEmail(), u.getUserType()});
                    } catch (Exception ex) { SwingUtils.showError(p, ex.getMessage()); }
                }
            };
            w.execute();
        });
        addAdminBtn.addActionListener(e -> showAddAdminDialog(p));
        refreshBtn.doClick();
        return p;
    }

    private void showAddAdminDialog(Component parent) {
        JTextField nameF  = SwingUtils.createTextField();
        JTextField emailF = SwingUtils.createTextField();
        JTextField phoneF = SwingUtils.createTextField();
        JComboBox<String> levelCb = SwingUtils.createComboBox(new String[]{"SuperAdmin", "ModeratorAdmin", "ViewOnlyAdmin"});

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(SwingUtils.BG_PANEL);
        form.add(SwingUtils.createLabel("Name:")); form.add(nameF);
        form.add(SwingUtils.createLabel("Email:")); form.add(emailF);
        form.add(SwingUtils.createLabel("Phone:")); form.add(phoneF);
        form.add(SwingUtils.createLabel("Access Level:")); form.add(levelCb);

        int r = JOptionPane.showConfirmDialog(parent, form, "Add Admin", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                User u = new User(0, nameF.getText().trim(), 30, "Other",
                        phoneF.getText().trim(), emailF.getText().trim(), "System", "Admin");
                int uid = userDAO.create(u);
                Admin admin = new Admin(0, uid, (String) levelCb.getSelectedItem());
                adminDAO.create(admin);
                return null;
            }
            @Override protected void done() {
                try { get(); SwingUtils.showSuccess(parent, "Admin created!"); }
                catch (Exception e) { SwingUtils.showError(parent, e.getMessage()); }
            }
        };
        w.execute();
    }

    // ── Sync Tab ──────────────────────────────────────────────────────────────
    private JPanel buildSyncTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SwingUtils.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JTextArea logArea = new JTextArea(16, 50);
        logArea.setEditable(false);
        logArea.setFont(SwingUtils.FONT_MONO);
        logArea.setBackground(SwingUtils.BG_DARK);
        logArea.setForeground(SwingUtils.ACCENT_GREEN);
        logArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(logArea);
        p.add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.setBackground(SwingUtils.BG_DARK);
        JButton syncBtn  = SwingUtils.createPrimaryButton("🔄 Sync SQL → MongoDB");
        JButton clearBtn = SwingUtils.createSecondaryButton("Clear Log");
        btns.add(syncBtn); btns.add(clearBtn);
        p.add(btns, BorderLayout.SOUTH);

        syncBtn.addActionListener(e -> {
            syncBtn.setEnabled(false);
            logArea.setText("Starting sync...\n");
            SwingWorker<List<String>, Void> w = new SwingWorker<>() {
                @Override protected List<String> doInBackground() throws Exception {
                    return syncManager.syncSQLtoMongoDB();
                }
                @Override protected void done() {
                    try {
                        List<String> log = get();
                        log.forEach(line -> logArea.append(line + "\n"));
                        logArea.append("\n✅ Sync completed.");
                    } catch (Exception ex) {
                        logArea.append("\n❌ Sync failed: " + ex.getMessage());
                    } finally { syncBtn.setEnabled(true); }
                }
            };
            w.execute();
        });
        clearBtn.addActionListener(e -> logArea.setText(""));
        return p;
    }

    // ── Notifications Tab ─────────────────────────────────────────────────────
    private JPanel buildNotificationsTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SwingUtils.BG_PANEL);

        String[] cols = {"ID", "User", "Message", "Date", "Read"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        SwingUtils.styleTable(table);
        table.getColumnModel().getColumn(2).setPreferredWidth(320);
        p.add(SwingUtils.createScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.setBackground(SwingUtils.BG_DARK);
        JButton refreshBtn  = SwingUtils.createSecondaryButton("🔄 Refresh");
        JButton markAllBtn  = SwingUtils.createSuccessButton("✅ Mark All Read");
        btns.add(refreshBtn); btns.add(markAllBtn);
        p.add(btns, BorderLayout.SOUTH);

        Runnable loadNotifs = () -> {
            SwingWorker<List<Notification>, Void> w = new SwingWorker<>() {
                @Override protected List<Notification> doInBackground() throws Exception {
                    return notifService.getAllNotifications();
                }
                @Override protected void done() {
                    try {
                        model.setRowCount(0);
                        for (Notification n : get())
                            model.addRow(new Object[]{n.getNotificationId(), n.getUserName(),
                                    n.getMessage(), DateUtils.formatDateTime(n.getDateSent()),
                                    n.isRead() ? "✓" : "●"});
                    } catch (Exception ex) { SwingUtils.showError(p, ex.getMessage()); }
                }
            };
            w.execute();
        };

        refreshBtn.addActionListener(e -> loadNotifs.run());
        markAllBtn.addActionListener(e -> {
            SwingWorker<Void, Void> w = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    notifService.markAllAsRead(); return null;
                }
                @Override protected void done() { loadNotifs.run(); }
            };
            w.execute();
        });
        loadNotifs.run();
        return p;
    }
}
