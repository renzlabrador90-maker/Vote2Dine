package ui.components;

import theme.ThemeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class IconButton extends JButton {
    public enum IconType {
        EDIT,
        DELETE
    }

    private final IconType type;
    private boolean isHovered = false;
    private boolean isPressed = false;

    public IconButton(IconType type) {
        this.type = type;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(32, 32));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = false;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();

        Color bg;
        Color border;
        Color iconColor;

        if (type == IconType.EDIT) {
            if (isPressed) {
                bg = new Color(209, 250, 229); // Darker brand light
                border = ThemeManager.COLOR_BRAND_DARK;
                iconColor = ThemeManager.COLOR_BRAND_DARK;
            } else if (isHovered) {
                bg = ThemeManager.COLOR_BRAND_LIGHT;
                border = ThemeManager.COLOR_BRAND;
                iconColor = ThemeManager.COLOR_BRAND;
            } else {
                bg = new Color(0, 0, 0, 0); // fully transparent
                border = new Color(0, 0, 0, 0);
                iconColor = ThemeManager.COLOR_TEXT_SECONDARY;
            }
        } else { // DELETE
            if (isPressed) {
                bg = new Color(254, 202, 202); // Darker red light
                border = new Color(220, 38, 38);
                iconColor = new Color(185, 28, 28);
            } else if (isHovered) {
                bg = new Color(254, 242, 242);
                border = new Color(252, 165, 165);
                iconColor = new Color(220, 38, 38);
            } else {
                bg = new Color(254, 242, 242); // Soft reddish tint by default for visibility
                border = new Color(254, 226, 226);
                iconColor = new Color(239, 68, 68);
            }
        }

        // Draw background card shape
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM));

        // Draw border
        if (border.getAlpha() > 0) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM));
        }

        // Draw the vector icon
        g2.setColor(iconColor);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        if (type == IconType.EDIT) {
            // Edit Pencil
            Graphics2D g2Edit = (Graphics2D) g2.create();
            g2Edit.rotate(Math.toRadians(-45), w / 2.0, h / 2.0);
            
            // Pencil body: 4px wide, 10px high
            // tip: triangle at the bottom (y=19 to y=23)
            // eraser: y=9 to 11
            g2Edit.drawRoundRect(14, 9, 4, 10, 1, 1);
            
            Polygon tip = new Polygon();
            tip.addPoint(14, 19);
            tip.addPoint(18, 19);
            tip.addPoint(16, 23);
            g2Edit.drawPolygon(tip);
            
            g2Edit.drawLine(14, 11, 18, 11);
            g2Edit.dispose();
        } else {
            // Delete Trash Can
            // Lid line
            g2.drawLine(7, 10, 25, 10);
            // Handle
            g2.drawRoundRect(13, 7, 6, 3, 1, 1);
            // Body
            g2.drawRoundRect(10, 10, 12, 14, 2, 2);
            // Vertical lines inside body
            g2.drawLine(13, 14, 13, 20);
            g2.drawLine(16, 14, 16, 20);
            g2.drawLine(19, 14, 19, 20);
        }

        g2.dispose();
    }
}
