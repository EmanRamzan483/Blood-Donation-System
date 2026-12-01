package com.blooddonation.ui;

import com.blooddonation.database.sql.LocationDAO;
import com.blooddonation.models.Hospital;
import com.blooddonation.models.Location;
import com.blooddonation.services.HospitalService;
import com.blooddonation.ui.dialog.AddHospitalDialog;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Hospital Management Panel with full CRUD and search.
 */
public class HospitalPanel extends JPanel {

    private final HospitalService hospitalService = new HospitalService();
    private final LocationDAO locationDAO         = new LocationDAO();
    private List<Location> locations;

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Hospital> currentHospitals;

    private final JTextField searchField = SwingUtils.createTextField();

    private static final String[] COLUMNS = {"ID", "Hospital Name", "Contact", "Email", "City", "Area"};

    public HospitalPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(SwingUtils.BG_PANEL);
        try { locations = locationDAO.getAll(); }
        catch (Exception e) { locations = List.of(); }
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

        JLabel title = new JLabel("🏥 Hospital Management");
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_TEAL);
        header.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setBackground(SwingUtils.BG_DARK);
        searchField.setPreferredSize(new Dimension(220, 30));
        JButton searchBtn = SwingUtils.createSecondaryButton("🔍 Search");
        JButton clearBtn  = SwingUtils.createSecondaryButton("✕");
        filterBar.add(SwingUtils.createLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(searchBtn);
        filterBar.add(clearBtn);
        header.add(filterBar, BorderLayout.EAST);

        searchBtn.addActionListener(e -> search());
        clearBtn.addActionListener(e -> { searchField.setText(""); refresh(); });
        return header;
    }

    private JScrollPane buildTableArea() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        SwingUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return SwingUtils.createScrollPane(table);
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(SwingUtils.BG_DARK);

        JButton addBtn     = SwingUtils.createPrimaryButton("➕ Add Hospital");
        JButton editBtn    = SwingUtils.createSecondaryButton("✏️ Edit");
        JButton deleteBtn  = SwingUtils.createDangerButton("🗑️ Delete");
        JButton reqBtn     = SwingUtils.createSecondaryButton("📋 View Requests");
        JButton refreshBtn = SwingUtils.createSecondaryButton("🔄 Refresh");

        bar.add(addBtn); bar.add(editBtn); bar.add(deleteBtn); bar.add(reqBtn); bar.add(refreshBtn);

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        reqBtn.addActionListener(e -> onViewRequests());
        refreshBtn.addActionListener(e -> refresh());
        return bar;
    }

    private void search() {
        String q = searchField.getText().trim();
        SwingWorker<List<Hospital>, Void> w = new SwingWorker<>() {
            @Override protected List<Hospital> doInBackground() throws Exception { return hospitalService.searchHospitals(q); }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(HospitalPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    public void refresh() {
        SwingWorker<List<Hospital>, Void> w = new SwingWorker<>() {
            @Override protected List<Hospital> doInBackground() throws Exception { return hospitalService.getAllHospitals(); }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { SwingUtils.showError(HospitalPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void populateTable(List<Hospital> hospitals) {
        this.currentHospitals = hospitals;
        tableModel.setRowCount(0);
        for (Hospital h : hospitals) {
            tableModel.addRow(new Object[]{
                h.getHospitalId(), h.getHospitalName(), h.getContactNo(),
                h.getUserEmail(), h.getCity(), h.getArea()
            });
        }
    }

    private Hospital getSelectedHospital() {
        int row = table.getSelectedRow();
        if (row < 0 || currentHospitals == null) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return currentHospitals.stream().filter(h -> h.getHospitalId() == id).findFirst().orElse(null);
    }

    private void onAdd() {
        AddHospitalDialog dlg = new AddHospitalDialog((Frame) SwingUtilities.getWindowAncestor(this), locations);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) refresh();
    }

    private void onEdit() {
        Hospital h = getSelectedHospital();
        if (h == null) { SwingUtils.showError(this, "Please select a hospital."); return; }
        // Simple inline edit dialog using input dialogs for brevity
        String newName = JOptionPane.showInputDialog(this, "Hospital Name:", h.getHospitalName());
        if (newName == null) return;
        String newContact = JOptionPane.showInputDialog(this, "Contact No:", h.getContactNo());
        if (newContact == null) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                hospitalService.updateHospital(h, newName.trim(), newContact.trim(),
                        h.getUserEmail(), h.getUserAddress(), h.getLocationId());
                return null;
            }
            @Override protected void done() {
                try { get(); SwingUtils.showSuccess(HospitalPanel.this, "Hospital updated."); refresh(); }
                catch (Exception e) { SwingUtils.showError(HospitalPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void onDelete() {
        Hospital h = getSelectedHospital();
        if (h == null) { SwingUtils.showError(this, "Please select a hospital."); return; }
        if (!SwingUtils.confirmDialog(this, "Delete " + h.getHospitalName() + "? All related requests will be deleted.")) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                hospitalService.deleteHospital(h.getHospitalId()); return null;
            }
            @Override protected void done() {
                try { get(); SwingUtils.showSuccess(HospitalPanel.this, "Hospital deleted."); refresh(); }
                catch (Exception e) { SwingUtils.showError(HospitalPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    private void onViewRequests() {
        Hospital h = getSelectedHospital();
        if (h == null) { SwingUtils.showError(this, "Please select a hospital."); return; }
        SwingUtils.showInfo(this, "View requests for: " + h.getHospitalName() + "\n(Switch to Blood Requests tab and filter by hospital name)");
    }
}
