package com.blooddonation.ui.dialog;

import com.blooddonation.models.BloodGroup;
import com.blooddonation.services.DonorService;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog for registering a new donor.
 */
public class AddDonorDialog extends JDialog {
    private boolean confirmed = false;
    private final DonorService donorService;

    private final JTextField nameField    = SwingUtils.createTextField();
    private final JTextField ageField     = SwingUtils.createTextField();
    private final JTextField phoneField   = SwingUtils.createTextField();
    private final JTextField emailField   = SwingUtils.createTextField();
    private final JTextField addressField = SwingUtils.createTextField();
    private final JComboBox<String>     genderCombo = SwingUtils.createComboBox(new String[]{"Male", "Female", "Other"});
    private final JComboBox<String>     statusCombo = SwingUtils.createComboBox(
            new String[]{"Available", "Unavailable", "Recently Donated"});
    private JComboBox<String> bloodGroupCombo;
    private List<BloodGroup>  bloodGroups;

    public AddDonorDialog(Frame parent, List<BloodGroup> bloodGroups) {
        super(parent, "Add New Donor", true);
        this.donorService = new DonorService();
        this.bloodGroups  = bloodGroups;
        buildUI();
    }

    private void buildUI() {
        setSize(480, 520);
        SwingUtils.centerOnScreen(this);
        getContentPane().setBackground(SwingUtils.BG_PANEL);
        setLayout(new BorderLayout(0, 0));

        // Title
        JLabel title = new JLabel("  🩸 Register New Donor", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_RED);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SwingUtils.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // Blood groups combo
        String[] bgNames = bloodGroups.stream().map(BloodGroup::getBloodGroupName).toArray(String[]::new);
        bloodGroupCombo = SwingUtils.createComboBox(bgNames);

        addRow(form, gbc, 0, "Full Name:",      nameField);
        addRow(form, gbc, 1, "Age:",             ageField);
        addRow(form, gbc, 2, "Gender:",          genderCombo);
        addRow(form, gbc, 3, "Phone:",           phoneField);
        addRow(form, gbc, 4, "Email:",           emailField);
        addRow(form, gbc, 5, "Address:",         addressField);
        addRow(form, gbc, 6, "Blood Group:",     bloodGroupCombo);
        addRow(form, gbc, 7, "Availability:",    statusCombo);

        add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setBackground(SwingUtils.BG_PANEL);
        JButton saveBtn   = SwingUtils.createPrimaryButton("💾 Save Donor");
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
        int bgIndex = bloodGroupCombo.getSelectedIndex();
        if (bgIndex < 0) { SwingUtils.showError(this, "Select a blood group."); return; }
        int bloodGroupId = bloodGroups.get(bgIndex).getBloodGroupId();
        try {
            donorService.createDonor(
                    nameField.getText().trim(),
                    Integer.parseInt(ageField.getText().trim()),
                    (String) genderCombo.getSelectedItem(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim(),
                    bloodGroupId,
                    (String) statusCombo.getSelectedItem());
            confirmed = true;
            SwingUtils.showSuccess(this, "Donor registered successfully!");
            dispose();
        } catch (NumberFormatException ex) {
            SwingUtils.showError(this, "Age must be a valid number.");
        } catch (Exception ex) {
            SwingUtils.showError(this, ex.getMessage());
        }
    }

    public boolean isConfirmed() { return confirmed; }
}
