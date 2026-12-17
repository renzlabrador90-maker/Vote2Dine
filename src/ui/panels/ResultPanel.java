package ui.panels;

import election.IRVElectionManager;
import model.DataManager;
import model.Meal;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class ResultPanel extends JPanel {
    private final IRVElectionManager manager;
    private final Consumer<String> navigate;
    private JPanel sessionsList;
    private JPanel mainContent;
    private DataManager.VotingSession selectedSession;

    public ResultPanel(IRVElectionManager manager, Consumer<String> navigate) {
        this.manager = manager;
        this.navigate = navigate;
        setLayout(new BorderLayout(30, 0));
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initSidebar();
        initMainArea();

        refresh();
    }

    public void refresh() {
        List<DataManager.VotingSession> sessions = DataManager.getInstance().getSessions();
        if (selectedSession == null && !sessions.isEmpty()) {
            selectedSession = sessions.get(0);
        }
        refreshSessions();
        refreshResults(selectedSession);
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        textGroup.setOpaque(false);

        JLabel title = new JLabel("Voting Results");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Summary and voting statistics of roommate preferences.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        textGroup.add(title);
        textGroup.add(subtitle);
        header.add(textGroup, BorderLayout.WEST);

        ModernButton newBtn = new ModernButton("Start New Session", true);
        newBtn.setPreferredSize(new Dimension(170, 38));
        newBtn.setBackground(new Color(234, 88, 12));
        newBtn.addActionListener(e -> {
            if (navigate != null) {
                navigate.accept("VOTING");
            }
        });
        header.add(newBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 15));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(300, 0));

        JLabel title = new JLabel("COMPLETED SESSIONS");
        title.setFont(ThemeManager.FONT_SM);
        title.setForeground(ThemeManager.COLOR_TEXT_MUTED);
        sidebar.add(title, BorderLayout.NORTH);

        sessionsList = new JPanel();
        sessionsList.setLayout(new BoxLayout(sessionsList, BoxLayout.Y_AXIS));
        sessionsList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(sessionsList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        sidebar.add(scroll, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
    }

    private void initMainArea() {
        mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        JScrollPane scroll = new JScrollPane(mainContent);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }

    private void refreshSessions() {
        sessionsList.removeAll();
        List<DataManager.VotingSession> sessions = DataManager.getInstance().getSessions();

        for (DataManager.VotingSession s : sessions) {
            boolean isSel = s == selectedSession;
            JPanel item = new JPanel(new BorderLayout(10, 5));
            item.setOpaque(true);

            if (isSel) {
                item.setBackground(new Color(236, 253, 245)); // Soft emerald theme background
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.COLOR_BRAND, 2),
                        BorderFactory.createEmptyBorder(14, 14, 14, 14)));
            } else {
                item.setBackground(Color.WHITE);
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ThemeManager.COLOR_BORDER),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            }
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

            JLabel day = new JLabel(s.day);
            day.setFont(ThemeManager.FONT_MD);
            day.setForeground(isSel ? ThemeManager.COLOR_BRAND : ThemeManager.COLOR_TEXT_PRIMARY);

            JLabel info = new JLabel(s.type + " — 🏆 " + s.winner.getName());
            info.setFont(ThemeManager.FONT_SM);
            info.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

            item.add(day, BorderLayout.NORTH);
            item.add(info, BorderLayout.CENTER);

            JLabel status = new JLabel("Done");
            status.setFont(ThemeManager.FONT_SM);
            status.setForeground(new Color(16, 185, 129));
            item.add(status, BorderLayout.EAST);

            item.setCursor(new Cursor(Cursor.HAND_CURSOR));
            item.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    refreshResults(s);
                    refreshSessions(); // Trigger list border re-render
                }
            });

            sessionsList.add(item);
            sessionsList.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (sessions.isEmpty()) {
            JLabel msg = new JLabel("No completed sessions yet");
            msg.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            sessionsList.add(msg);
        }

        sessionsList.revalidate();
        sessionsList.repaint();
    }

    private void refreshResults(DataManager.VotingSession session) {
        this.selectedSession = session;
        mainContent.removeAll();

        if (session == null) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            JLabel l = new JLabel("Select a session from the sidebar to view results");
            l.setFont(ThemeManager.FONT_LG);
            l.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            empty.add(l);
            mainContent.add(empty);
        } else {
            showActualResult(session);
        }

        mainContent.revalidate();
        mainContent.repaint();
    }

    private void showActualResult(DataManager.VotingSession s) {
        // 1. Balanced Winning Meal Card
        ModernCard winnerCard = new ModernCard(ThemeManager.RADIUS_MD);
        winnerCard.setLayout(new BorderLayout(25, 0));
        winnerCard.setBackground(new Color(255, 251, 235)); // Sleek warm gold background
        winnerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(251, 191, 36), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        winnerCard.setMaximumSize(new Dimension(750, 170));
        winnerCard.setPreferredSize(new Dimension(750, 170));
        winnerCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Load winning meal image beautifully alongside details using our
        // CoverImageComponent
        JComponent imgComp = null;
        if (s.winner.getImagePath() != null && !s.winner.getImagePath().isEmpty()) {
            File imageFile = new File(s.winner.getImagePath());
            if (imageFile.isFile()) {
                ImageIcon imgIcon = new ImageIcon(imageFile.getAbsolutePath());
                if (imgIcon.getIconWidth() > 0) {
                    imgComp = new ui.components.CoverImageComponent(imgIcon.getImage(), ThemeManager.RADIUS_SM);
                    imgComp.setPreferredSize(new Dimension(200, 130));
                }
            }
        }

        if (imgComp == null) {
            // High-quality modern vector food placeholder
            imgComp = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ThemeManager.COLOR_OVERLAY);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
                    g2.setColor(ThemeManager.COLOR_TEXT_MUTED);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 40));
                    FontMetrics fm = g2.getFontMetrics();
                    String emoji = "🍲";
                    g2.drawString(emoji, (getWidth() - fm.stringWidth(emoji)) / 2,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            };
            imgComp.setPreferredSize(new Dimension(200, 130));
            imgComp.setOpaque(false);
        }

        JPanel winnerInfo = new JPanel();
        winnerInfo.setLayout(new BoxLayout(winnerInfo, BoxLayout.Y_AXIS));
        winnerInfo.setOpaque(false);

        JLabel sub = new JLabel("🏆 WINNING MEAL");
        sub.setForeground(new Color(234, 88, 12));
        sub.setFont(ThemeManager.FONT_SM);

        JLabel name = new JLabel(s.winner.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 24));
        name.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel category = new JLabel("🏷 " + s.winner.getCategory());
        category.setFont(ThemeManager.FONT_SM);
        category.setForeground(ThemeManager.COLOR_BRAND);

        JLabel desc = new JLabel(s.winner.getDescription());
        desc.setFont(ThemeManager.FONT_SM);
        desc.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        winnerInfo.add(sub);
        winnerInfo.add(Box.createRigidArea(new Dimension(0, 4)));
        winnerInfo.add(name);
        winnerInfo.add(Box.createRigidArea(new Dimension(0, 2)));
        winnerInfo.add(category);
        winnerInfo.add(Box.createRigidArea(new Dimension(0, 6)));
        winnerInfo.add(desc);

        winnerCard.add(imgComp, BorderLayout.WEST);
        winnerCard.add(winnerInfo, BorderLayout.CENTER);
        mainContent.add(winnerCard);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));

        // 2. Stats Grid (2 Columns: Competing Meals and Votes Cast)
        JPanel stats = new JPanel(new GridLayout(1, 2, 20, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(750, 80));
        stats.setPreferredSize(new Dimension(750, 80));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        stats.add(createSummaryCard(String.valueOf(s.candidateCount), "Competing Meals"));
        stats.add(createSummaryCard(String.valueOf(s.totalVotes), "Total Votes Cast"));
        mainContent.add(stats);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));

        // 3. Voting Tally Card (Sleek Horizontal Preference Breakdown)
        ModernCard tallyCard = new ModernCard(ThemeManager.RADIUS_MD);
        tallyCard.setLayout(new BorderLayout(0, 15));
        tallyCard.setMaximumSize(new Dimension(750, 320)); // Limit card size for a cleaner look
        tallyCard.setPreferredSize(new Dimension(750, 280));
        tallyCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tallyTitle = new JLabel("📊 Voting Tally (Preference Breakdown)");
        tallyTitle.setFont(ThemeManager.FONT_MD);
        tallyTitle.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        tallyCard.add(tallyTitle, BorderLayout.NORTH);

        JPanel tallyList = new JPanel();
        tallyList.setLayout(new BoxLayout(tallyList, BoxLayout.Y_AXIS));
        tallyList.setOpaque(false);

        if (s.eliminationLog != null && !s.eliminationLog.isEmpty()) {
            String round1 = s.eliminationLog.get(0);
            if (round1.contains("Round 1:")) {
                String data = round1.substring(round1.indexOf("Round 1:") + "Round 1:".length()).trim();
                Pattern pattern = Pattern.compile("([\\w\\s\\-]+)\\s*\\((\\d+)\\)");
                Matcher matcher = pattern.matcher(data);

                boolean hasCandidates = false;
                while (matcher.find()) {
                    hasCandidates = true;
                    String cName = matcher.group(1).trim();
                    int votes = Integer.parseInt(matcher.group(2));
                    double percentage = s.totalVotes > 0 ? (double) votes / s.totalVotes : 0.0;

                    JPanel row = new JPanel(new GridBagLayout());
                    row.setOpaque(false);
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                    row.setPreferredSize(new Dimension(710, 40));
                    row.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                    GridBagConstraints rGbc = new GridBagConstraints();
                    rGbc.fill = GridBagConstraints.VERTICAL;
                    rGbc.anchor = GridBagConstraints.WEST;
                    rGbc.gridy = 0;

                    // 1. Meal Name Label
                    JLabel cLabel = new JLabel(cName);
                    cLabel.setFont(ThemeManager.FONT_MD);
                    cLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
                    cLabel.setPreferredSize(new Dimension(160, 30));
                    cLabel.setMinimumSize(new Dimension(160, 30));
                    cLabel.setMaximumSize(new Dimension(160, 30));

                    rGbc.gridx = 0;
                    rGbc.weightx = 0.0;
                    row.add(cLabel, rGbc);

                    // 2. Progress Bar (Slightly wider for better visibility, e.g., 300px)
                    Color fillColor = cName.equalsIgnoreCase(s.winner.getName()) ? ThemeManager.COLOR_BRAND
                            : new Color(156, 163, 175);
                    VoteProgressBar bar = new VoteProgressBar(percentage, fillColor);
                    bar.setPreferredSize(new Dimension(300, 14));
                    bar.setMinimumSize(new Dimension(300, 14));
                    bar.setMaximumSize(new Dimension(300, 14));

                    rGbc.gridx = 1;
                    rGbc.weightx = 0.0;
                    rGbc.insets = new Insets(0, 15, 0, 15);
                    row.add(bar, rGbc);

                    // 3. Count / Percentage Label
                    JLabel countLabel = new JLabel(votes + " (" + (int) (percentage * 100) + "%)");
                    countLabel.setFont(ThemeManager.FONT_SM);
                    countLabel.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

                    rGbc.gridx = 2;
                    rGbc.weightx = 1.0;
                    rGbc.insets = new Insets(0, 0, 0, 0);
                    row.add(countLabel, rGbc);

                    tallyList.add(row);
                }

                if (!hasCandidates) {
                    tallyList.add(new JLabel("No detailed tally data found."));
                }
            } else {
                tallyList.add(new JLabel("No voting tally data available for this session."));
            }
        } else {
            tallyList.add(new JLabel("No voting log found."));
        }

        // Add vertical glue to absorb excess space and keep rows neatly at the top!
        tallyList.add(Box.createVerticalGlue());

        tallyCard.add(tallyList, BorderLayout.CENTER);
        mainContent.add(tallyCard);
    }

    private JPanel createSummaryCard(String val, String label) {
        ModernCard c = new ModernCard(ThemeManager.RADIUS_MD);
        c.setLayout(new GridLayout(2, 1));
        JLabel v = new JLabel(val);
        v.setFont(ThemeManager.FONT_XL);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        v.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        JLabel l = new JLabel(label);
        l.setFont(ThemeManager.FONT_SM);
        l.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        c.add(v);
        c.add(l);
        return c;
    }

    // Custom anti-aliased horizontal progress bar component
    private static class VoteProgressBar extends JComponent {
        private final double percentage;
        private final Color fillColor;

        public VoteProgressBar(double percentage, Color fillColor) {
            this.percentage = percentage;
            this.fillColor = fillColor;
            setPreferredSize(new Dimension(300, 14));
            setMaximumSize(new Dimension(300, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // Draw track with a sleek light gray
            g2.setColor(new Color(243, 244, 246));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
            // Draw fill progress
            g2.setColor(fillColor);
            int fillWidth = (int) (getWidth() * percentage);
            g2.fillRoundRect(0, 0, fillWidth, getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
            g2.dispose();
        }
    }
}
