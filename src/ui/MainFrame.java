package ui;

import election.IRVElectionManager;
import theme.ThemeManager;
import ui.panels.*;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final IRVElectionManager manager;
    private JPanel contentArea;
    private CardLayout cardLayout;
    private final Map<String, JPanel> panels = new HashMap<>();

    public MainFrame(IRVElectionManager manager) {
        this.manager = manager;
        setTitle("Vote2Dine - Instant Runoff Voting");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1000); // Slightly larger for better view
        setLocationRelativeTo(null);
        setBackground(ThemeManager.COLOR_CANVAS);

        ThemeManager.applyGlobalTheme();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        Sidebar sidebar = new Sidebar(this::showPanel);
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(ThemeManager.COLOR_CANVAS);

        // Register panels
        registerPanel("DASHBOARD", new DashboardPanel(this::showPanel));
        registerPanel("ROOMMATES", new RoommatePanel());
        registerPanel("MEALS", new MealPanel());
        registerPanel("VOTING", new VotingPanel(manager));
        registerPanel("RESULTS", new ResultPanel(manager, this::showPanel));
        registerPanel("PLANNER", new PlannerPanel());

        add(contentArea, BorderLayout.CENTER);
        showPanel("DASHBOARD");
    }

    private void registerPanel(String name, JPanel panel) {
        panels.put(name, panel);
        contentArea.add(panel, name);
    }

    private void showPanel(String name) {
        JPanel panel = panels.get(name);
        if (panel != null) {
            // Call refresh if the panel has it
            if (panel instanceof DashboardPanel)
                ((DashboardPanel) panel).refresh();
            if (panel instanceof RoommatePanel)
                ((RoommatePanel) panel).refresh();
            if (panel instanceof MealPanel)
                ((MealPanel) panel).refresh();
            if (panel instanceof VotingPanel)
                ((VotingPanel) panel).refresh();
            if (panel instanceof ResultPanel)
                ((ResultPanel) panel).refresh();
            if (panel instanceof PlannerPanel)
                ((PlannerPanel) panel).refresh();
        }
        cardLayout.show(contentArea, name);
    }
}
