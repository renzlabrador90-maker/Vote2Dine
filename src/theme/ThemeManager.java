package theme;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ThemeManager {
    public static final Color COLOR_BRAND = new Color(16, 185, 129);      // Green #10B981
    public static final Color COLOR_BRAND_LIGHT = new Color(236, 253, 245); // Mint #ECFDF5
    public static final Color COLOR_BRAND_DARK = new Color(5, 150, 105);

    public static final Color COLOR_ACCENT = new Color(251, 191, 36);     // Yellow #FBBF24
    
    public static final Color COLOR_CANVAS = new Color(249, 250, 251);
    public static final Color COLOR_SURFACE = Color.WHITE;
    public static final Color COLOR_OVERLAY = new Color(243, 244, 246);

    public static final Color COLOR_TEXT_PRIMARY = new Color(31, 41, 55);  // #1F2937
    public static final Color COLOR_TEXT_SECONDARY = new Color(75, 85, 99);
    public static final Color COLOR_TEXT_MUTED = new Color(156, 163, 175);

    public static final Color COLOR_BORDER = new Color(224, 227, 235);
    public static final Color COLOR_BORDER_STRONG = new Color(180, 186, 204);

    public static final int RADIUS_XS = 4;
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int RADIUS_LG = 14;
    public static final int RADIUS_XL = 18;

    public static final Font FONT_BASE = new Font("SansSerif", Font.PLAIN, 15);
    public static final Font FONT_SM = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_MD = new Font("SansSerif", Font.BOLD, 17);
    public static final Font FONT_LG = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_XL = new Font("SansSerif", Font.BOLD, 24);

    public static void applyGlobalTheme() {
        // Set basic Swing defaults to match our theme
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }
}
