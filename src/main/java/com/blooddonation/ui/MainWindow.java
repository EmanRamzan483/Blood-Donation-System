package com.blooddonation.ui;

import com.blooddonation.database.mongo.MongoDBConnection;
import com.blooddonation.database.sql.OracleConnection;
import com.blooddonation.database.sync.DatabaseSyncManager;
import com.blooddonation.services.BloodRequestService;
import com.blooddonation.services.DonorService;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main application window — tabbed interface with status bar.
 */
public class MainWindow extends JFrame {

    private final DonorService       donorService   = new DonorService();
    private final BloodRequestService requestService = new BloodRequestService();
    private final DatabaseSyncManager syncManager    = new DatabaseSyncManager();

    private JLabel sqlStatusLabel;
    private JLabel mongoStatusLabel;
    private JLabel donorsLabel;
    private JLabel pendingLabel;
    private JLabel syncLabel;

    private DonorPanel       donorPanel;
    private HospitalPanel    hospitalPanel;
    private BloodRequestPanel bloodRequestPanel;
    private DonationPanel    donationPanel;
    private AdminPanel       adminPanel;
    private ReportPanel      reportPanel;

    public MainWindow() {
        super("Blood Donation & Emergency Response System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        SwingUtils.centerOnScreen(this);
        getContentPane().setBackground(SwingUtils.BG_DARK);

        buildMenuBar();
        buildMainContent();
        buildStatusBar();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { onExit(); }
        });

        // Schedule status bar refresh every 30 seconds
        Timer timer = new Timer(30_000, e -> refreshStatusBar());
        timer.setRepeats(true);
        timer.start();
        refreshStatusBar();
    }

    // ── Menu Bar ──────────────────────────────────────────────────────────────
    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(SwingUtils.BG_DARK);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SwingUtils.BORDER_COLOR));

        // File menu
        JMenu fileMenu = createMenu("File");
        JMenuItem exitItem  = createMenuItem("Exit", "Ctrl+Q");
        JMenuItem resetItem = createMenuItem("Reset Databases (Danger!)", null);
        fileMenu.add(exitItem); fileMenu.addSeparator(); fileMenu.add(resetItem);
        exitItem.addActionListener(e -> onExit());
        resetItem.addActionListener(e -> SwingUtils.showError(this, "Reset: Run db_schema.sql on Oracle and clear MongoDB collections manually."));

        // Database menu
        JMenu dbMenu = createMenu("Database");
        JMenuItem syncItem   = createMenuItem("Sync SQL → MongoDB", null);
        JMenuItem statusItem = createMenuItem("View Connection Status", null);
        dbMenu.add(syncItem); dbMenu.add(statusItem);
        syncItem.addActionListener(e -> triggerSync());
        statusItem.addActionListener(e -> showConnectionStatus());

        // Help menu
        JMenu helpMenu = createMenu("Help");
        JMenuItem aboutItem = createMenuItem("About", null);
        JMenuItem instrItem = createMenuItem("Instructions", null);
        helpMenu.add(aboutItem); helpMenu.add(instrItem);
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Blood Donation & Emergency Response System\nVersion 1.0.0\n" +
                "Built with Java Swing + Oracle SQL + MongoDB\n\nFor database management of blood donations, hospitals, and donors.",
                "About", JOptionPane.INFORMATION_MESSAGE));
        instrItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "1. Use the Donor Management tab to add/edit/delete donors.\n" +
                "2. Add hospitals in the Hospital Management tab.\n" +
                "3. Create blood requests from the Blood Requests tab.\n" +
                "4. Record donations in the Donations tab.\n" +
                "5. Use Admin Panel for statistics, sync, and notifications.\n" +
                "6. Run reports and custom queries from the Reports tab.",
                "Instructions", JOptionPane.INFORMATION_MESSAGE));

        menuBar.add(fileMenu);
        menuBar.add(dbMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JMenu createMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(SwingUtils.TEXT_PRIMARY);
        m.setFont(SwingUtils.FONT_BODY);
        m.getPopupMenu().setBackground(SwingUtils.BG_CARD);
        return m;
    }

    private JMenuItem createMenuItem(String text, String accel) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(SwingUtils.BG_CARD);
        item.setForeground(SwingUtils.TEXT_PRIMARY);
        item.setFont(SwingUtils.FONT_BODY);
        if (accel != null) item.setAccelerator(KeyStroke.getKeyStroke(accel));
        return item;
    }

    // ── Main Content ──────────────────────────────────────────────────────────
    private void buildMainContent() {
        // Header banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(SwingUtils.BG_DARK);
        banner.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel gradientBanner = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, SwingUtils.ACCENT_CRIMSON, getWidth(), 0, SwingUtils.BG_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientBanner.setLayout(new BorderLayout());
        gradientBanner.setPreferredSize(new Dimension(0, 60));

        JLabel appTitle = new JLabel("  🩸 Blood Donation & Emergency Response System");
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);
        gradientBanner.add(appTitle, BorderLayout.WEST);

        JLabel clock = new JLabel();
        clock.setFont(SwingUtils.FONT_BODY);
        clock.setForeground(new Color(200, 200, 220));
        clock.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        gradientBanner.add(clock, BorderLayout.EAST);

        Timer clockTimer = new Timer(1000, e ->
                clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss"))));
        clock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss")));
        clockTimer.start();

        banner.add(gradientBanner);

        // Tabs
        donorPanel        = new DonorPanel();
        hospitalPanel     = new HospitalPanel();
        bloodRequestPanel = new BloodRequestPanel();
        donationPanel     = new DonationPanel();
        adminPanel        = new AdminPanel();
        reportPanel       = new ReportPanel();

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(SwingUtils.BG_PANEL);
        tabs.setForeground(SwingUtils.TEXT_PRIMARY);
        tabs.setFont(SwingUtils.FONT_HEADING);

        tabs.addTab("🩸 Donors",        donorPanel);
        tabs.addTab("🏥 Hospitals",      hospitalPanel);
        tabs.addTab("🚨 Blood Requests", bloodRequestPanel);
        tabs.addTab("💉 Donations",      donationPanel);
        tabs.addTab("⚙️ Admin",          adminPanel);
        tabs.addTab("📊 Reports",        reportPanel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(SwingUtils.BG_DARK);
        content.add(banner, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    // ── Status Bar ────────────────────────────────────────────────────────────
    private void buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        bar.setBackground(new Color(12, 12, 22));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SwingUtils.BORDER_COLOR));

        sqlStatusLabel   = statusLabel("🗄️ Oracle: ...");
        mongoStatusLabel = statusLabel("🍃 MongoDB: ...");
        donorsLabel      = statusLabel("👥 Donors: ...");
        pendingLabel     = statusLabel("🚨 Pending: ...");
        syncLabel        = statusLabel("🔄 Last sync: —");

        bar.add(sqlStatusLabel);
        bar.add(separator());
        bar.add(mongoStatusLabel);
        bar.add(separator());
        bar.add(donorsLabel);
        bar.add(separator());
        bar.add(pendingLabel);
        bar.add(separator());
        bar.add(syncLabel);

        add(bar, BorderLayout.SOUTH);
    }

    private JLabel statusLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SwingUtils.FONT_SMALL);
        l.setForeground(SwingUtils.TEXT_SECONDARY);
        return l;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 14));
        sep.setForeground(SwingUtils.BORDER_COLOR);
        return sep;
    }

    private void refreshStatusBar() {
        SwingWorker<int[], Void> w = new SwingWorker<>() {
            boolean sqlOk, mongoOk;
            @Override protected int[] doInBackground() throws Exception {
                sqlOk   = OracleConnection.getInstance().isAvailable();
                mongoOk = MongoDBConnection.getInstance().isAvailable();
                int donors  = sqlOk ? donorService.getAvailableDonorCount()  : -1;
                int pending = sqlOk ? requestService.getPendingCount()        : -1;
                return new int[]{donors, pending};
            }
            @Override protected void done() {
                try {
                    int[] v = get();
                    sqlStatusLabel.setText("🗄️ Oracle: " + (sqlOk ? "✅ Connected" : "❌ Offline"));
                    sqlStatusLabel.setForeground(sqlOk ? SwingUtils.ACCENT_GREEN : SwingUtils.ACCENT_RED);
                    mongoStatusLabel.setText("🍃 MongoDB: " + (mongoOk ? "✅ Connected" : "⚠️ Offline"));
                    mongoStatusLabel.setForeground(mongoOk ? SwingUtils.ACCENT_GREEN : SwingUtils.ACCENT_AMBER);
                    donorsLabel.setText("👥 Available Donors: " + (v[0] >= 0 ? v[0] : "N/A"));
                    pendingLabel.setText("🚨 Pending Requests: " + (v[1] >= 0 ? v[1] : "N/A"));
                } catch (Exception e) { /* ignore */ }
            }
        };
        w.execute();
    }

    // ── Actions ───────────────────────────────────────────────────────────────
    private void triggerSync() {
        if (!SwingUtils.confirmDialog(this, "Sync all SQL data to MongoDB? This will overwrite MongoDB records.")) return;
        syncLabel.setText("🔄 Syncing...");
        SwingWorker<List<String>, Void> w = new SwingWorker<>() {
            @Override protected List<String> doInBackground() throws Exception {
                return syncManager.syncSQLtoMongoDB();
            }
            @Override protected void done() {
                syncLabel.setText("🔄 Last sync: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                SwingUtils.showSuccess(MainWindow.this, "Database sync completed!");
            }
        };
        w.execute();
    }

    private void showConnectionStatus() {
        boolean sqlOk   = OracleConnection.getInstance().isAvailable();
        boolean mongoOk = MongoDBConnection.getInstance().isAvailable();
        JOptionPane.showMessageDialog(this,
                "Oracle SQL:  " + (sqlOk   ? "✅ Connected" : "❌ Not Connected") + "\n" +
                "MongoDB:     " + (mongoOk ? "✅ Connected" : "⚠️ Not Connected (non-fatal)"),
                "Connection Status", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onExit() {
        if (SwingUtils.confirmDialog(this, "Exit the application?")) {
            OracleConnection.getInstance().closeAll();
            MongoDBConnection.getInstance().close();
            dispose();
            System.exit(0);
        }
    }
}
