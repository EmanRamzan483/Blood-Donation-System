package com.blooddonation.ui;

import com.blooddonation.services.ReportService;
import com.blooddonation.utils.SwingUtils;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Reports & Queries Panel — SQL queries, MongoDB aggregations, custom query console.
 */
public class ReportPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    public ReportPanel() {
        setLayout(new BorderLayout());
        setBackground(SwingUtils.BG_PANEL);

        JLabel title = new JLabel("  📊 Reports & Queries", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_TEAL);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(SwingUtils.BG_PANEL);
        tabs.setForeground(SwingUtils.TEXT_PRIMARY);
        tabs.setFont(SwingUtils.FONT_BODY);

        tabs.addTab("SQL Queries", buildSQLTab());
        tabs.addTab("MongoDB Queries", buildMongoTab());
        tabs.addTab("Custom Console", buildConsoleTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── SQL Queries Tab ───────────────────────────────────────────────────────
    private JPanel buildSQLTab() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(SwingUtils.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setBackground(SwingUtils.BG_PANEL);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JButton q1Btn = SwingUtils.createSecondaryButton("1️⃣ Above-Avg Donations (Subquery)");
        JButton q2Btn = SwingUtils.createSecondaryButton("2️⃣ Active Users (UNION)");
        JButton q3Btn = SwingUtils.createSecondaryButton("3️⃣ Blood Groups (INTERSECT)");
        JButton q4Btn = SwingUtils.createSecondaryButton("4️⃣ Hospital-Donor Report (JOIN)");
        btnPanel.add(q1Btn); btnPanel.add(q2Btn); btnPanel.add(q3Btn); btnPanel.add(q4Btn);

        String[] displayCols = {};
        DefaultTableModel model = new DefaultTableModel(displayCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        SwingUtils.styleTable(table);
        JLabel queryLabel = SwingUtils.createLabel("Run a query to see results...");
        queryLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        p.add(btnPanel, BorderLayout.NORTH);
        p.add(queryLabel, BorderLayout.CENTER);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(SwingUtils.BG_PANEL);
        tableWrapper.add(queryLabel, BorderLayout.NORTH);
        tableWrapper.add(SwingUtils.createScrollPane(table), BorderLayout.CENTER);
        p.add(tableWrapper, BorderLayout.CENTER);

        q1Btn.addActionListener(e -> runSQLQuery("Donors with Above-Average Total Donations", model, table, queryLabel,
                () -> reportService.getDonorsAboveAverage()));
        q2Btn.addActionListener(e -> runSQLQuery("Active Users — Donors UNION Hospitals", model, table, queryLabel,
                () -> reportService.getActiveUsersUnion()));
        q3Btn.addActionListener(e -> runSQLQuery("Blood Groups with Available Donors AND Pending Requests (INTERSECT)", model, table, queryLabel,
                () -> reportService.getBloodGroupsIntersect()));
        q4Btn.addActionListener(e -> runSQLQuery("Hospital–Donor Fulfillment Report (Complex JOIN)", model, table, queryLabel,
                () -> reportService.getHospitalDonorReport()));
        return p;
    }

    private void runSQLQuery(String title, DefaultTableModel model, JTable table, JLabel label,
                             java.util.concurrent.Callable<List<Map<String, Object>>> supplier) {
        long start = System.currentTimeMillis();
        label.setText("Running: " + title + " ...");
        SwingWorker<List<Map<String, Object>>, Void> w = new SwingWorker<>() {
            @Override protected List<Map<String, Object>> doInBackground() throws Exception { return supplier.call(); }
            @Override protected void done() {
                try {
                    List<Map<String, Object>> rows = get();
                    long elapsed = System.currentTimeMillis() - start;
                    if (rows.isEmpty()) {
                        model.setColumnIdentifiers(new String[]{"Result"});
                        model.setRowCount(0);
                        model.addRow(new Object[]{"No data returned."});
                    } else {
                        String[] cols = rows.get(0).keySet().toArray(new String[0]);
                        model.setColumnIdentifiers(cols);
                        model.setRowCount(0);
                        for (Map<String, Object> row : rows) model.addRow(row.values().toArray());
                    }
                    label.setText("✅ " + title + " — " + rows.size() + " row(s) in " + elapsed + "ms");
                } catch (Exception e) {
                    label.setText("❌ Error: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ── MongoDB Tab ───────────────────────────────────────────────────────────
    private JPanel buildMongoTab() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(SwingUtils.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        btnPanel.setBackground(SwingUtils.BG_PANEL);

        JButton m1Btn = SwingUtils.createSecondaryButton("1️⃣ Donor History ($lookup)");
        JTextField bgField = SwingUtils.createTextField();
        bgField.setText("A+");
        bgField.setPreferredSize(new Dimension(60, 28));
        JPanel m1Panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        m1Panel.setBackground(SwingUtils.BG_PANEL);
        m1Panel.add(m1Btn); m1Panel.add(SwingUtils.createLabel("Blood:")); m1Panel.add(bgField);

        JButton m2Btn = SwingUtils.createSecondaryButton("2️⃣ Requests by Urgency ($group)");
        JButton m3Btn = SwingUtils.createSecondaryButton("3️⃣ Hospital Blood Stats (Multi-stage)");

        btnPanel.add(m1Panel); btnPanel.add(m2Btn); btnPanel.add(m3Btn);

        JTextArea resultArea = new JTextArea(18, 60);
        resultArea.setEditable(false);
        resultArea.setFont(SwingUtils.FONT_MONO);
        resultArea.setBackground(SwingUtils.BG_DARK);
        resultArea.setForeground(SwingUtils.ACCENT_GREEN);
        resultArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel status = SwingUtils.createLabel("Click a query to run it.");
        p.add(btnPanel, BorderLayout.NORTH);
        p.add(status, BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 4));
        centre.setBackground(SwingUtils.BG_PANEL);
        centre.add(status, BorderLayout.NORTH);
        centre.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        p.add(centre, BorderLayout.CENTER);

        m1Btn.addActionListener(e -> runMongoQuery(status, resultArea,
                () -> reportService.getDonorHistory(bgField.getText().trim()),
                "Donor History for " + bgField.getText().trim()));
        m2Btn.addActionListener(e -> runMongoQuery(status, resultArea,
                () -> reportService.getRequestsByUrgency(), "Requests by Urgency Level"));
        m3Btn.addActionListener(e -> runMongoQuery(status, resultArea,
                () -> reportService.getHospitalBloodStats(), "Hospital Blood Statistics"));
        return p;
    }

    private void runMongoQuery(JLabel status, JTextArea area,
                               java.util.concurrent.Callable<List<Document>> supplier, String title) {
        status.setText("Running: " + title + "...");
        long start = System.currentTimeMillis();
        SwingWorker<List<Document>, Void> w = new SwingWorker<>() {
            @Override protected List<Document> doInBackground() throws Exception { return supplier.call(); }
            @Override protected void done() {
                try {
                    List<Document> docs = get();
                    long elapsed = System.currentTimeMillis() - start;
                    StringBuilder sb = new StringBuilder("// " + title + "\n// " + docs.size() + " result(s) in " + elapsed + "ms\n\n");
                    for (Document d : docs) sb.append(d.toJson()).append("\n\n");
                    if (docs.isEmpty()) sb.append("// No documents returned.\n");
                    area.setText(sb.toString());
                    status.setText("✅ " + title + " — " + docs.size() + " result(s) in " + elapsed + "ms");
                } catch (Exception e) {
                    area.setText("Error: " + e.getMessage());
                    status.setText("❌ Error");
                }
            }
        };
        w.execute();
    }

    // ── Custom Console Tab ────────────────────────────────────────────────────
    private JPanel buildConsoleTab() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(SwingUtils.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: DB type selection + run button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topBar.setBackground(SwingUtils.BG_DARK);
        JComboBox<String> dbType = SwingUtils.createComboBox(new String[]{"SQL (Oracle)", "MongoDB"});
        dbType.setPreferredSize(new Dimension(160, 30));
        JLabel collLabel = SwingUtils.createLabel("Collection:");
        JTextField collField = SwingUtils.createTextField();
        collField.setText("bloodRequests");
        collField.setPreferredSize(new Dimension(130, 30));
        collLabel.setVisible(false); collField.setVisible(false);
        dbType.addActionListener(e -> {
            boolean isMongo = dbType.getSelectedIndex() == 1;
            collLabel.setVisible(isMongo); collField.setVisible(isMongo);
        });
        JButton runBtn = SwingUtils.createPrimaryButton("▶ Execute");
        topBar.add(SwingUtils.createLabel("Database:")); topBar.add(dbType);
        topBar.add(collLabel); topBar.add(collField);
        topBar.add(runBtn);

        // Input area
        JTextArea inputArea = new JTextArea(6, 60);
        inputArea.setFont(SwingUtils.FONT_MONO);
        inputArea.setBackground(SwingUtils.BG_DARK);
        inputArea.setForeground(SwingUtils.ACCENT_AMBER);
        inputArea.setCaretColor(Color.WHITE);
        inputArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputArea.setText("SELECT * FROM Donor d JOIN Users u ON d.UserID=u.UserID FETCH FIRST 20 ROWS ONLY");
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SwingUtils.BORDER_COLOR),
                " Query Input ", 0, 0, SwingUtils.FONT_SMALL, SwingUtils.TEXT_SECONDARY));

        // Output area
        JTextArea outputArea = new JTextArea(10, 60);
        outputArea.setEditable(false);
        outputArea.setFont(SwingUtils.FONT_MONO);
        outputArea.setBackground(new Color(10, 12, 22));
        outputArea.setForeground(SwingUtils.ACCENT_GREEN);
        outputArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SwingUtils.BORDER_COLOR),
                " Results ", 0, 0, SwingUtils.FONT_SMALL, SwingUtils.TEXT_SECONDARY));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputScroll, outputScroll);
        split.setDividerLocation(180);
        split.setBackground(SwingUtils.BG_PANEL);

        p.add(topBar, BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);

        runBtn.addActionListener(e -> {
            String query = inputArea.getText().trim();
            if (query.isEmpty()) return;
            long start = System.currentTimeMillis();
            outputArea.setText("Running...\n");
            boolean isMongo = dbType.getSelectedIndex() == 1;
            SwingWorker<String, Void> w = new SwingWorker<>() {
                @Override protected String doInBackground() throws Exception {
                    if (isMongo) {
                        List<Document> docs = reportService.executeCustomMQL(collField.getText().trim(), query);
                        StringBuilder sb = new StringBuilder();
                        for (Document d : docs) sb.append(d.toJson()).append("\n");
                        return sb.toString();
                    } else {
                        List<Map<String, Object>> rows = reportService.executeCustomSQL(query);
                        if (rows.isEmpty()) return "(No rows returned)";
                        StringBuilder sb = new StringBuilder();
                        if (!rows.isEmpty()) {
                            String[] hdrs = rows.get(0).keySet().toArray(new String[0]);
                            sb.append(String.join("\t|\t", hdrs)).append("\n");
                            sb.append("-".repeat(80)).append("\n");
                            for (Map<String, Object> row : rows) {
                                for (Object v : row.values()) sb.append(v).append("\t|\t");
                                sb.append("\n");
                            }
                        }
                        return sb.toString();
                    }
                }
                @Override protected void done() {
                    try {
                        outputArea.setText(get() + "\n\n// Executed in " + (System.currentTimeMillis()-start) + "ms");
                    } catch (Exception ex) {
                        outputArea.setText("ERROR: " + ex.getMessage());
                    }
                }
            };
            w.execute();
        });
        return p;
    }
}
