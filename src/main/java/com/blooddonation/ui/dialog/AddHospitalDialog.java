package com.blooddonation.ui.dialog;

import com.blooddonation.models.Location;
import com.blooddonation.services.HospitalService;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog for adding a new hospital.
 */
public class AddHospitalDialog extends JDialog {
    private boolean confirmed = false;
    private final HospitalService hospitalService;
    private List<Location> locations;

    private final JTextField nameField    = SwingUtils.createTextField();
    private final JTextField contactField = SwingUtils.createTextField();
    private final JTextField emailField   = SwingUtils.createTextField();
    private final JTextField addressField = SwingUtils.createTextField();
    private JComboBox<String> locationCombo;

    public AddHospitalDialog(Frame parent, List<Location> locations) {
        super(parent, "Add Hospital", true);
        this.hospitalService = new HospitalService();
        this.locations = locations;
        buildUI();
    }

    private void buildUI() {
        setSize(460, 400);
        SwingUtils.centerOnScreen(this);
        getContentPane().setBackground(SwingUtils.BG_PANEL);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("  🏥 Register Hospital", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_TEAL);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SwingUtils.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] locNames = locations.stream()
                .map(l -> l.getCity() + " - " + l.getArea()).toArray(String[]::new);
        locationCombo = SwingUtils.createComboBox(locNames);

        addRow(form, gbc, 0, "Hospital Name:", nameField);
        addRow(form, gbc, 1, "Contact No:",    contactField);
        addRow(form, gbc, 2, "Email:",         emailField);
        addRow(form, gbc, 3, "Address:",       addressField);
        addRow(form, gbc, 4, "Location:",      locationCombo);
        add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setBackground(SwingUtils.BG_PANEL);
        JButton saveBtn   = SwingUtils.createPrimaryButton("💾 Save");
        JButton cancelBtn = SwingUtils.createSecondaryButton("Cancel");
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        add(btnPanel, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lbl = SwingUtils.createLabel(labelText);
        lbl.setHorizontalAlignment(JLabel.RIGHT);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(220, 30));
        form.add(field, gbc);
    }

    private void onSave() {
        int locIdx = locationCombo.getSelectedIndex();
        if (locIdx < 0) { SwingUtils.showError(this, "Select a location."); return; }
        int locationId = locations.get(locIdx).getLocationId();
        try {
            hospitalService.createHospital(
                    nameField.getText().trim(),
                    contactField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim(),
                    locationId);
            confirmed = true;
            SwingUtils.showSuccess(this, "Hospital registered successfully!");
            dispose();
        } catch (Exception ex) {
            SwingUtils.showError(this, ex.getMessage());
        }
    }

    public boolean isConfirmed() { return confirmed; }
}
