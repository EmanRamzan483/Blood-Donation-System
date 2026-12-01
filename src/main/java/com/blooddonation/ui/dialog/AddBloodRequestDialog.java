package com.blooddonation.ui.dialog;

import com.blooddonation.models.BloodGroup;
import com.blooddonation.models.Hospital;
import com.blooddonation.services.BloodRequestService;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog for creating a new blood request.
 */
public class AddBloodRequestDialog extends JDialog {
    private boolean confirmed = false;
    private final BloodRequestService requestService;
    private List<Hospital>   hospitals;
    private List<BloodGroup> bloodGroups;

    private JComboBox<String> hospitalCombo;
    private JComboBox<String> bloodGroupCombo;
    private final JTextField  unitsField   = SwingUtils.createTextField();
    private final JComboBox<String> urgencyCombo = SwingUtils.createComboBox(
            new String[]{"Low", "Medium", "High", "Critical"});

    public AddBloodRequestDialog(Frame parent, List<Hospital> hospitals, List<BloodGroup> bloodGroups) {
        super(parent, "Create Blood Request", true);
        this.requestService = new BloodRequestService();
        this.hospitals      = hospitals;
        this.bloodGroups    = bloodGroups;
        buildUI();
    }

    private void buildUI() {
        setSize(460, 360);
        SwingUtils.centerOnScreen(this);
        getContentPane().setBackground(SwingUtils.BG_PANEL);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("  🚨 Create Blood Request", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_RED);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SwingUtils.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] hospNames = hospitals.stream().map(Hospital::getHospitalName).toArray(String[]::new);
        hospitalCombo = SwingUtils.createComboBox(hospNames);

        String[] bgNames = bloodGroups.stream().map(BloodGroup::getBloodGroupName).toArray(String[]::new);
        bloodGroupCombo = SwingUtils.createComboBox(bgNames);

        addRow(form, gbc, 0, "Hospital:",     hospitalCombo);
        addRow(form, gbc, 1, "Blood Group:",  bloodGroupCombo);
        addRow(form, gbc, 2, "Units Needed:", unitsField);
        addRow(form, gbc, 3, "Urgency:",      urgencyCombo);
        add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setBackground(SwingUtils.BG_PANEL);
        JButton createBtn = SwingUtils.createPrimaryButton("🚨 Create Request");
        JButton cancelBtn = SwingUtils.createSecondaryButton("Cancel");
        btnPanel.add(cancelBtn);
        btnPanel.add(createBtn);
        add(btnPanel, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> onCreate());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lbl = SwingUtils.createLabel(labelText);
        lbl.setHorizontalAlignment(JLabel.RIGHT);
        form.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(220, 32));
        form.add(field, gbc);
    }

    private void onCreate() {
        int hIdx  = hospitalCombo.getSelectedIndex();
        int bgIdx = bloodGroupCombo.getSelectedIndex();
        if (hIdx < 0 || bgIdx < 0) { SwingUtils.showError(this, "Select hospital and blood group."); return; }
        try {
            int units = Integer.parseInt(unitsField.getText().trim());
            requestService.createRequest(
                    hospitals.get(hIdx).getHospitalId(),
                    bloodGroups.get(bgIdx).getBloodGroupId(),
                    units,
                    (String) urgencyCombo.getSelectedItem());
            confirmed = true;
            SwingUtils.showSuccess(this, "Blood request created! Eligible donors have been notified.");
            dispose();
        } catch (NumberFormatException ex) {
            SwingUtils.showError(this, "Units must be a positive integer.");
        } catch (Exception ex) {
            SwingUtils.showError(this, ex.getMessage());
        }
    }

    public boolean isConfirmed() { return confirmed; }
}
