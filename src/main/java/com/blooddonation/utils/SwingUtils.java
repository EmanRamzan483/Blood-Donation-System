package com.blooddonation.utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Swing UI utility helpers and design constants.
 */
public class SwingUtils {

    // ── Colour palette ────────────────────────────────────────────────────────
    public static final Color BG_DARK        = new Color(18, 18, 32);
    public static final Color BG_PANEL       = new Color(26, 28, 46);
    public static final Color BG_CARD        = new Color(34, 36, 58);
    public static final Color ACCENT_RED     = new Color(220, 53, 69);
    public static final Color ACCENT_CRIMSON = new Color(157, 0, 36);
    public static final Color ACCENT_TEAL    = new Color(0, 188, 212);
    public static final Color ACCENT_GREEN   = new Color(46, 213, 115);
    public static final Color ACCENT_AMBER   = new Color(255, 186, 8);
    public static final Color TEXT_PRIMARY   = new Color(230, 230, 240);
    public static final Color TEXT_SECONDARY = new Color(160, 160, 185);
    public static final Color TABLE_ALT_ROW  = new Color(40, 42, 65);
    public static final Color TABLE_HDR      = new Color(157, 0, 36);
    public static final Color BORDER_COLOR   = new Color(60, 62, 88);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);

    private SwingUtils() {}

    // ── Component factories ───────────────────────────────────────────────────

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_RED);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_HEADING);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        addHoverEffect(btn, ACCENT_RED, ACCENT_CRIMSON);
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BG_CARD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        addHoverEffect(btn, BG_CARD, new Color(50, 52, 80));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(180, 30, 50));
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        addHoverEffect(btn, new Color(180, 30, 50), new Color(140, 20, 40));
        return btn;
    }

    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(30, 160, 90));
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        addHoverEffect(btn, new Color(30, 160, 90), new Color(20, 120, 65));
        return btn;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        styleTextField(tf);
        return tf;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return cb;
    }

    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setFont(FONT_BODY);
        return lbl;
    }

    public static JLabel createHeading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setFont(FONT_HEADING);
        return lbl;
    }

    public static JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setSelectionBackground(ACCENT_RED);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HDR);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_HEADING);
        header.setReorderingAllowed(false);

        // Alternating row colours
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(FONT_BODY);
                if (sel) {
                    setBackground(ACCENT_RED);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? BG_PANEL : TABLE_ALT_ROW);
                    setForeground(TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
    }

    public static JScrollPane createScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(BG_PANEL);
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return sp;
    }

    public static JPanel createSearchBar(JTextField searchField, JButton searchBtn, JButton clearBtn) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setBackground(BG_PANEL);
        searchField.setPreferredSize(new Dimension(220, 30));
        p.add(createLabel("Search:"));
        p.add(searchField);
        p.add(searchBtn);
        p.add(clearBtn);
        return p;
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmDialog(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirm", JOptionPane.YES_NO_OPTION)
               == JOptionPane.YES_OPTION;
    }

    public static void centerOnScreen(Window w) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        w.setLocation((screen.width - w.getWidth()) / 2, (screen.height - w.getHeight()) / 2);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static void styleTextField(JTextField tf) {
        tf.setBackground(BG_CARD);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private static void addHoverEffect(JButton btn, Color normal, Color hover) {
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(normal); }
        });
    }

    /** Apply dark-theme background recursively to all child components. */
    public static void applyDarkTheme(Container container) {
        container.setBackground(BG_PANEL);
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel) applyDarkTheme((Container) c);
            else if (c instanceof JLabel) ((JLabel) c).setForeground(TEXT_PRIMARY);
        }
    }
}
