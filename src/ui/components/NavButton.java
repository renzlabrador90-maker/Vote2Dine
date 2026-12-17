package ui.components;

import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class NavButton extends JButton {
    private boolean isSelected = false;
    private final String icon;

    public NavButton(String text, String icon) {
        super(text);
        this.icon = icon;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(ThemeManager.FONT_BASE);
        setHorizontalAlignment(SwingConstants.LEFT);
        setMargin(new Insets(0, 15, 0, 15));
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (isSelected) {
            g2.setColor(ThemeManager.COLOR_BRAND);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, ThemeManager.RADIUS_MD, ThemeManager.RADIUS_MD));
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(new Color(255, 255, 255, 180)); // Muted white
        }

        FontMetrics fm = g2.getFontMetrics();
        int iconX = 15;
        int textX = 50;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();

        // Draw Icon (placeholder or symbol)
        g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2.drawString(icon, iconX, y);

        // Draw Text
        g2.setFont(ThemeManager.FONT_BASE);
        g2.drawString(getText(), textX, y);

        g2.dispose();
    }
}
