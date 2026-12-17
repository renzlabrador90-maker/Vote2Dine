package ui.components;

import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernButton extends JButton {
    private boolean isHovered = false;
    private boolean isPrimary;

    public ModernButton(String text, boolean isPrimary) {
        super(text);
        this.isPrimary = isPrimary;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(ThemeManager.FONT_BASE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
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

        Color bg = isPrimary ? ThemeManager.COLOR_BRAND : ThemeManager.COLOR_SURFACE;
        Color fg = isPrimary ? Color.WHITE : ThemeManager.COLOR_TEXT_PRIMARY;
        Color border = isPrimary ? ThemeManager.COLOR_BRAND_DARK : ThemeManager.COLOR_BORDER;

        if (isHovered) {
            bg = isPrimary ? ThemeManager.COLOR_BRAND_DARK : ThemeManager.COLOR_OVERLAY;
            if (!isPrimary) border = ThemeManager.COLOR_BORDER_STRONG;
        }

        // Shadow upgrade on hover
        if (isHovered) {
            g2.setColor(new Color(0, 0, 0, 10));
            g2.fill(new RoundRectangle2D.Float(2, 2, w - 4, h - 2, ThemeManager.RADIUS_MD, ThemeManager.RADIUS_MD));
        }

        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ThemeManager.RADIUS_MD, ThemeManager.RADIUS_MD));

        if (!isPrimary) {
            g2.setColor(border);
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ThemeManager.RADIUS_MD, ThemeManager.RADIUS_MD));
        }

        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}
