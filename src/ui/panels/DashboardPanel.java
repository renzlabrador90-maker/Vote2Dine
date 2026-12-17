package ui.panels;

import model.DataManager;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {
    private final Consumer<String> navigate;
    private JPanel statsRowContainer;
    private JPanel activeRoommatesList;
    private JPanel scheduleContent;
    private JPanel activityContent;
    private JPanel featuredContent;
    private JLabel votingStatusLabel;

    public DashboardPanel(Consumer<String> navigate) {
        this.navigate = navigate;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initContent();
    }

    public void refresh() {
        refreshStats();
        refreshActiveRoommates();
        refreshSchedule();
        refreshRecentActivity();
        refreshFeaturedMeal();
        refreshVotingStatus();
    }

    private void initHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);

        JLabel title = new JLabel("Vote2Dine Dashboard");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Welcome back! Here's your weekly meal voting overview.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);
    }

    private void initContent() {
        JPanel scrollableContent = new JPanel(new GridBagLayout());
        scrollableContent.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // 1. Stats Row Container (15% height)
        statsRowContainer = new JPanel(new GridLayout(1, 4, 20, 0));
        statsRowContainer.setOpaque(false);
        refreshStats();
        
        gbc.gridy = 0;
        gbc.weighty = 0.15;
        gbc.insets = new Insets(0, 0, 15, 0);
        scrollableContent.add(statsRowContainer, gbc);

        // 2. Main Grid Row (42% height)
        JPanel mainGrid = createMainGrid();
        
        gbc.gridy = 1;
        gbc.weighty = 0.42;
        gbc.insets = new Insets(0, 0, 15, 0);
        scrollableContent.add(mainGrid, gbc);

        // 3. Bottom Grid Row (43% height)
        JPanel bottomGrid = createBottomGrid();
        
        gbc.gridy = 2;
        gbc.weighty = 0.43;
        gbc.insets = new Insets(0, 0, 0, 0);
        scrollableContent.add(bottomGrid, gbc);

        JScrollPane scroll = new JScrollPane(scrollableContent);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private void refreshStats() {
        statsRowContainer.removeAll();
        DataManager dm = DataManager.getInstance();
        int daysInMonth = DataManager.getDaysInCurrentMonth();

        int totalRoommates = dm.getRoommates().size();
        int activeRoommates = dm.getActiveRoommateCount();
        int mealSuggestions = dm.getMeals().size();
        int votingSessions = dm.getSessions().size();
        int plannedMeals = dm.getPlannedMealCount();

        statsRowContainer.add(createStatCard("Active Roommates", activeRoommates + "/" + totalRoommates, "👤",
                new Color(219, 234, 254), new Color(37, 99, 235)));
        statsRowContainer.add(createStatCard("Meal Suggestions", String.valueOf(mealSuggestions), "🍴",
                new Color(255, 237, 213), new Color(234, 88, 12)));
        statsRowContainer.add(createStatCard("Voting Sessions", String.valueOf(votingSessions), "☑",
                new Color(243, 232, 255), new Color(147, 51, 234)));
        statsRowContainer.add(createStatCard("Planned Meals", plannedMeals + "/" + daysInMonth, "📅",
                new Color(220, 252, 231), new Color(22, 163, 74)));

        statsRowContainer.revalidate();
        statsRowContainer.repaint();
    }

    private JPanel createStatCard(String title, String value, String icon, Color bg, Color fg) {
        ModernCard card = new ModernCard(ThemeManager.RADIUS_LG);
        card.setLayout(new BorderLayout(15, 0));

        JPanel textGroup = new JPanel(new GridLayout(2, 1));
        textGroup.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(ThemeManager.FONT_SM);
        t.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
        JLabel v = new JLabel(value);
        v.setFont(ThemeManager.FONT_XL);
        v.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        textGroup.add(t);
        textGroup.add(v);

        JPanel iconBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(fg);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(icon, (getWidth() - fm.stringWidth(icon)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        iconBox.setPreferredSize(new Dimension(40, 40));
        iconBox.setOpaque(false);

        card.add(textGroup, BorderLayout.CENTER);
        card.add(iconBox, BorderLayout.EAST);
        return card;
    }

    private JPanel createMainGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.3;
        grid.add(createVotingStatusCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 20, 0, 20);
        grid.add(createFeaturedMealCard(), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.3;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(createActiveRoommatesCard(), gbc);

        return grid;
    }

    private JPanel createVotingStatusCard() {
        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 20));

        JLabel title = new JLabel("☑ Voting Status");
        title.setFont(ThemeManager.FONT_MD);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT));
        content.setOpaque(false);
        votingStatusLabel = new JLabel("● No active session");
        votingStatusLabel.setForeground(ThemeManager.COLOR_TEXT_MUTED);
        content.add(votingStatusLabel);

        ModernButton startBtn = new ModernButton("Start Voting", true);
        startBtn.setPreferredSize(new Dimension(0, 45));
        startBtn.addActionListener(e -> {
            if (navigate != null) {
                navigate.accept("VOTING");
            }
        });

        card.add(title, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.add(startBtn, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createFeaturedMealCard() {
        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("🏆 Meal of the Week");
        title.setFont(ThemeManager.FONT_MD);
        title.setForeground(ThemeManager.COLOR_ACCENT);

        featuredContent = new JPanel(new GridBagLayout());
        featuredContent.setOpaque(false);
        refreshFeaturedMeal();

        card.add(title, BorderLayout.NORTH);
        card.add(featuredContent, BorderLayout.CENTER);
        return card;
    }

    private void refreshFeaturedMeal() {
        if (featuredContent == null) {
            return;
        }
        featuredContent.removeAll();
        DataManager dm = DataManager.getInstance();
        model.Meal featured = dm.getLatestSessionWinner();
        if (featured == null && !dm.getPlannedMeals().isEmpty()) {
            featured = dm.getPlannedMeals().values().iterator().next();
        }

        if (featured != null) {
            featuredContent.setLayout(new BorderLayout(15, 0));
            
            // Build the image component or a vector placeholder
            JComponent imageComp = null;
            if (featured.getImagePath() != null && !featured.getImagePath().isEmpty()) {
                java.io.File file = new java.io.File(featured.getImagePath());
                if (file.isFile()) {
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    if (icon.getIconWidth() > 0) {
                        imageComp = new ui.components.CoverImageComponent(icon.getImage(), ThemeManager.RADIUS_SM);
                        imageComp.setPreferredSize(new Dimension(120, 120)); // Beautifully larger size!
                    }
                }
            }
            if (imageComp == null) {
                // High-quality vector food placeholder matching Design aesthetics
                imageComp = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.COLOR_OVERLAY);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
                        g2.setColor(ThemeManager.COLOR_BRAND);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 48)); // Scaled up font!
                        FontMetrics fm = g2.getFontMetrics();
                        String sym = "🍳";
                        g2.drawString(sym, (getWidth() - fm.stringWidth(sym)) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g2.dispose();
                    }
                };
                imageComp.setPreferredSize(new Dimension(120, 120));
                imageComp.setOpaque(false);
            }
            featuredContent.add(imageComp, BorderLayout.WEST);

            // Details panel (right side)
            JPanel details = new JPanel();
            details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
            details.setOpaque(false);
            
            // Spacing
            details.add(Box.createRigidArea(new Dimension(0, 2)));

            JLabel cat = new JLabel(featured.getCategory().toUpperCase());
            cat.setFont(new Font("SansSerif", Font.BOLD, 11));
            cat.setForeground(ThemeManager.COLOR_BRAND);
            
            JLabel name = new JLabel(featured.getName());
            name.setFont(ThemeManager.FONT_MD);
            name.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
            
            String scheduleLabelText = featured.getScheduleType().name().substring(0, 1).toUpperCase() 
                    + featured.getScheduleType().name().substring(1).toLowerCase();
            JLabel sched = new JLabel("Winner for " + scheduleLabelText);
            sched.setFont(ThemeManager.FONT_SM);
            sched.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

            details.add(cat);
            details.add(Box.createRigidArea(new Dimension(0, 4)));
            details.add(name);
            details.add(Box.createRigidArea(new Dimension(0, 4)));
            details.add(sched);

            featuredContent.add(details, BorderLayout.CENTER);
        } else {
            featuredContent.setLayout(new GridBagLayout());
            JLabel msg = new JLabel("No data yet");
            msg.setFont(ThemeManager.FONT_SM);
            msg.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            featuredContent.add(msg);
        }
        featuredContent.revalidate();
        featuredContent.repaint();
    }

    private void refreshVotingStatus() {
        if (votingStatusLabel == null) {
            return;
        }
        DataManager dm = DataManager.getInstance();
        int sessions = dm.getSessions().size();
        if (sessions == 0) {
            votingStatusLabel.setText("● No completed sessions yet");
            votingStatusLabel.setForeground(ThemeManager.COLOR_TEXT_MUTED);
        } else {
            DataManager.VotingSession latest = dm.getSessions().get(sessions - 1);
            votingStatusLabel.setText("● Last: " + latest.day + " " + latest.type.toLowerCase());
            votingStatusLabel.setForeground(new Color(16, 185, 129));
        }
    }

    private JPanel createActiveRoommatesCard() {
        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("👥 Active Roommates");
        title.setFont(ThemeManager.FONT_MD);

        activeRoommatesList = new JPanel();
        activeRoommatesList.setLayout(new BoxLayout(activeRoommatesList, BoxLayout.Y_AXIS));
        activeRoommatesList.setOpaque(false);

        refreshActiveRoommates();

        JScrollPane scroll = new JScrollPane(activeRoommatesList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(8);

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private void refreshActiveRoommates() {
        if (activeRoommatesList == null) {
            return;
        }
        activeRoommatesList.removeAll();
        boolean anyActive = false;
        for (model.Roommate r : DataManager.getInstance().getRoommates()) {
            if (r.isActive()) {
                anyActive = true;
                
                JPanel itemWrapper = new JPanel(new BorderLayout(12, 0));
                itemWrapper.setOpaque(false);
                itemWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                itemWrapper.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                
                // Draw a beautiful green box badge with single-letter initial
                JPanel avatar = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        
                        // Rectangular box background
                        g2.setColor(ThemeManager.COLOR_BRAND);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        
                        // Bold initial text
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                        FontMetrics fm = g2.getFontMetrics();
                        String initial = r.getName().isEmpty() ? "?" : r.getName().substring(0, 1).toUpperCase();
                        int tx = (getWidth() - fm.stringWidth(initial)) / 2;
                        int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(initial, tx, ty);
                        g2.dispose();
                    }
                };
                avatar.setPreferredSize(new Dimension(28, 38));
                avatar.setOpaque(false);
                
                itemWrapper.add(avatar, BorderLayout.WEST);
                
                JLabel nameLabel = new JLabel(r.getName());
                nameLabel.setFont(ThemeManager.FONT_SM);
                nameLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
                itemWrapper.add(nameLabel, BorderLayout.CENTER);
                
                // Inline status indicator
                JLabel statusDot = new JLabel("●");
                statusDot.setForeground(new Color(16, 185, 129)); // Clean emerald green
                statusDot.setFont(new Font("SansSerif", Font.PLAIN, 12));
                itemWrapper.add(statusDot, BorderLayout.EAST);
                
                activeRoommatesList.add(itemWrapper);
                activeRoommatesList.add(Box.createRigidArea(new Dimension(0, 4)));
            }
        }
        if (!anyActive) {
            JLabel msg = new JLabel("No active roommates");
            msg.setFont(ThemeManager.FONT_SM);
            msg.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            activeRoommatesList.add(msg);
        }
        activeRoommatesList.revalidate();
        activeRoommatesList.repaint();
    }

    private JPanel createBottomGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        grid.add(createScheduleCard());
        grid.add(createRecentActivityCard());

        return grid;
    }

    private JPanel createScheduleCard() {
        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 15));
        card.add(new JLabel("🕒 Upcoming Voting Schedule"), BorderLayout.NORTH);

        scheduleContent = new JPanel();
        scheduleContent.setLayout(new BoxLayout(scheduleContent, BoxLayout.Y_AXIS));
        scheduleContent.setOpaque(false);
        refreshSchedule();

        JScrollPane scroll = new JScrollPane(scheduleContent);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(8);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void refreshSchedule() {
        if (scheduleContent == null) {
            return;
        }
        scheduleContent.removeAll();
        List<String> upcoming = DataManager.getInstance().getUpcomingMealsList(8);

        if (upcoming.isEmpty()) {
            JLabel empty = new JLabel("Nothing scheduled");
            empty.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            scheduleContent.add(empty);
        } else {
            for (String entry : upcoming) {
                JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
                rowPanel.setOpaque(false);
                rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                rowPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

                JLabel bullet = new JLabel();
                bullet.setFont(new Font("SansSerif", Font.PLAIN, 13));
                
                JLabel text = new JLabel();
                text.setFont(ThemeManager.FONT_SM);

                if (entry.contains("All planned")) {
                    bullet.setText("✔");
                    bullet.setForeground(new Color(16, 185, 129)); // Clean emerald green
                    text.setText(entry);
                    text.setForeground(ThemeManager.COLOR_TEXT_MUTED);
                } else {
                    bullet.setText("●");
                    bullet.setForeground(ThemeManager.COLOR_BRAND); // Brand green
                    text.setText(entry);
                    text.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
                }

                rowPanel.add(bullet, BorderLayout.WEST);
                rowPanel.add(text, BorderLayout.CENTER);
                scheduleContent.add(rowPanel);
            }
        }
        scheduleContent.revalidate();
        scheduleContent.repaint();
    }

    private JPanel createRecentActivityCard() {
        ModernCard card = new ModernCard();
        card.setLayout(new BorderLayout(0, 15));
        card.add(new JLabel("🔥 Recent Voting Activity"), BorderLayout.NORTH);

        activityContent = new JPanel();
        activityContent.setLayout(new BoxLayout(activityContent, BoxLayout.Y_AXIS));
        activityContent.setOpaque(false);
        refreshRecentActivity();

        JScrollPane scroll = new JScrollPane(activityContent);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(8);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void refreshRecentActivity() {
        if (activityContent == null) {
            return;
        }
        activityContent.removeAll();
        List<DataManager.VotingSession> recent = DataManager.getInstance().getRecentSessions(5);

        if (recent.isEmpty()) {
            JLabel empty = new JLabel("No recent activity");
            empty.setFont(ThemeManager.FONT_SM);
            empty.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            activityContent.add(empty);
        } else {
            for (DataManager.VotingSession s : recent) {
                JPanel itemWrapper = new JPanel(new BorderLayout(12, 0));
                itemWrapper.setOpaque(false);
                itemWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                itemWrapper.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

                // Small circular activity icon badge
                JPanel iconBadge = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.COLOR_BRAND_LIGHT);
                        g2.fill(new java.awt.geom.Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                        g2.setColor(ThemeManager.COLOR_BRAND);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                        FontMetrics fm = g2.getFontMetrics();
                        String sym = "☑";
                        g2.drawString(sym, (getWidth() - fm.stringWidth(sym)) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g2.dispose();
                    }
                };
                iconBadge.setPreferredSize(new Dimension(32, 32));
                iconBadge.setOpaque(false);
                itemWrapper.add(iconBadge, BorderLayout.WEST);

                JPanel textGroup = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
                textGroup.setOpaque(false);

                String typeName = s.type.substring(0, 1).toUpperCase() + s.type.substring(1).toLowerCase();
                JLabel titleLabel = new JLabel(s.day + " - " + typeName);
                titleLabel.setFont(ThemeManager.FONT_SM);
                titleLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

                JLabel detailLabel = new JLabel("🏆 Winner: " + s.winner.getName() + " (" + s.totalVotes + " votes)");
                detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                detailLabel.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

                textGroup.add(titleLabel);
                textGroup.add(detailLabel);
                itemWrapper.add(textGroup, BorderLayout.CENTER);

                activityContent.add(itemWrapper);
                activityContent.add(Box.createRigidArea(new Dimension(0, 6)));
            }
        }
        activityContent.revalidate();
        activityContent.repaint();
    }
}
