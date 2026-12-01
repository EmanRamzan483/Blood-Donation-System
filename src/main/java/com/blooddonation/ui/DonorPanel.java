package com.blooddonation.ui;

import com.blooddonation.database.sql.BloodGroupDAO;
import com.blooddonation.models.BloodGroup;
import com.blooddonation.models.Donor;
import com.blooddonation.services.DonorService;
import com.blooddonation.services.DonationService;
import com.blooddonation.ui.dialog.AddDonorDialog;
import com.blooddonation.ui.dialog.EditDonorDialog;
import com.blooddonation.utils.DateUtils;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Donor Management Panel with full CRUD and search.
 */
public class DonorPanel extends JPanel {

    private final DonorService donorService    = new DonorService();
    private final DonationService donationService = new DonationService();
    private final BloodGroupDAO bgDAO          = new BloodGroupDAO();
    private List<BloodGroup>   bloodGroups;

    private JTable     table;
    private DefaultTableModel tableModel;
    private List<Donor> currentDonors;

    private final JTextField searchField      = SwingUtils.createTextField();
    private JComboBox<String> bgFilter;
    private JComboBox<String> statusFilter;

    private static final String[] COLUMNS = {
        "ID", "Name", "Blood Group", "Status", "Last Donation", "Phone", "Email"
    };

    public DonorPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(SwingUtils.BG_PANEL);
        try { bloodGroups = bgDAO.getAll(); }
        catch (Exception e) { bloodGroups = List.of(); }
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

        JLabel title = SwingUtils.createHeading("🩸 Donor Management");
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_RED);
        header.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setBackground(SwingUtils.BG_DARK);

        String[] bgOpts = new String[bloodGroups.size() + 1];
        bgOpts[0] = "All";
        for (int i = 0; i < bloodGroups.size(); i++) bgOpts[i+1] = bloodGroups.get(i).getBloodGroupName();
        bgFilter = SwingUtils.createComboBox(bgOpts);
        bgFilter.setPreferredSize(new Dimension(90, 30));

        statusFilter = SwingUtils.createComboBox(new String[]{"All", "Available", "Unavailable", "Recently Donated"});
        statusFilter.setPreferredSize(new Dimension(150, 30));

        searchField.setPreferredSize(new Dimension(180, 30));
        JButton searchBtn = SwingUtils.createSecondaryButton("🔍 Search");
        JButton clearBtn  = SwingUtils.createSecondaryButton("✕");

        filterBar.add(SwingUtils.createLabel("Name:"));
        filterBar.add(searchField);
        filterBar.add(SwingUtils.createLabel("Blood:"));
        filterBar.add(bgFilter);
        filterBar.add(SwingUtils.createLabel("Status:"));
        filterBar.add(statusFilter);
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);
        header.add(filterBar, BorderLayout.EAST);

        searchBtn.addActionListener(e -> search());
        clearBtn.addActionListener(e -> { searchField.setText(""); bgFilter.setSelectedIndex(0); statusFilter.setSelectedIndex(0); refresh(); });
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
        table.getColumnModel().getColumn(2).setMaxWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return SwingUtils.createScrollPane(table);
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(SwingUtils.BG_DARK);

        JButton addBtn     = SwingUtils.createPrimaryButton("➕ Add Donor");
        JButton editBtn    = SwingUtils.createSecondaryButton("✏️ Edit");
        JButton deleteBtn  = SwingUtils.createDangerButton("🗑️ Delete");
        JButton historyBtn = SwingUtils.createSecondaryButton("📋 View History");
        JButton refreshBtn = SwingUtils.createSecondaryButton("🔄 Refresh");

        bar.add(addBtn);
        bar.add(editBtn);
        bar.add(deleteBtn);
        bar.add(historyBtn);
        bar.add(refreshBtn);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        historyBtn.addActionListener(e -> onViewHistory());
        refreshBtn.addActionListener(e -> refresh());
        return bar;
    }

    private void search() {
        String name   = searchField.getText().trim();
        String bg     = (String) bgFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<>() {
            @Override protected List<Donor> doInBackground() throws Exception {
                return donorService.searchDonors(name, bg, status);
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(DonorPanel.this, "Search error: " + e.getMessage()); }
            }
        };
        worker.execute();
    }

    public void refresh() {
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<>() {
            @Override protected List<Donor> doInBackground() throws Exception {
                return donorService.getAllDonors();
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(DonorPanel.this, "Load error: " + e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Donor> donors) {
        this.currentDonors = donors;
        tableModel.setRowCount(0);
        for (Donor d : donors) {
            tableModel.addRow(new Object[]{
                d.getDonorId(),
                d.getUserName(),
                d.getBloodGroupName(),
                d.getAvailabilityStatus(),
                DateUtils.formatDate(d.getLastDonationDate()),
                d.getUserPhone(),
                d.getUserEmail()
            });
        }
    }

    private int getSelectedDonorId() {
        int row = table.getSelectedRow();
        if (row < 0) { SwingUtils.showError(this, "Please select a donor."); return -1; }
        return (int) tableModel.getValueAt(row, 0);
    }

    private Donor getSelectedDonor() {
        int row = table.getSelectedRow();
        if (row < 0 || currentDonors == null) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return currentDonors.stream().filter(d -> d.getDonorId() == id).findFirst().orElse(null);
    }

    private void onAdd() {
        AddDonorDialog dlg = new AddDonorDialog((Frame) SwingUtilities.getWindowAncestor(this), bloodGroups);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) refresh();
    }

    private void onEdit() {
        Donor donor = getSelectedDonor();
        if (donor == null) { SwingUtils.showError(this, "Please select a donor."); return; }
        EditDonorDialog dlg = new EditDonorDialog((Frame) SwingUtilities.getWindowAncestor(this), donor, bloodGroups);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) refresh();
    }

    private void onDelete() {
        int id = getSelectedDonorId();
        if (id < 0) return;
        if (!SwingUtils.confirmDialog(this, "Delete this donor? This action cannot be undone.")) return;
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                donorService.deleteDonor(id); return null;
            }
            @Override protected void done() {
                try { get(); SwingUtils.showSuccess(DonorPanel.this, "Donor deleted."); refresh(); }
                catch (Exception e) { SwingUtils.showError(DonorPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void onViewHistory() {
        Donor donor = getSelectedDonor();
        if (donor == null) { SwingUtils.showError(this, "Please select a donor."); return; }
        SwingWorker<java.util.List<com.blooddonation.models.Donation>, Void> worker = new SwingWorker<>() {
            @Override protected java.util.List<com.blooddonation.models.Donation> doInBackground() throws Exception {
                return donationService.getDonationsByDonor(donor.getDonorId());
            }
            @Override protected void done() {
                try {
                    java.util.List<com.blooddonation.models.Donation> list = get();
                    showHistoryDialog(donor.getUserName(), list);
                } catch (Exception e) { SwingUtils.showError(DonorPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void showHistoryDialog(String donorName, java.util.List<com.blooddonation.models.Donation> list) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), donorName + " — Donation History", true);
        dlg.setSize(600, 350);
        SwingUtils.centerOnScreen(dlg);
        dlg.getContentPane().setBackground(SwingUtils.BG_PANEL);
        String[] cols = {"Donation ID", "Request ID", "Hospital", "Units", "Date", "Status"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; }};
        for (com.blooddonation.models.Donation d : list) {
            m.addRow(new Object[]{d.getDonationId(), d.getRequestId(), d.getHospitalName(), d.getUnitsDonated(), DateUtils.formatDateTime(d.getDonationDate()), d.getStatus()});
        }
        JTable t = new JTable(m);
        SwingUtils.styleTable(t);
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No donation history found.", JLabel.CENTER);
            empty.setForeground(SwingUtils.TEXT_SECONDARY);
            dlg.add(empty);
        } else {
            dlg.add(SwingUtils.createScrollPane(t));
        }
        dlg.setVisible(true);
    }
}
