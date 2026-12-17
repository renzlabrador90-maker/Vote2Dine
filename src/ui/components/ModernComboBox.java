package ui.components;

import theme.ThemeManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;

public class ModernComboBox<E> extends JComboBox<E> {

    public ModernComboBox(E[] items) {
        super(items);
        setOpaque(false);
        setFont(ThemeManager.FONT_BASE);
        setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        setBackground(ThemeManager.COLOR_SURFACE);

        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(8, 12, 8, 12));
                label.setFont(ThemeManager.FONT_BASE);

                if (isSelected) {
                    label.setBackground(ThemeManager.COLOR_BRAND);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(ThemeManager.COLOR_SURFACE);
                    label.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
                }
                return label;
            }
        });

        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton("▼") {
                    @Override
                    public void paint(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.COLOR_TEXT_SECONDARY);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                        FontMetrics fm = g2.getFontMetrics();
                        int x = (getWidth() - fm.stringWidth(getText())) / 2;
                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(getText(), x, y);
                        g2.dispose();
                    }
                };
                btn.setBorder(BorderFactory.createEmptyBorder());
                btn.setContentAreaFilled(false);
                btn.setFocusPainted(false);
                return btn;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(BorderFactory.createLineBorder(ThemeManager.COLOR_BORDER, 1));
                popup.getList().setSelectionBackground(ThemeManager.COLOR_BRAND);
                popup.getList().setSelectionForeground(Color.WHITE);
                return popup;
            }
        });

        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeManager.COLOR_BORDER, 1, true),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));
    }
}
