package ui.panels;

import model.DataManager;
import model.Meal;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;
import ui.components.IconButton;
import ui.components.ModernDialog;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Map;

public class PlannerPanel extends JPanel {
    private final String[] DAYS = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
    private final String[] FULL_DAYS = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" };

    private JPanel gridPanel;
    private JPanel dayViewPanel;
    private CardLayout viewLayout;
    private JPanel viewContainer;

    private JLabel totalPlannedLabel;
    private JLabel breakfastCountLabel;
    private JLabel lunchCountLabel;
    private JLabel dinnerCountLabel;

    private int currentDayIndex = 0;
    private String selectedDay;
    private Meal.ScheduleType selectedType;
    private JLabel selectionLabel;
    private ModernButton addBtn;
    private ModernButton editBtn;
    private ModernButton deleteBtn;

    public PlannerPanel() {
        setLayout(new BorderLayout(0, 30));
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initSummary();
        initViews();

        refresh();
    }

    public void refresh() {
        updateStats();
        refreshGridView();
        refreshDayView();
        updateActionBar();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        textGroup.setOpaque(false);

        JLabel title = new JLabel("Weekly Meal Planner");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Organize and schedule your weekly shared meals.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        textGroup.add(title);
        textGroup.add(subtitle);
        header.add(textGroup, BorderLayout.WEST);

        // View Toggles
        JPanel toggles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        toggles.setOpaque(false);
        ModernButton weekBtn = new ModernButton("Week", true);
        ModernButton dayBtn = new ModernButton("Day", false);

        weekBtn.addActionListener(e -> {
            viewLayout.show(viewContainer, "WEEK");
            weekBtn.setSelected(true);
            dayBtn.setSelected(false);
        });
        dayBtn.addActionListener(e -> {
            viewLayout.show(viewContainer, "DAY");
            weekBtn.setSelected(false);
            dayBtn.setSelected(true);
        });

        toggles.add(weekBtn);
        toggles.add(dayBtn);
        header.add(toggles, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void initSummary() {
        JPanel summary = new JPanel(new GridLayout(1, 4, 20, 0));
        summary.setOpaque(false);
        summary.setPreferredSize(new Dimension(0, 100));

        int daysInMonth = DataManager.getDaysInCurrentMonth();
        totalPlannedLabel = new JLabel("0/" + daysInMonth);
        breakfastCountLabel = new JLabel("0/7");
        lunchCountLabel = new JLabel("0/7");
        dinnerCountLabel = new JLabel("0/7");

        summary.add(createSummaryCard("Meals Planned", totalPlannedLabel, null));
        summary.add(createSummaryCard("Breakfast", breakfastCountLabel, "🌅"));
        summary.add(createSummaryCard("Lunch", lunchCountLabel, "☀️"));
        summary.add(createSummaryCard("Dinner", dinnerCountLabel, "🌙"));

        add(summary, BorderLayout.CENTER);
    }

    private JPanel createSummaryCard(String title, JLabel val, String icon) {
        ModernCard c = new ModernCard();
        c.setLayout(new BorderLayout(15, 0));

        JPanel textGroup = new JPanel(new GridLayout(2, 1));
        textGroup.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(ThemeManager.FONT_SM);
        t.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
        val.setFont(ThemeManager.FONT_XL);
        textGroup.add(t);
        textGroup.add(val);

        if (icon != null) {
            JLabel i = new JLabel(icon);
            i.setFont(new Font("SansSerif", Font.PLAIN, 20));
            c.add(i, BorderLayout.WEST);
        }
        c.add(textGroup, BorderLayout.CENTER);
        return c;
    }

    private void initViews() {
        viewLayout = new CardLayout();
        viewContainer = new JPanel(viewLayout);
        viewContainer.setOpaque(false);

        initGridView();
        initDayView();

        viewContainer.add(gridPanel, "WEEK");
        viewContainer.add(dayViewPanel, "DAY");

        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setOpaque(false);

        Component center = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (center != null) {
            JPanel wrap = new JPanel(new BorderLayout(0, 30));
            wrap.setOpaque(false);
            wrap.add(center, BorderLayout.NORTH);
            wrap.add(viewContainer, BorderLayout.CENTER);
            add(wrap, BorderLayout.CENTER);
        }
    }

    private void initGridView() {
        gridPanel = new JPanel(new BorderLayout(0, 10));
        gridPanel.setOpaque(false);

        JPanel header = new JPanel(new GridLayout(1, 8, 10, 0));
        header.setOpaque(false);
        header.add(new JLabel("Schedule", SwingConstants.CENTER));
        for (String day : DAYS) {
            JLabel l = new JLabel(day);
            l.setFont(ThemeManager.FONT_SM);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            header.add(l);
        }
        gridPanel.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 8, 10, 10));
        grid.setOpaque(false);
        gridPanel.add(grid, BorderLayout.CENTER);

        // Bottom action bar disregarded as requested by the user
        createActionBar();
    }

    private JPanel createActionBar() {
        JPanel bar = new JPanel(new BorderLayout(15, 0));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        selectionLabel = new JLabel("Select a meal slot to add, edit, or delete");
        selectionLabel.setFont(ThemeManager.FONT_SM);
        selectionLabel.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);

        addBtn = new ModernButton("+ Add", true);
        editBtn = new ModernButton("Edit", false);
        deleteBtn = new ModernButton("Delete", false);
        deleteBtn.setBackground(new Color(225, 29, 72));

        addBtn.addActionListener(e -> {
            if (selectedDay != null && selectedType != null) {
                showMealPicker(selectedDay, selectedType);
            }
        });
        editBtn.addActionListener(e -> {
            if (selectedDay != null && selectedType != null) {
                showMealPicker(selectedDay, selectedType);
            }
        });
        deleteBtn.addActionListener(e -> deleteSelectedMeal());

        addBtn.setEnabled(false);
        editBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);

        bar.add(selectionLabel, BorderLayout.CENTER);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private void selectSlot(String day, Meal.ScheduleType type) {
        selectedDay = day;
        selectedType = type;
        refreshGridView();
    }

    private void deleteSelectedMeal() {
        if (selectedDay == null || selectedType == null) {
            return;
        }
        Meal planned = DataManager.getInstance().getPlannedMeals()
                .get(selectedDay + "_" + selectedType.name());
        if (planned == null) {
            return;
        }
        boolean confirmed = ModernDialog.showConfirm(this,
                "Remove " + planned.getName() + " from " + selectedDay + " " + selectedType.name().toLowerCase() + "?",
                "Delete Planned Meal");
        if (confirmed) {
            DataManager.getInstance().removePlannedMeal(selectedDay, selectedType);
            refresh();
        }
    }

    private void deletePlannedMeal(String day, Meal.ScheduleType type) {
        Meal planned = DataManager.getInstance().getPlannedMeals().get(day + "_" + type.name());
        if (planned == null) {
            return;
        }
        boolean confirmed = ModernDialog.showConfirm(
                SwingUtilities.getWindowAncestor(this),
                "Remove " + planned.getName() + " from " + day + " " + type.name().toLowerCase() + "?",
                "Delete Planned Meal");
        if (confirmed) {
            DataManager.getInstance().removePlannedMeal(day, type);
            refresh();
        }
    }

    private void updateActionBar() {
        if (selectionLabel == null) {
            return;
        }
        if (selectedDay == null || selectedType == null) {
            selectionLabel.setText("Select a meal slot to add, edit, or delete");
            addBtn.setEnabled(false);
            editBtn.setEnabled(false);
            deleteBtn.setEnabled(false);
            return;
        }
        Meal planned = DataManager.getInstance().getPlannedMeals()
                .get(selectedDay + "_" + selectedType.name());
        if (planned != null) {
            selectionLabel.setText("Selected: " + selectedDay + " " + selectedType.name().toLowerCase()
                    + " — " + planned.getName());
        } else {
            selectionLabel.setText("Selected: " + selectedDay + " " + selectedType.name().toLowerCase() + " (empty)");
        }
        addBtn.setEnabled(true);
        editBtn.setEnabled(planned != null);
        deleteBtn.setEnabled(planned != null);
    }

    private void initDayView() {
        dayViewPanel = new JPanel(new BorderLayout(0, 0));
        dayViewPanel.setOpaque(false);

        // Styled navigation bar
        JPanel nav = new JPanel(new BorderLayout(20, 0));
        nav.setOpaque(true);
        nav.setBackground(Color.WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.COLOR_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        ModernButton prev = new ModernButton("\u2039 Prev", false);
        prev.setPreferredSize(new Dimension(90, 36));
        ModernButton next = new ModernButton("Next \u203a", false);
        next.setPreferredSize(new Dimension(90, 36));

        JLabel dayLabel = new JLabel("Monday", SwingConstants.CENTER);
        dayLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        dayLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        prev.addActionListener(e -> {
            currentDayIndex = (currentDayIndex + 6) % 7;
            refreshDayView();
        });
        next.addActionListener(e -> {
            currentDayIndex = (currentDayIndex + 1) % 7;
            refreshDayView();
        });

        nav.add(prev, BorderLayout.WEST);
        nav.add(dayLabel, BorderLayout.CENTER);
        nav.add(next, BorderLayout.EAST);

        dayViewPanel.add(nav, BorderLayout.NORTH);

        // Scroll wrapper forcing full-width BoxLayout content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel scrollWrapper = new JPanel(new BorderLayout());
        scrollWrapper.setOpaque(false);
        scrollWrapper.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(scrollWrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        dayViewPanel.add(scroll, BorderLayout.CENTER);
    }

    private void refreshGridView() {
        JPanel grid = (JPanel) ((BorderLayout) gridPanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        grid.removeAll();

        Meal.ScheduleType[] types = Meal.ScheduleType.values();
        String[] typeIcons = { "🌅", "☀️", "🌙" };

        for (int i = 0; i < types.length; i++) {
            Meal.ScheduleType type = types[i];
            JLabel typeLabel = new JLabel(typeIcons[i] + " " + type.name().toLowerCase());
            typeLabel.setFont(ThemeManager.FONT_SM);
            grid.add(typeLabel);

            for (String day : FULL_DAYS) {
                grid.add(createGridCell(day, type));
            }
        }
        grid.revalidate();
        grid.repaint();
        updateActionBar();
    }

    private JPanel createGridCell(String day, Meal.ScheduleType type) {
        Meal planned = DataManager.getInstance().getPlannedMeals().get(day + "_" + type.name());
        boolean isSelected = day.equals(selectedDay) && type == selectedType;

        ModernCard cell = new ModernCard(ThemeManager.RADIUS_SM);
        cell.setLayout(new BorderLayout());
        cell.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (isSelected) {
            cell.setBorder(BorderFactory.createLineBorder(ThemeManager.COLOR_BRAND, 2));
        }

        if (planned == null) {
            JLabel add = new JLabel("+", SwingConstants.CENTER);
            add.setForeground(ThemeManager.COLOR_TEXT_MUTED);
            cell.add(add);
        } else {
            cell.setBackground(new Color(255, 251, 235));
            cell.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

            // Load and display the image beautifully (just like in the suggestions view)
            JLabel imgLabel = null;
            if (planned.getImagePath() != null && !planned.getImagePath().isEmpty()) {
                File imageFile = new File(planned.getImagePath());
                if (imageFile.isFile()) {
                    ImageIcon imgIcon = new ImageIcon(imageFile.getAbsolutePath());
                    if (imgIcon.getIconWidth() > 0) {
                        Image img = imgIcon.getImage();
                        Image scaled = img.getScaledInstance(125, 80, Image.SCALE_SMOOTH);
                        imgLabel = new JLabel(new ImageIcon(scaled));
                    }
                }
            }

            JPanel centerContent = new JPanel();
            centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
            centerContent.setOpaque(false);

            // Group actions and image tightly inside a fixed-size media panel to prevent
            // vertical stretching
            JPanel mediaPanel = new JPanel();
            mediaPanel.setLayout(new BoxLayout(mediaPanel, BoxLayout.Y_AXIS));
            mediaPanel.setOpaque(false);
            mediaPanel.setMaximumSize(new Dimension(125, 112));
            mediaPanel.setPreferredSize(new Dimension(125, 112));
            mediaPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Action buttons centered and tight!
            JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            actionsPanel.setOpaque(false);
            actionsPanel.setMaximumSize(new Dimension(125, 28));

            IconButton editBtn = new IconButton(IconButton.IconType.EDIT);
            editBtn.setPreferredSize(new Dimension(28, 28));
            editBtn.addActionListener(e -> {
                showMealPicker(day, type);
            });

            IconButton delBtn = new IconButton(IconButton.IconType.DELETE);
            delBtn.setPreferredSize(new Dimension(28, 28));
            delBtn.addActionListener(e -> {
                deletePlannedMeal(day, type);
            });

            actionsPanel.add(editBtn);
            actionsPanel.add(delBtn);
            mediaPanel.add(actionsPanel);
            mediaPanel.add(Box.createRigidArea(new Dimension(0, 2))); // 2px tight spacer!

            if (imgLabel != null) {
                imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                mediaPanel.add(imgLabel);
            } else {
                JPanel placeholder = new JPanel() {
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
                placeholder.setPreferredSize(new Dimension(125, 80));
                placeholder.setMaximumSize(new Dimension(125, 80));
                placeholder.setOpaque(false);
                placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
                mediaPanel.add(placeholder);
            }

            centerContent.add(mediaPanel);
            centerContent.add(Box.createRigidArea(new Dimension(0, 8))); // Space before text labels

            JLabel name = new JLabel(planned.getName());
            name.setFont(new Font("SansSerif", Font.BOLD, 14));
            name.setAlignmentX(Component.CENTER_ALIGNMENT);
            name.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

            JLabel cat = new JLabel(planned.getCategory());
            cat.setFont(new Font("SansSerif", Font.BOLD, 11));
            cat.setForeground(ThemeManager.COLOR_BRAND);
            cat.setAlignmentX(Component.CENTER_ALIGNMENT);

            centerContent.add(name);
            centerContent.add(Box.createRigidArea(new Dimension(0, 2)));
            centerContent.add(cat);

            cell.add(centerContent, BorderLayout.CENTER);
        }

        cell.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectSlot(day, type);
                if (planned == null) {
                    showMealPicker(day, type);
                } else if (e.getClickCount() == 2) {
                    showMealPicker(day, type);
                }
            }
        });

        return cell;
    }

    private void refreshDayView() {
        JPanel nav = (JPanel) dayViewPanel.getComponent(0);
        // Find the centered dayLabel (second component of nav)
        JLabel dayLabel = (JLabel) ((BorderLayout) nav.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        dayLabel.setText(FULL_DAYS[currentDayIndex]);

        JScrollPane scroll = (JScrollPane) dayViewPanel.getComponent(1);
        // Content is the BoxLayout panel inside the BorderLayout.NORTH of the scrollWrapper
        JPanel scrollWrapper = (JPanel) scroll.getViewport().getView();
        JPanel content = (JPanel) ((BorderLayout) scrollWrapper.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        content.removeAll();

        String day = FULL_DAYS[currentDayIndex];
        for (Meal.ScheduleType type : Meal.ScheduleType.values()) {
            content.add(createDayItem(day, type));
            content.add(Box.createRigidArea(new Dimension(0, 16)));
        }

        content.revalidate();
        content.repaint();
    }

    private JPanel createDayItem(String day, Meal.ScheduleType type) {
        Meal planned = DataManager.getInstance().getPlannedMeals().get(day + "_" + type.name());

        // Per-type color scheme matching the application theme
        Color headerBg, headerFg, cardBg, cardBorder;
        String typeIcon;
        switch (type) {
            case BREAKFAST:
                headerBg = new Color(255, 251, 235); headerFg = new Color(217, 119, 6);
                cardBg = new Color(255, 253, 248); cardBorder = new Color(252, 211, 77);
                typeIcon = "🌅"; break;
            case LUNCH:
                headerBg = new Color(236, 253, 245); headerFg = new Color(5, 150, 105);
                cardBg = new Color(240, 255, 250); cardBorder = ThemeManager.COLOR_BRAND;
                typeIcon = "☀️"; break;
            default: // DINNER
                headerBg = new Color(239, 246, 255); headerFg = new Color(37, 99, 235);
                cardBg = new Color(243, 248, 255); cardBorder = new Color(147, 197, 253);
                typeIcon = "🌙"; break;
        }

        ModernCard card = new ModernCard(ThemeManager.RADIUS_MD);
        card.setLayout(new BorderLayout(0, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, planned == null ? 90 : 120));
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cardBorder, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        // Colored section header strip
        JPanel typeHeader = new JPanel(new BorderLayout(10, 0));
        typeHeader.setBackground(headerBg);
        typeHeader.setOpaque(true);
        typeHeader.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JLabel typeLabel = new JLabel(typeIcon + "  " + type.name());
        typeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        typeLabel.setForeground(headerFg);
        typeHeader.add(typeLabel, BorderLayout.WEST);
        card.add(typeHeader, BorderLayout.NORTH);

        if (planned == null) {
            // Branded empty state with ModernButton
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setOpaque(false);
            emptyPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 14, 16));
            ModernButton addBtn = new ModernButton("+ Add " + type.name().charAt(0)
                    + type.name().substring(1).toLowerCase(), true);
            addBtn.setPreferredSize(new Dimension(200, 36));
            addBtn.addActionListener(e -> {
                selectSlot(day, type);
                showMealPicker(day, type);
            });
            emptyPanel.add(addBtn);
            card.add(emptyPanel, BorderLayout.CENTER);
        } else {
            // Meal content row
            JPanel mealRow = new JPanel(new BorderLayout(16, 0));
            mealRow.setOpaque(false);
            mealRow.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

            // Image via CoverImageComponent for non-stretching cover scaling
            JComponent imageComp = null;
            if (planned.getImagePath() != null && !planned.getImagePath().isEmpty()) {
                File imageFile = new File(planned.getImagePath());
                if (imageFile.isFile()) {
                    ImageIcon imgIcon = new ImageIcon(imageFile.getAbsolutePath());
                    if (imgIcon.getIconWidth() > 0) {
                        imageComp = new ui.components.CoverImageComponent(
                                imgIcon.getImage(), ThemeManager.RADIUS_SM);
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
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 26));
                        FontMetrics fm = g2.getFontMetrics();
                        String emoji = "🍲";
                        g2.drawString(emoji, (getWidth() - fm.stringWidth(emoji)) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g2.dispose();
                    }
                };
                imageComp.setOpaque(false);
            }
            imageComp.setPreferredSize(new Dimension(96, 72));
            imageComp.setMinimumSize(new Dimension(96, 72));
            imageComp.setMaximumSize(new Dimension(96, 72));
            mealRow.add(imageComp, BorderLayout.WEST);

            // Meal details
            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setOpaque(false);
            info.add(Box.createVerticalGlue());

            JLabel name = new JLabel(planned.getName());
            name.setFont(new Font("SansSerif", Font.BOLD, 18));
            name.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

            JLabel cat = new JLabel("🏷  " + planned.getCategory());
            cat.setFont(ThemeManager.FONT_SM);
            cat.setForeground(headerFg);

            JLabel desc = new JLabel(planned.getDescription());
            desc.setFont(ThemeManager.FONT_SM);
            desc.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

            info.add(name);
            info.add(Box.createRigidArea(new Dimension(0, 3)));
            info.add(cat);
            info.add(Box.createRigidArea(new Dimension(0, 4)));
            info.add(desc);
            info.add(Box.createVerticalGlue());
            mealRow.add(info, BorderLayout.CENTER);

            // Action icon buttons
            JPanel actions = new JPanel(new GridBagLayout());
            actions.setOpaque(false);
            GridBagConstraints actGbc = new GridBagConstraints();
            actGbc.insets = new Insets(0, 8, 0, 0);

            IconButton editBtn = new IconButton(IconButton.IconType.EDIT);
            editBtn.addActionListener(e -> { selectSlot(day, type); showMealPicker(day, type); });
            IconButton delBtn = new IconButton(IconButton.IconType.DELETE);
            delBtn.addActionListener(e -> { selectSlot(day, type); deleteSelectedMeal(); });

            actions.add(editBtn, actGbc);
            actions.add(delBtn, actGbc);
            mealRow.add(actions, BorderLayout.EAST);

            card.add(mealRow, BorderLayout.CENTER);
        }

        return card;
    }


    private void showMealPicker(String day, Meal.ScheduleType type) {
        java.util.List<Meal> available = DataManager.getInstance().getMeals().stream()
                .filter(m -> m.getScheduleType() == type)
                .collect(java.util.stream.Collectors.toList());

        if (available.isEmpty()) {
            ModernDialog.showMessage(this, "No " + type.name().toLowerCase() + " meals found in suggestions.", "Planner Status");
            return;
        }

        Meal selected = (Meal) ModernDialog.showInputDialog(
                this, "Select a meal for " + day + " " + type.name().toLowerCase(),
                "Pick Meal", available.toArray(), available.get(0));

        if (selected != null) {
            DataManager.getInstance().planMeal(day, type, selected);
            refresh();
        }
    }

    private void showMealDetails(String day, Meal.ScheduleType type, Meal m) {
        Object[] options = { "Edit", "Delete", "Close" };
        int n = ModernDialog.showOptionDialog(this,
                "Meal: " + m.getName() + "\nCategory: " + m.getCategory() + "\n\n" + m.getDescription(),
                day + " " + type.name(),
                options, options[2]);

        if (n == 0)
            showMealPicker(day, type);
        else if (n == 1) {
            DataManager.getInstance().removePlannedMeal(day, type);
            refresh();
        }
    }

    private void updateStats() {
        Map<String, Meal> planned = DataManager.getInstance().getPlannedMeals();
        int daysInMonth = DataManager.getDaysInCurrentMonth();
        int total = planned.size();
        long b = planned.keySet().stream().filter(k -> k.endsWith("_BREAKFAST")).count();
        long l = planned.keySet().stream().filter(k -> k.endsWith("_LUNCH")).count();
        long d = planned.keySet().stream().filter(k -> k.endsWith("_DINNER")).count();

        totalPlannedLabel.setText(total + "/" + daysInMonth);
        breakfastCountLabel.setText(b + "/7");
        lunchCountLabel.setText(l + "/7");
        dinnerCountLabel.setText(d + "/7");
    }
}
