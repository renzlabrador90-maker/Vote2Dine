package ui.components;

import theme.ThemeManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class ModernTextArea extends JTextArea {
    private boolean isFocused = false;

    public ModernTextArea() {
        this("");
    }

    public ModernTextArea(String text) {
        this(text, 0, 0);
    }

    public ModernTextArea(int rows, int columns) {
        this("", rows, columns);
    }

    public ModernTextArea(String text, int rows, int columns) {
        super(text, rows, columns);
        setOpaque(false);
        setFont(ThemeManager.FONT_BASE);
        setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        setCaretColor(ThemeManager.COLOR_TEXT_PRIMARY);
        setLineWrap(true);
        setWrapStyleWord(true);
        setBorder(new EmptyBorder(8, 12, 8, 12));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Background
        g2.setColor(ThemeManager.COLOR_SURFACE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);

        // Border
        Color border = isFocused ? ThemeManager.COLOR_BRAND : ThemeManager.COLOR_BORDER;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(isFocused ? 1.5f : 1.0f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);

        g2.dispose();
        super.paintComponent(g);
    }
}
