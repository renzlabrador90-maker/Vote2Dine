package ui;

import theme.ThemeManager;
import ui.components.NavButton;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Sidebar extends JPanel {
    private final Consumer<String> onNavigation;
    private final List<NavButton> navButtons = new ArrayList<>();

    public Sidebar(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.COLOR_TEXT_PRIMARY); // Dark background like the image
        setPreferredSize(new Dimension(260, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        initHeader();
        initNav();
    }

    private void initHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 20));
        header.setOpaque(false);

        // Circular Logo
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Circular Background
                g2.setColor(ThemeManager.COLOR_BRAND);
                g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                
                // Draw programmatic fork, plate, and knife logo in crisp, infinite-resolution vector shapes!
                g2.setColor(Color.WHITE);
                
                // 1. Plate (Center)
                // Outer circle
                g2.fill(new Ellipse2D.Double(13.5, 13.5, 18, 18));
                // Gap
                g2.setColor(ThemeManager.COLOR_BRAND);
                g2.fill(new Ellipse2D.Double(15.5, 15.5, 14, 14));
                // Inner center
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(17.5, 17.5, 10, 10));
                
                // 2. Fork (Left)
                // Base block
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(7, 18, 4, 4, 1, 1));
                // Prongs
                g2.fill(new java.awt.geom.Rectangle2D.Double(7, 13, 1, 6));
                g2.fill(new java.awt.geom.Rectangle2D.Double(8.5, 13, 1, 6));
                g2.fill(new java.awt.geom.Rectangle2D.Double(10, 13, 1, 6));
                // Handle
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(8.5, 21, 1.2, 13, 1, 1));
                g2.fill(new Ellipse2D.Double(8.1, 32, 2.0, 2.0));
                
                // 3. Knife (Right)
                // Handle
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(35, 22, 1.2, 12, 1, 1));
                g2.fill(new Ellipse2D.Double(34.6, 32, 2.0, 2.0));
                // Curved Blade
                java.awt.geom.GeneralPath blade = new java.awt.geom.GeneralPath();
                blade.moveTo(35, 21);
                blade.lineTo(35, 13);
                blade.quadTo(37.5, 14, 36.2, 21);
                blade.closePath();
                g2.fill(blade);
                
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(45, 45));
        logo.setOpaque(false);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, -5));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("Vote2Dine");
        title.setFont(ThemeManager.FONT_LG);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Boarding House Meals");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_MUTED);

        titleGroup.add(title);
        titleGroup.add(subtitle);

        header.add(logo);
        header.add(titleGroup);

        // Separator line
        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setOpaque(false);
        topWrapper.add(header, BorderLayout.CENTER);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 30));
        topWrapper.add(sep, BorderLayout.SOUTH);

        add(topWrapper, BorderLayout.NORTH);
    }

    private void initNav() {
        JPanel navContainer = new JPanel();
        navContainer.setLayout(new BoxLayout(navContainer, BoxLayout.Y_AXIS));
        navContainer.setOpaque(false);
        navContainer.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(ThemeManager.FONT_SM);
        menuLabel.setForeground(ThemeManager.COLOR_BRAND);
        menuLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 0));
        navContainer.add(menuLabel);

        addNavItem(navContainer, "Dashboard", "⊞", "DASHBOARD", true);
        addNavItem(navContainer, "Roommates", "👤", "ROOMMATES", false);
        addNavItem(navContainer, "Meal Suggestions", "🍴", "MEALS", false);
        addNavItem(navContainer, "Voting", "☑", "VOTING", false);
        addNavItem(navContainer, "Voting Results", "📊", "RESULTS", false);
        addNavItem(navContainer, "Weekly Planner", "📅", "PLANNER", false);

        add(navContainer, BorderLayout.CENTER);
    }

    private void addNavItem(JPanel container, String label, String icon, String action, boolean active) {
        NavButton btn = new NavButton(label, icon);
        btn.setMaximumSize(new Dimension(230, 50));
        btn.setSelected(active);
        btn.addActionListener(e -> {
            onNavigation.accept(action);
            updateActive(btn);
        });
        navButtons.add(btn);
        container.add(btn);
        container.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void updateActive(NavButton selected) {
        for (NavButton btn : navButtons) {
            btn.setSelected(btn == selected);
        }
    }
}
