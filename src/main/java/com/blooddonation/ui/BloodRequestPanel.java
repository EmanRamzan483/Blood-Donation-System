package com.blooddonation.ui;

import com.blooddonation.database.sql.BloodGroupDAO;
import com.blooddonation.database.sql.HospitalDAO;
import com.blooddonation.models.BloodGroup;
import com.blooddonation.models.BloodRequest;
import com.blooddonation.models.Hospital;
import com.blooddonation.services.BloodRequestService;
import com.blooddonation.ui.dialog.AddBloodRequestDialog;
import com.blooddonation.utils.DateUtils;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Blood Request Management Panel.
 */
public class BloodRequestPanel extends JPanel {

    private final BloodRequestService requestService = new BloodRequestService();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final BloodGroupDAO bgDAO     = new BloodGroupDAO();

    private List<Hospital>   hospitals;
    private List<BloodGroup> bloodGroups;

    private JTable table;
    private DefaultTableModel tableModel;
    private List<BloodRequest> currentRequests;

    private final JTextField      searchField  = SwingUtils.createTextField();
    private JComboBox<String>     bgFilter;
    private JComboBox<String>     urgencyFilter;
    private JComboBox<String>     statusFilter;

    private static final String[] COLUMNS = {
        "ID", "Hospital", "Blood Group", "Units", "Date", "Urgency", "Status"
    };

    public BloodRequestPanel() {
        setLayout(new BorderLayout());
        setBackground(SwingUtils.BG_PANEL);
        try {
            hospitals   = hospitalDAO.getAll();
            bloodGroups = bgDAO.getAll();
        } catch (Exception e) {
            hospitals = List.of(); bloodGroups = List.of();
        }
        buildUI();
        refresh();
    }

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        add(buildButtonBar(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(SwingUtils.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel title = new JLabel("🚨 Blood Requests");
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_RED);
        header.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filterBar.setBackground(SwingUtils.BG_DARK);

        String[] bgOpts = new String[bloodGroups.size() + 1];
        bgOpts[0] = "All";
        for (int i = 0; i < bloodGroups.size(); i++) bgOpts[i+1] = bloodGroups.get(i).getBloodGroupName();
        bgFilter = SwingUtils.createComboBox(bgOpts);
        bgFilter.setPreferredSize(new Dimension(80, 30));

        urgencyFilter = SwingUtils.createComboBox(new String[]{"All", "Low", "Medium", "High", "Critical"});
        urgencyFilter.setPreferredSize(new Dimension(100, 30));

        statusFilter = SwingUtils.createComboBox(new String[]{"All", "Pending", "Partial", "Completed", "Cancelled"});
        statusFilter.setPreferredSize(new Dimension(110, 30));

        searchField.setPreferredSize(new Dimension(160, 30));

        JButton searchBtn = SwingUtils.createSecondaryButton("🔍");
        JButton clearBtn  = SwingUtils.createSecondaryButton("✕");

        filterBar.add(SwingUtils.createLabel("Hospital:"));
        filterBar.add(searchField);
        filterBar.add(SwingUtils.createLabel("Blood:"));
        filterBar.add(bgFilter);
        filterBar.add(SwingUtils.createLabel("Urgency:"));
        filterBar.add(urgencyFilter);
        filterBar.add(SwingUtils.createLabel("Status:"));
        filterBar.add(statusFilter);
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);
        header.add(filterBar, BorderLayout.EAST);

        searchBtn.addActionListener(e -> search());
        clearBtn.addActionListener(e -> { searchField.setText(""); bgFilter.setSelectedIndex(0); urgencyFilter.setSelectedIndex(0); statusFilter.setSelectedIndex(0); refresh(); });
        return header;
    }

    private JScrollPane buildTableArea() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        SwingUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Colour-code urgency column
        table.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(SwingUtils.BG_PANEL); setForeground(SwingUtils.TEXT_PRIMARY);
                if (!sel) {
                    String urgency = v != null ? v.toString() : "";
                    if ("Critical".equals(urgency)) {
                        setBackground(SwingUtils.ACCENT_RED); setForeground(Color.WHITE);
                    } else if ("High".equals(urgency)) {
                        setBackground(new Color(220, 100, 0)); setForeground(Color.WHITE);
                    } else if ("Medium".equals(urgency)) {
                        setBackground(SwingUtils.ACCENT_AMBER); setForeground(Color.BLACK);
                    } else if ("Low".equals(urgency)) {
                        setBackground(SwingUtils.ACCENT_GREEN); setForeground(Color.BLACK);
                    }
                }
                return this;
            }
        });
        return SwingUtils.createScrollPane(table);
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(SwingUtils.BG_DARK);

        JButton createBtn  = SwingUtils.createPrimaryButton("🚨 Create Request");
        JButton updateBtn  = SwingUtils.createSecondaryButton("🔄 Update Status");
        JButton cancelBtn  = SwingUtils.createDangerButton("❌ Cancel Request");
        JButton donationsBtn = SwingUtils.createSecondaryButton("💉 View Donations");
        JButton refreshBtn = SwingUtils.createSecondaryButton("🔄 Refresh");

        bar.add(createBtn); bar.add(updateBtn); bar.add(cancelBtn); bar.add(donationsBtn); bar.add(refreshBtn);

        createBtn.addActionListener(e -> onCreate());
        updateBtn.addActionListener(e -> onUpdateStatus());
        cancelBtn.addActionListener(e -> onCancel());
        donationsBtn.addActionListener(e -> onViewDonations());
        refreshBtn.addActionListener(e -> refresh());
        return bar;
    }

    private void search() {
        String hospital = searchField.getText().trim();
        String bg       = (String) bgFilter.getSelectedItem();
        String urgency  = (String) urgencyFilter.getSelectedItem();
        String status   = (String) statusFilter.getSelectedItem();
        SwingWorker<List<BloodRequest>, Void> w = new SwingWorker<>() {
            @Override protected List<BloodRequest> doInBackground() throws Exception {
                return requestService.searchRequests(hospital, bg, urgency, status);
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(BloodRequestPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    public void refresh() {
        SwingWorker<List<BloodRequest>, Void> w = new SwingWorker<>() {
            @Override protected List<BloodRequest> doInBackground() throws Exception {
                return requestService.getAllRequests();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(BloodRequestPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void populateTable(List<BloodRequest> requests) {
        this.currentRequests = requests;
        tableModel.setRowCount(0);
        for (BloodRequest r : requests) {
            tableModel.addRow(new Object[]{
                r.getRequestId(), r.getHospitalName(), r.getBloodGroupName(),
                r.getUnitsRequired(), DateUtils.formatDateTime(r.getRequestDate()),
                r.getUrgencyLevel(), r.getStatus()
            });
        }
    }

    private BloodRequest getSelectedRequest() {
        int row = table.getSelectedRow();
        if (row < 0 || currentRequests == null) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return currentRequests.stream().filter(r -> r.getRequestId() == id).findFirst().orElse(null);
    }

    private void onCreate() {
        AddBloodRequestDialog dlg = new AddBloodRequestDialog(
                (Frame) SwingUtilities.getWindowAncestor(this), hospitals, bloodGroups);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) refresh();
    }

    private void onUpdateStatus() {
        BloodRequest req = getSelectedRequest();
        if (req == null) { SwingUtils.showError(this, "Please select a request."); return; }
        String[] opts = {"Pending", "Partial", "Completed", "Cancelled"};
        String chosen = (String) JOptionPane.showInputDialog(this, "New status:", "Update Status",
                JOptionPane.PLAIN_MESSAGE, null, opts, req.getStatus());
        if (chosen == null) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                requestService.updateStatus(req.getRequestId(), chosen); return null;
            }
            @Override protected void done() {
                try { get(); refresh(); }
                catch (Exception e) { SwingUtils.showError(BloodRequestPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void onCancel() {
        BloodRequest req = getSelectedRequest();
        if (req == null) { SwingUtils.showError(this, "Please select a request."); return; }
        if (!SwingUtils.confirmDialog(this, "Cancel this blood request?")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                requestService.cancelRequest(req.getRequestId()); return null;
            }
            @Override protected void done() {
                try { get(); refresh(); }
                catch (Exception e) { SwingUtils.showError(BloodRequestPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void onViewDonations() {
        BloodRequest req = getSelectedRequest();
        if (req == null) { SwingUtils.showError(this, "Please select a request."); return; }
        SwingUtils.showInfo(this, "View donations for request #" + req.getRequestId() +
                "\n(Switch to Donations tab and filter by this request ID)");
    }
}
