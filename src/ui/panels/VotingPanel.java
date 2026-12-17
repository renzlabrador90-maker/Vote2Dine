package ui.panels;

import election.IRVElectionManager;
import model.DataManager;
import model.Meal;
import model.Roommate;
import model.Ballot;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;
import ui.components.ModernDialog;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class VotingPanel extends JPanel {
    private final IRVElectionManager manager;
    private List<Meal> rankingMeals = new ArrayList<>();
    private JPanel rankingContainer;
    private JPanel votersList;
    private JLabel progressLabel;
    private JProgressBar progressBar;

    private Roommate currentVoter;
    private JLabel voterTitle;
    private JComboBox<String> dayBox;
    private JComboBox<Meal.ScheduleType> typeBox;

    private final List<Roommate> votedRoommates = new ArrayList<>();
    private final List<Ballot> currentBallots = new ArrayList<>();
    private Meal.ScheduleType lastRankingType;

    public VotingPanel(IRVElectionManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(30, 0));
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initSidebar();
        initRankingArea();

        typeBox.addActionListener(e -> {
            rankingMeals.clear();
            lastRankingType = null;
            refreshRanking();
        });

        refresh();
    }

    public void refresh() {
        refreshSidebar();
        refreshRanking();
        updateProgress();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        textGroup.setOpaque(false);

        JLabel title = new JLabel("Voting Session");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Configure session and rank preferences for each roommate.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        textGroup.add(title);
        textGroup.add(subtitle);
        header.add(textGroup, BorderLayout.WEST);

        JLabel liveBadge = new JLabel("● Live Voting: Active Session");
        liveBadge.setFont(ThemeManager.FONT_SM);
        liveBadge.setForeground(new Color(16, 185, 129));
        liveBadge.setBackground(new Color(236, 253, 245));
        liveBadge.setOpaque(true);
        liveBadge.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        header.add(liveBadge, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void initSidebar() {
        ModernCard sidebar = new ModernCard();
        sidebar.setPreferredSize(new Dimension(320, 0));
        sidebar.setLayout(new BorderLayout(0, 20));

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 10));
        top.setOpaque(false);

        JLabel activeLabel = new JLabel("⚙️ Session Settings");
        activeLabel.setFont(ThemeManager.FONT_SM);
        activeLabel.setForeground(ThemeManager.COLOR_BRAND);
        top.add(activeLabel);

        JPanel settings = new JPanel(new GridLayout(2, 2, 10, 10));
        settings.setOpaque(false);
        settings.setBorder(BorderFactory.createEmptyBorder(5, 5, 15, 5));

        dayBox = new JComboBox<>(
                new String[] { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" });
        typeBox = new JComboBox<>(Meal.ScheduleType.values());

        settings.add(new JLabel("Voting Day:"));
        settings.add(dayBox);
        settings.add(new JLabel("Meal Type:"));
        settings.add(typeBox);
        top.add(settings);

        JPanel progressPanel = new JPanel(new BorderLayout(0, 5));
        progressPanel.setOpaque(false);
        progressLabel = new JLabel("Votes Cast: 0/0");
        progressLabel.setFont(ThemeManager.FONT_SM);
        progressBar = new JProgressBar(0, 100);
        progressBar.setForeground(ThemeManager.COLOR_BRAND);
        progressBar.setBorder(BorderFactory.createLineBorder(ThemeManager.COLOR_BRAND, 1));
        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        top.add(progressPanel);

        votersList = new JPanel();
        votersList.setLayout(new BoxLayout(votersList, BoxLayout.Y_AXIS));
        votersList.setOpaque(false);

        ModernButton endBtn = new ModernButton("End Voting Session", true);
        endBtn.setBackground(new Color(225, 29, 72));
        endBtn.addActionListener(e -> endSession());

        // Styled JScrollPane for voters with green box outline and interior padding
        JScrollPane votersScroll = new JScrollPane(votersList);
        votersScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.COLOR_BRAND, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        votersScroll.setOpaque(false);
        votersScroll.getViewport().setOpaque(false);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(votersScroll, BorderLayout.CENTER);
        sidebar.add(endBtn, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
    }

    private void initRankingArea() {
        JPanel container = new JPanel(new BorderLayout(0, 20));
        container.setOpaque(false);

        ModernCard mainCard = new ModernCard();
        mainCard.setLayout(new BorderLayout(0, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        voterTitle = new JLabel("Voter's Rankings");
        voterTitle.setFont(ThemeManager.FONT_LG);
        header.add(voterTitle, BorderLayout.NORTH);

        JLabel instr = new JLabel(
                "Drag or use arrows to rank meals from most preferred (top) to least preferred (bottom).");
        instr.setFont(ThemeManager.FONT_SM);
        instr.setForeground(ThemeManager.COLOR_TEXT_MUTED);
        header.add(instr, BorderLayout.SOUTH);

        rankingContainer = new JPanel();
        rankingContainer.setLayout(new BoxLayout(rankingContainer, BoxLayout.Y_AXIS));
        rankingContainer.setOpaque(false);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        footer.setOpaque(false);

        ModernButton resetBtn = new ModernButton("Reset Ranking", false);
        resetBtn.addActionListener(e -> {
            rankingMeals.clear();
            refreshRanking();
        });

        ModernButton submitBtn = new ModernButton("Submit Vote", true);
        submitBtn.addActionListener(e -> submitVote());

        footer.add(resetBtn);
        footer.add(submitBtn);

        // Styled JScrollPane for rankings with green box outline and interior padding
        JScrollPane rankingScroll = new JScrollPane(rankingContainer);
        rankingScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.COLOR_BRAND, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        rankingScroll.setOpaque(false);
        rankingScroll.getViewport().setOpaque(false);

        mainCard.add(header, BorderLayout.NORTH);
        mainCard.add(rankingScroll, BorderLayout.CENTER);
        mainCard.add(footer, BorderLayout.SOUTH);

        container.add(mainCard, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);
    }

    private void submitVote() {
        if (currentVoter == null) {
            ModernDialog.showMessage(this, "Please select a roommate first.", "Voting Error");
            return;
        }
        if (votedRoommates.contains(currentVoter)) {
            ModernDialog.showMessage(this, "This roommate has already voted.", "Voting Error");
            return;
        }

        if (rankingMeals.isEmpty()) {
            ModernDialog.showMessage(this, "No meals available to rank for this meal type.", "Voting Error");
            return;
        }

        Ballot ballot = new Ballot(currentVoter.getId());
        for (Meal m : rankingMeals) {
            ballot.addRank(m.getId());
        }
        currentBallots.add(ballot);
        votedRoommates.add(currentVoter);

        ModernDialog.showMessage(this, "Vote submitted for " + currentVoter.getName() + "!", "Vote Submitted");
        refresh();
    }

    private void endSession() {
        if (currentBallots.isEmpty()) {
            ModernDialog.showMessage(this, "No votes have been cast.", "Voting Status");
            return;
        }

        boolean confirmed = ModernDialog.showConfirm(this, "End voting and calculate results?", "Confirm End");
        if (!confirmed)
            return;

        Meal.ScheduleType sessionType = (Meal.ScheduleType) typeBox.getSelectedItem();
        String sessionDay = (String) dayBox.getSelectedItem();

        List<Meal> candidates = DataManager.getInstance().getMeals().stream()
                .filter(m -> m.getScheduleType() == sessionType)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            ModernDialog.showMessage(this, "No " + sessionType.name().toLowerCase()
                    + " meals available for this election.", "Elections Status");
            return;
        }

        manager.clearBallots();
        for (Ballot b : currentBallots) {
            manager.addBallot(b);
        }

        IRVElectionManager.ElectionResult result = manager.calculateWinner(candidates);

        if (result != null && result.winnerId != null) {
            Meal winner = candidates.stream()
                    .filter(m -> m.getId().equals(result.winnerId))
                    .findFirst()
                    .orElse(null);

            if (winner != null) {
                List<String> logs = buildRoundLogs(result, candidates);
                logs.add("Winner: " + winner.getName());

                DataManager.VotingSession session = new DataManager.VotingSession(
                        sessionDay,
                        sessionType.toString(),
                        winner,
                        currentBallots.size(),
                        result.rounds.size(),
                        candidates.size(),
                        logs);
                DataManager.getInstance().addSession(session);
                DataManager.getInstance().planMeal(sessionDay, sessionType, winner);

                ModernDialog.showMessage(this,
                        "Election complete! Winner: " + winner.getName() + "\nAdded to weekly planner.", "Election Complete");
            }
        } else {
            ModernDialog.showMessage(this, "Could not determine a winner from the votes cast.", "Election Error");
        }

        currentBallots.clear();
        votedRoommates.clear();
        rankingMeals.clear();
        lastRankingType = null;
        refresh();
    }

    private List<String> buildRoundLogs(IRVElectionManager.ElectionResult result, List<Meal> candidates) {
        List<String> logs = new ArrayList<>();
        java.util.Map<String, String> idToName = new java.util.HashMap<>();
        for (Meal m : candidates) {
            idToName.put(m.getId(), m.getName());
        }

        for (IRVElectionManager.RoundDetail rd : result.rounds) {
            StringBuilder line = new StringBuilder("Round ").append(rd.roundNumber).append(": ");
            rd.voteCounts.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .forEach(e -> {
                        String name = idToName.getOrDefault(e.getKey(), "Unknown");
                        line.append(name).append(" (").append(e.getValue()).append(")  ");
                    });
            logs.add(line.toString().trim());
        }
        return logs;
    }

    private void refreshSidebar() {
        votersList.removeAll();
        List<Roommate> roommates = DataManager.getInstance().getRoommates();

        List<Roommate> activeRoommates = roommates.stream()
                .filter(Roommate::isActive)
                .collect(Collectors.toList());

        for (Roommate r : activeRoommates) {
            JPanel item = new JPanel(new BorderLayout(10, 0));
            item.setOpaque(false);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(2, 0, 2, 0),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));

            if (r == currentVoter) {
                item.setBackground(new Color(254, 243, 199));
                item.setOpaque(true);
            }

            JLabel avatar = new JLabel(r.getName().isEmpty() ? "?" : r.getName().substring(0, 1).toUpperCase()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ThemeManager.COLOR_BRAND);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    super.paintComponent(g);
                    g2.dispose();
                }
            };
            avatar.setPreferredSize(new Dimension(28, 38));
            avatar.setMinimumSize(new Dimension(28, 38));
            avatar.setMaximumSize(new Dimension(28, 38));
            avatar.setOpaque(false);
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("SansSerif", Font.BOLD, 15));
            avatar.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel name = new JLabel(r.getName());
            name.setFont(ThemeManager.FONT_SM);
            JLabel status = new JLabel(votedRoommates.contains(r) ? "✅" : "🕒");

            item.add(avatar, BorderLayout.WEST);
            item.add(name, BorderLayout.CENTER);
            item.add(status, BorderLayout.EAST);

            item.setCursor(new Cursor(Cursor.HAND_CURSOR));
            item.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    currentVoter = r;
                    voterTitle.setText(r.getName() + "'s Rankings");
                    refreshSidebar();
                }
            });
            votersList.add(item);
        }

        if (activeRoommates.isEmpty()) {
            votersList.add(new JLabel("No active roommates found"));
            currentVoter = null;
        } else if (currentVoter == null || !activeRoommates.contains(currentVoter)) {
            currentVoter = activeRoommates.get(0);
            voterTitle.setText(currentVoter.getName() + "'s Rankings");
        }

        updateProgress();
        votersList.revalidate();
        votersList.repaint();
    }

    private void updateProgress() {
        int total = (int) DataManager.getInstance().getRoommates().stream()
                .filter(Roommate::isActive)
                .count();
        int voted = votedRoommates.size();
        progressLabel.setText("Votes Cast: " + voted + "/" + total);
        if (total > 0) {
            progressBar.setMaximum(total);
            progressBar.setValue(voted);
        } else {
            progressBar.setValue(0);
        }
    }

    private void refreshRanking() {
        rankingContainer.removeAll();
        Meal.ScheduleType selectedType = (Meal.ScheduleType) typeBox.getSelectedItem();

        if (lastRankingType != selectedType || rankingMeals.isEmpty()) {
            rankingMeals = new ArrayList<>(DataManager.getInstance().getMeals().stream()
                    .filter(m -> m.getScheduleType() == selectedType)
                    .collect(Collectors.toList()));
            lastRankingType = selectedType;
        }

        for (int i = 0; i < rankingMeals.size(); i++) {
            rankingContainer.add(new RankingItem(rankingMeals.get(i), i + 1));
            rankingContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (rankingMeals.isEmpty()) {
            rankingContainer.add(new JLabel("No " + selectedType.name().toLowerCase() + " meals available"));
        }

        rankingContainer.revalidate();
        rankingContainer.repaint();
    }

    private class RankingItem extends ModernCard {
        public RankingItem(Meal m, int rank) {
            super(ThemeManager.RADIUS_MD);
            setLayout(new BorderLayout(15, 0));
            setPreferredSize(new Dimension(0, 75));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
            setBackground(Color.WHITE);

            // Fetch and set up image component (or placeholder)
            JComponent imageComp = null;
            if (m.getImagePath() != null && !m.getImagePath().isEmpty()) {
                File imageFile = new File(m.getImagePath());
                if (imageFile.isFile()) {
                    ImageIcon imgIcon = new ImageIcon(imageFile.getAbsolutePath());
                    if (imgIcon.getIconWidth() > 0) {
                        imageComp = new ui.components.CoverImageComponent(imgIcon.getImage(), ThemeManager.RADIUS_SM);
                    }
                }
            }

            if (imageComp == null) {
                imageComp = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.COLOR_OVERLAY);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
                        g2.setColor(ThemeManager.COLOR_TEXT_MUTED);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 24));
                        FontMetrics fm = g2.getFontMetrics();
                        String emoji = "🍲";
                        g2.drawString(emoji, (getWidth() - fm.stringWidth(emoji)) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g2.dispose();
                    }
                };
            }
            imageComp.setPreferredSize(new Dimension(80, 55));
            imageComp.setMinimumSize(new Dimension(80, 55));
            imageComp.setMaximumSize(new Dimension(80, 55));
            imageComp.setOpaque(false);

            // Left side group containing Rank Label and Meal Picture
            JPanel leftGroup = new JPanel(new GridBagLayout());
            leftGroup.setOpaque(false);

            GridBagConstraints lg = new GridBagConstraints();
            lg.fill = GridBagConstraints.VERTICAL;
            lg.gridy = 0;
            lg.anchor = GridBagConstraints.WEST;

            JLabel rankLabel = new JLabel(String.valueOf(rank));
            rankLabel.setPreferredSize(new Dimension(35, 35));
            rankLabel.setOpaque(true);
            rankLabel.setBackground(new Color(243, 244, 246));
            rankLabel.setHorizontalAlignment(SwingConstants.CENTER);
            rankLabel.setFont(ThemeManager.FONT_MD);

            lg.gridx = 0;
            lg.weightx = 0.0;
            lg.insets = new Insets(0, 0, 0, 15);
            leftGroup.add(rankLabel, lg);

            lg.gridx = 1;
            lg.weightx = 0.0;
            lg.insets = new Insets(0, 0, 0, 0);
            leftGroup.add(imageComp, lg);

            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            JLabel nameLabel = new JLabel(m.getName());
            nameLabel.setFont(ThemeManager.FONT_BASE);
            JLabel cat = new JLabel(m.getCategory());
            cat.setFont(ThemeManager.FONT_SM);
            cat.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            info.add(nameLabel);
            info.add(cat);

            JPanel actions = new JPanel(new GridLayout(2, 1));
            actions.setOpaque(false);
            JLabel up = new JLabel("▲");
            JLabel down = new JLabel("▼");
            up.setCursor(new Cursor(Cursor.HAND_CURSOR));
            down.setCursor(new Cursor(Cursor.HAND_CURSOR));

            up.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    moveMeal(m, -1);
                }
            });
            down.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    moveMeal(m, 1);
                }
            });

            actions.add(up);
            actions.add(down);

            add(leftGroup, BorderLayout.WEST);
            add(info, BorderLayout.CENTER);
            add(actions, BorderLayout.EAST);
        }
    }

    private void moveMeal(Meal m, int direction) {
        int index = rankingMeals.indexOf(m);
        int newIndex = index + direction;
        if (newIndex >= 0 && newIndex < rankingMeals.size()) {
            Collections.swap(rankingMeals, index, newIndex);
            refreshRanking();
        }
    }
}
