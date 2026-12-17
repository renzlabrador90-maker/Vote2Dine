package ui.components;

import theme.ThemeManager;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CoverImageComponent extends JComponent {
    private final Image img;
    private final int radius;

    public CoverImageComponent(Image img, int radius) {
        this.img = img;
        this.radius = radius;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth();
        int h = getHeight();

        // Draw a beautiful soft rounded background first so it fills the box nicely
        g2.setColor(ThemeManager.COLOR_OVERLAY);
        g2.fillRoundRect(0, 0, w, h, radius, radius);

        // Create rounded rectangle clip matching the card borders
        RoundRectangle2D rect = new RoundRectangle2D.Float(0, 0, w, h, radius, radius);
        g2.setClip(rect);

        int imgW = img.getWidth(null);
        int imgH = img.getHeight(null);

        if (imgW > 0 && imgH > 0) {
            double sx = (double) w / imgW;
            double sy = (double) h / imgH;
            double scale = Math.min(sx, sy); // Object-fit: contain scaling so it is NEVER zoomed in or cropped!

            int drawW = (int) (imgW * scale);
            int drawH = (int) (imgH * scale);
            int x = (w - drawW) / 2;
            int y = (h - drawH) / 2;

            g2.drawImage(img, x, y, drawW, drawH, null);
        }
        g2.dispose();
    }
}
