package ui.components;

import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ModernCard extends JPanel {
    private int radius;

    public ModernCard() {
        this(ThemeManager.RADIUS_MD);
    }

    public ModernCard(int radius) {
        this.radius = radius;
        setOpaque(false);
        setBackground(ThemeManager.COLOR_SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Shadow
        g2.setColor(new Color(0, 0, 0, 10));
        g2.fill(new RoundRectangle2D.Float(0, 2, w, h - 2, radius, radius));

        // Background
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius));

        // Border
        g2.setColor(ThemeManager.COLOR_BORDER);
        g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius));

        g2.dispose();
    }
}
