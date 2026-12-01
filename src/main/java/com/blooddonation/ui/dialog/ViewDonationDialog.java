package com.blooddonation.ui.dialog;

import com.blooddonation.models.Donation;
import com.blooddonation.utils.DateUtils;
import com.blooddonation.utils.SwingUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for viewing donation details.
 */
public class ViewDonationDialog extends JDialog {

    public ViewDonationDialog(Frame parent, Donation donation) {
        super(parent, "Donation Details", true);
        buildUI(donation);
    }

    private void buildUI(Donation d) {
        setSize(440, 380);
        SwingUtils.centerOnScreen(this);
        getContentPane().setBackground(SwingUtils.BG_PANEL);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("  💉 Donation Details", JLabel.LEFT);
        title.setFont(SwingUtils.FONT_TITLE);
        title.setForeground(SwingUtils.ACCENT_GREEN);
        title.setOpaque(true);
        title.setBackground(SwingUtils.BG_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 0));
        add(title, BorderLayout.NORTH);

        JPanel info = new JPanel(new GridBagLayout());
        info.setBackground(SwingUtils.BG_PANEL);
        info.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addDetailRow(info, gbc, 0, "Donation ID:",   String.valueOf(d.getDonationId()));
        addDetailRow(info, gbc, 1, "Donor:",          d.getDonorName() != null ? d.getDonorName() : "—");
        addDetailRow(info, gbc, 2, "Blood Group:",    d.getBloodGroupName() != null ? d.getBloodGroupName() : "—");
        addDetailRow(info, gbc, 3, "Hospital:",       d.getHospitalName() != null ? d.getHospitalName() : "—");
        addDetailRow(info, gbc, 4, "Request ID:",     String.valueOf(d.getRequestId()));
        addDetailRow(info, gbc, 5, "Units Donated:",  String.valueOf(d.getUnitsDonated()));
        addDetailRow(info, gbc, 6, "Donation Date:",  DateUtils.formatDateTime(d.getDonationDate()));
        addDetailRow(info, gbc, 7, "Status:",         d.getStatus());
        add(info, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(SwingUtils.BG_PANEL);
        JButton closeBtn = SwingUtils.createSecondaryButton("Close");
        btnPanel.add(closeBtn);
        add(btnPanel, BorderLayout.SOUTH);

        closeBtn.addActionListener(e -> dispose());
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.4;
        JLabel lbl = SwingUtils.createLabel(label);
        lbl.setFont(SwingUtils.FONT_HEADING);
        lbl.setHorizontalAlignment(JLabel.RIGHT);
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        JLabel val = new JLabel(value);
        val.setFont(SwingUtils.FONT_BODY);
        val.setForeground(SwingUtils.TEXT_PRIMARY);
        panel.add(val, gbc);
    }
}
