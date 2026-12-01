package com.blooddonation.ui;

import com.blooddonation.database.sql.BloodGroupDAO;
import com.blooddonation.database.sql.BloodRequestDAO;
import com.blooddonation.database.sql.DonorDAO;
import com.blooddonation.models.BloodGroup;
import com.blooddonation.models.BloodRequest;
import com.blooddonation.models.Donation;
import com.blooddonation.models.Donor;
import com.blooddonation.services.DonationService;
import com.blooddonation.ui.dialog.ViewDonationDialog;
import com.blooddonation.utils.DateUtils;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Donation Management Panel.
 */
public class DonationPanel extends JPanel {

    private final DonationService donationService = new DonationService();
    private final DonorDAO donorDAO               = new DonorDAO();
    private final BloodRequestDAO requestDAO       = new BloodRequestDAO();
    private final BloodGroupDAO bgDAO              = new BloodGroupDAO();

    private List<Donor>       donors;
    private List<BloodRequest> requests;
    private List<BloodGroup>  bloodGroups;

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Donation> currentDonations;

    private final JTextField      searchField  = SwingUtils.createTextField();
    private JComboBox<String>     statusFilter;

    private static final String[] COLUMNS = {
        "ID", "Donor", "Blood Group", "Request ID", "Hospital", "Units", "Date", "Status"
    };

    public DonationPanel() {
        setLayout(new BorderLayout());
        setBackground(SwingUtils.BG_PANEL);
        try {
            donors      = donorDAO.getAll();
            requests    = requestDAO.getAll();
            bloodGroups = bgDAO.getAll();
        } catch (Exception e) {
            donors = List.of(); requests = List.of(); bloodGroups = List.of();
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

        JLabel title = new JLabel("💉 Donation Management");
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_GREEN);
        header.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setBackground(SwingUtils.BG_DARK);

        statusFilter = SwingUtils.createComboBox(new String[]{"All", "Pending", "Successful", "Failed", "Declined"});
        statusFilter.setPreferredSize(new Dimension(120, 30));
        searchField.setPreferredSize(new Dimension(180, 30));

        JButton searchBtn = SwingUtils.createSecondaryButton("🔍 Search");
        JButton clearBtn  = SwingUtils.createSecondaryButton("✕");

        filterBar.add(SwingUtils.createLabel("Donor:"));
        filterBar.add(searchField);
        filterBar.add(SwingUtils.createLabel("Status:"));
        filterBar.add(statusFilter);
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);
        header.add(filterBar, BorderLayout.EAST);

        searchBtn.addActionListener(e -> search());
        clearBtn.addActionListener(e -> { searchField.setText(""); statusFilter.setSelectedIndex(0); refresh(); });
        return header;
    }

    private JScrollPane buildTableArea() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        SwingUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return SwingUtils.createScrollPane(table);
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(SwingUtils.BG_DARK);

        JButton recordBtn  = SwingUtils.createPrimaryButton("💉 Record Donation");
        JButton updateBtn  = SwingUtils.createSuccessButton("✅ Mark Successful");
        JButton failBtn    = SwingUtils.createSecondaryButton("❌ Mark Failed");
        JButton declineBtn = SwingUtils.createDangerButton("🚫 Decline");
        JButton viewBtn    = SwingUtils.createSecondaryButton("🔍 Details");
        JButton refreshBtn = SwingUtils.createSecondaryButton("🔄 Refresh");

        bar.add(recordBtn); bar.add(updateBtn); bar.add(failBtn);
        bar.add(declineBtn); bar.add(viewBtn); bar.add(refreshBtn);

        recordBtn.addActionListener(e -> onRecord());
        updateBtn.addActionListener(e -> onUpdateStatus("Successful"));
        failBtn.addActionListener(e -> onUpdateStatus("Failed"));
        declineBtn.addActionListener(e -> onUpdateStatus("Declined"));
        viewBtn.addActionListener(e -> onViewDetails());
        refreshBtn.addActionListener(e -> { try { donors = donorDAO.getAll(); requests = requestDAO.getAll(); } catch (Exception ex) {} refresh(); });
        return bar;
    }

    private void search() {
        String donor  = searchField.getText().trim();
        String status = (String) statusFilter.getSelectedItem();
        SwingWorker<List<Donation>, Void> w = new SwingWorker<>() {
            @Override protected List<Donation> doInBackground() throws Exception {
                return donationService.searchDonations(donor, status);
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(DonationPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    public void refresh() {
        SwingWorker<List<Donation>, Void> w = new SwingWorker<>() {
            @Override protected List<Donation> doInBackground() throws Exception {
                return donationService.getAllDonations();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(DonationPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void populateTable(List<Donation> donations) {
        this.currentDonations = donations;
        tableModel.setRowCount(0);
        for (Donation d : donations) {
            tableModel.addRow(new Object[]{
                d.getDonationId(), d.getDonorName(), d.getBloodGroupName(),
                d.getRequestId(), d.getHospitalName(), d.getUnitsDonated(),
                DateUtils.formatDateTime(d.getDonationDate()), d.getStatus()
            });
        }
    }

    private Donation getSelectedDonation() {
        int row = table.getSelectedRow();
        if (row < 0 || currentDonations == null) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return currentDonations.stream().filter(d -> d.getDonationId() == id).findFirst().orElse(null);
    }

    private void onRecord() {
        if (donors.isEmpty()) { SwingUtils.showError(this, "No donors available."); return; }
        if (requests.isEmpty()) { SwingUtils.showError(this, "No blood requests available."); return; }

        // Build donor combo
        String[] donorNames = donors.stream()
                .map(d -> d.getDonorId() + " - " + d.getUserName() + " (" + d.getBloodGroupName() + ")")
                .toArray(String[]::new);
        JComboBox<String> donorCb = SwingUtils.createComboBox(donorNames);

        String[] reqNames = requests.stream()
                .filter(r -> "Pending".equals(r.getStatus()) || "Partial".equals(r.getStatus()))
                .map(r -> r.getRequestId() + " - " + r.getHospitalName() + " (" + r.getBloodGroupName() + ")")
                .toArray(String[]::new);
        if (reqNames.length == 0) { SwingUtils.showError(this, "No active blood requests."); return; }
        JComboBox<String> reqCb = SwingUtils.createComboBox(reqNames);
        JTextField unitsFld = SwingUtils.createTextField();

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBackground(SwingUtils.BG_PANEL);
        form.add(SwingUtils.createLabel("Donor:")); form.add(donorCb);
        form.add(SwingUtils.createLabel("Request:")); form.add(reqCb);
        form.add(SwingUtils.createLabel("Units:")); form.add(unitsFld);

        int result = JOptionPane.showConfirmDialog(this, form, "Record Donation", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int donorIdx = donorCb.getSelectedIndex();
            int donorId  = donors.get(donorIdx).getDonorId();
            List<BloodRequest> activeReqs = requests.stream()
                    .filter(r -> "Pending".equals(r.getStatus()) || "Partial".equals(r.getStatus()))
                    .toList();
            int reqId    = activeReqs.get(reqCb.getSelectedIndex()).getRequestId();
            int units    = Integer.parseInt(unitsFld.getText().trim());

            SwingWorker<Void, Void> w = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    donationService.recordDonation(donorId, reqId, units); return null;
                }
                @Override protected void done() {
                    try { get(); SwingUtils.showSuccess(DonationPanel.this, "Donation recorded!"); refresh(); }
                    catch (Exception e) { SwingUtils.showError(DonationPanel.this, e.getMessage()); }
                }
            };
            w.execute();
        } catch (NumberFormatException ex) {
            SwingUtils.showError(this, "Units must be a valid number.");
        }
    }

    private void onUpdateStatus(String newStatus) {
        Donation d = getSelectedDonation();
        if (d == null) { SwingUtils.showError(this, "Please select a donation."); return; }
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                donationService.updateDonationStatus(d.getDonationId(), newStatus); return null;
            }
            @Override protected void done() {
                try { get(); refresh(); }
                catch (Exception e) { SwingUtils.showError(DonationPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void onViewDetails() {
        Donation d = getSelectedDonation();
        if (d == null) { SwingUtils.showError(this, "Please select a donation."); return; }
        new ViewDonationDialog((Frame) SwingUtilities.getWindowAncestor(this), d).setVisible(true);
    }
}
