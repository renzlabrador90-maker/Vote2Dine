package ui.components;

import theme.ThemeManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ModernDialog extends JDialog {
    private boolean confirmed = false;
    private Object selectedValue = null;
    private int selectedOptionIndex = -1;

    public ModernDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        // Root styling
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(ThemeManager.COLOR_CANVAS);
        root.setBorder(new EmptyBorder(25, 25, 25, 25));
        setContentPane(root);
    }

    public static void showMessage(Component parent, String message, String title) {
        Window owner = getWindowOwner(parent);
        ModernDialog dialog = new ModernDialog(owner, title);

        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setOpaque(false);

        JLabel iconLabel = new JLabel("ℹ️");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        body.add(iconLabel, BorderLayout.WEST);

        JLabel textLabel = new JLabel("<html><body style='width: 300px;'>" + message + "</body></html>");
        textLabel.setFont(ThemeManager.FONT_BASE);
        textLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        body.add(textLabel, BorderLayout.CENTER);

        dialog.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);

        ModernButton okBtn = new ModernButton("OK", true);
        okBtn.setPreferredSize(new Dimension(100, 36));
        okBtn.addActionListener(e -> dialog.dispose());
        footer.add(okBtn);

        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static boolean showConfirm(Component parent, String message, String title) {
        Window owner = getWindowOwner(parent);
        ModernDialog dialog = new ModernDialog(owner, title);

        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setOpaque(false);

        JLabel iconLabel = new JLabel("❓");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        body.add(iconLabel, BorderLayout.WEST);

        JLabel textLabel = new JLabel("<html><body style='width: 300px;'>" + message + "</body></html>");
        textLabel.setFont(ThemeManager.FONT_BASE);
        textLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        body.add(textLabel, BorderLayout.CENTER);

        dialog.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());

        ModernButton okBtn = new ModernButton("OK", true);
        okBtn.setPreferredSize(new Dimension(100, 36));
        okBtn.addActionListener(e -> {
            dialog.confirmed = true;
            dialog.dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);

        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return dialog.confirmed;
    }

    public static boolean showConfirmPanel(Component parent, JPanel panel, String title) {
        Window owner = getWindowOwner(parent);
        ModernDialog dialog = new ModernDialog(owner, title);

        panel.setBackground(ThemeManager.COLOR_CANVAS);
        setOpaqueRecursive(panel, false);

        dialog.add(panel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());

        ModernButton okBtn = new ModernButton("OK", true);
        okBtn.setPreferredSize(new Dimension(100, 36));
        okBtn.addActionListener(e -> {
            dialog.confirmed = true;
            dialog.dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);

        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return dialog.confirmed;
    }

    public static Object showInputDialog(Component parent, String message, String title, Object[] options, Object initialOption) {
        Window owner = getWindowOwner(parent);
        ModernDialog dialog = new ModernDialog(owner, title);

        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setOpaque(false);

        JLabel textLabel = new JLabel("<html><body>" + message + "</body></html>");
        textLabel.setFont(ThemeManager.FONT_BASE);
        textLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        body.add(textLabel, BorderLayout.NORTH);

        ModernComboBox<Object> combo = new ModernComboBox<>(options);
        if (initialOption != null) {
            combo.setSelectedItem(initialOption);
        }
        body.add(combo, BorderLayout.CENTER);

        dialog.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);

        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.setPreferredSize(new Dimension(100, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());

        ModernButton okBtn = new ModernButton("OK", true);
        okBtn.setPreferredSize(new Dimension(100, 36));
        okBtn.addActionListener(e -> {
            dialog.selectedValue = combo.getSelectedItem();
            dialog.dispose();
        });

        footer.add(cancelBtn);
        footer.add(okBtn);

        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return dialog.selectedValue;
    }

    public static int showOptionDialog(Component parent, String message, String title, Object[] options, Object defaultOption) {
        Window owner = getWindowOwner(parent);
        ModernDialog dialog = new ModernDialog(owner, title);

        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setOpaque(false);

        JLabel iconLabel = new JLabel("⚡");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        body.add(iconLabel, BorderLayout.WEST);

        JLabel textLabel = new JLabel("<html><body style='width: 320px;'>" + message + "</body></html>");
        textLabel.setFont(ThemeManager.FONT_BASE);
        textLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        body.add(textLabel, BorderLayout.CENTER);

        dialog.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);

        for (int i = 0; i < options.length; i++) {
            final int index = i;
            boolean isDefault = options[i].equals(defaultOption);
            ModernButton btn = new ModernButton(options[i].toString(), isDefault);
            btn.setPreferredSize(new Dimension(100, 36));
            btn.addActionListener(e -> {
                dialog.selectedOptionIndex = index;
                dialog.dispose();
            });
            footer.add(btn);
        }

        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return dialog.selectedOptionIndex;
    }

    private static Window getWindowOwner(Component parent) {
        if (parent == null) return null;
        if (parent instanceof Window) return (Window) parent;
        return getWindowOwner(parent.getParent());
    }

    private static void setOpaqueRecursive(Component comp, boolean opaque) {
        if (comp instanceof JPanel) {
            ((JPanel) comp).setOpaque(opaque);
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                setOpaqueRecursive(child, opaque);
            }
        }
    }
}
