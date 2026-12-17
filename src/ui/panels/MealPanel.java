package ui.panels;

import model.Meal;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;
import ui.components.IconButton;
import ui.components.ModernTextField;
import ui.components.ModernComboBox;
import ui.components.ModernTextArea;
import ui.components.ModernDialog;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class MealPanel extends JPanel {
    private List<Meal> allMeals;
    private JPanel gridContainer;
    private JTextField searchField;
    private JLabel breakfastCountLabel;
    private JLabel lunchCountLabel;
    private JLabel dinnerCountLabel;

    public MealPanel() {
        this.allMeals = model.DataManager.getInstance().getMeals();
        setLayout(new BorderLayout());
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initSummary();
        initGrid();

        refresh();
    }

    public void refresh() {
        allMeals = model.DataManager.getInstance().getMeals();
        refreshGrid(
                searchField != null && !searchField.getText().equals("Search meals...") ? searchField.getText() : "");
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        textGroup.setOpaque(false);

        JLabel title = new JLabel("Meal Suggestions");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Browse and manage meal suggestions for weekly voting.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        textGroup.add(title);
        textGroup.add(subtitle);
        header.add(textGroup, BorderLayout.WEST);

        ModernButton addBtn = new ModernButton("+ Add Meal", true);
        addBtn.setPreferredSize(new Dimension(120, 38));
        addBtn.addActionListener(e -> showAddDialog());
        header.add(addBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void initSummary() {
        JPanel summaryWrapper = new JPanel(new BorderLayout());
        summaryWrapper.setOpaque(false);

        JPanel summary = new JPanel(new GridLayout(1, 3, 20, 0));
        summary.setOpaque(false);
        summary.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));

        breakfastCountLabel = new JLabel("0");
        lunchCountLabel = new JLabel("0");
        dinnerCountLabel = new JLabel("0");

        summary.add(createStatCard("Breakfast Meals", breakfastCountLabel, "🌅"));
        summary.add(createStatCard("Lunch Meals", lunchCountLabel, "☀️"));
        summary.add(createStatCard("Dinner Meals", dinnerCountLabel, "🌙"));

        summaryWrapper.add(summary, BorderLayout.CENTER);
        add(summaryWrapper, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String icon) {
        ModernCard card = new ModernCard(ThemeManager.RADIUS_LG);
        card.setLayout(new BorderLayout(15, 0));
        card.setPreferredSize(new Dimension(200, 100));

        JLabel iconL = new JLabel(icon);
        iconL.setFont(new Font("SansSerif", Font.PLAIN, 24));

        JPanel textGroup = new JPanel(new GridLayout(2, 1));
        textGroup.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(ThemeManager.FONT_SM);
        t.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        valueLabel.setFont(ThemeManager.FONT_XL);
        valueLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        textGroup.add(t);
        textGroup.add(valueLabel);

        card.add(iconL, BorderLayout.WEST);
        card.add(textGroup, BorderLayout.CENTER);
        return card;
    }

    private void initGrid() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel filterBar = new JPanel(new BorderLayout(20, 0));
        filterBar.setOpaque(false);
        filterBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(0, 40));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.COLOR_BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        searchField.setText("Search meals...");
        searchField.setForeground(ThemeManager.COLOR_TEXT_MUTED);
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals("Search meals...")) {
                    searchField.setText("");
                    searchField.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String text = searchField.getText();
                if (!text.equals("Search meals..."))
                    refreshGrid(text);
            }
        });

        filterBar.add(searchField, BorderLayout.CENTER);

        gridContainer = new JPanel(new GridLayout(0, 3, 20, 20));
        gridContainer.setOpaque(false);

        // Wrap the gridContainer in a BorderLayout panel to prevent vertical cell
        // stretching (Box Format)
        JPanel scrollWrapper = new JPanel(new BorderLayout());
        scrollWrapper.setOpaque(false);
        scrollWrapper.add(gridContainer, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(scrollWrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        wrapper.add(filterBar, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);

        Component summary = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (summary != null)
            centerWrapper.add(summary, BorderLayout.NORTH);
        centerWrapper.add(wrapper, BorderLayout.CENTER);

        add(centerWrapper, BorderLayout.CENTER);
    }

    private void refreshGrid(String query) {
        gridContainer.removeAll();
        String q = query.toLowerCase();

        List<Meal> filtered = allMeals.stream()
                .filter(m -> m.getName().toLowerCase().contains(q) || m.getCategory().toLowerCase().contains(q))
                .collect(Collectors.toList());

        for (Meal m : filtered) {
            gridContainer.add(new MealItem(m));
        }

        updateSummary();
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private void updateSummary() {
        long b = allMeals.stream().filter(m -> m.getScheduleType() == Meal.ScheduleType.BREAKFAST).count();
        long l = allMeals.stream().filter(m -> m.getScheduleType() == Meal.ScheduleType.LUNCH).count();
        long d = allMeals.stream().filter(m -> m.getScheduleType() == Meal.ScheduleType.DINNER).count();

        breakfastCountLabel.setText(String.valueOf(b));
        lunchCountLabel.setText(String.valueOf(l));
        dinnerCountLabel.setText(String.valueOf(d));
    }

    private void showAddDialog() {
        ModernTextField nameField = new ModernTextField();
        String[] categories = { "Filipino", "Japanese", "Korean", "Chinese", "Thai", "American", "Italian", "French",
                "Spanish", "Mexican", "Middle Eastern", "Fast Food" };
        ModernComboBox<String> catBox = new ModernComboBox<>(categories);
        ModernComboBox<Meal.ScheduleType> typeBox = new ModernComboBox<>(Meal.ScheduleType.values());
        ModernTextArea descArea = new ModernTextArea(4, 30);

        final String[] dialogImagePath = { "" };
        ModernButton uploadBtn = new ModernButton("Choose Image File", false);
        uploadBtn.setPreferredSize(new Dimension(140, 36));
        JLabel pathLabel = new JLabel("No file selected");
        pathLabel.setFont(ThemeManager.FONT_SM);
        pathLabel.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        uploadBtn.addActionListener(e -> {
            Window owner = SwingUtilities.getWindowAncestor(this);
            Frame frame = owner instanceof Frame ? (Frame) owner : null;
            FileDialog chooser = new FileDialog(frame, "Select Meal Image", FileDialog.LOAD);
            chooser.setFilenameFilter((dir, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
            });
            chooser.setVisible(true);

            String dir = chooser.getDirectory();
            String fileName = chooser.getFile();

            if (dir != null && fileName != null) {
                String lower = fileName.toLowerCase();
                if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png")) {
                    ModernDialog.showMessage(this,
                            "Please select a JPG or PNG image.",
                            "Invalid File Type");
                    return;
                }

                File file = new File(dir, fileName);
                if (file.isFile() && file.canRead()) {
                    ImageIcon testIcon = new ImageIcon(file.getAbsolutePath());
                    if (testIcon.getIconWidth() > 0) {
                        dialogImagePath[0] = file.getAbsolutePath();
                        pathLabel.setText(file.getName());
                    } else {
                        ModernDialog.showMessage(this,
                                "Could not load the selected file. Please choose a valid image.",
                                "Invalid Image");
                    }
                }
            }
        });

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(500, 350)); // Wider and controlled height
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Meal Name"), gbc);
        gbc.gridy = 1;
        panel.add(nameField, gbc);

        gbc.gridy = 2;
        panel.add(new JLabel("Category"), gbc);
        gbc.gridy = 3;
        panel.add(catBox, gbc);

        gbc.gridy = 4;
        panel.add(new JLabel("Schedule"), gbc);
        gbc.gridy = 5;
        panel.add(typeBox, gbc);

        gbc.gridy = 6;
        panel.add(new JLabel("Description"), gbc);
        gbc.gridy = 7;
        JScrollPane scroll = new JScrollPane(descArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, gbc);

        gbc.gridy = 8;
        panel.add(uploadBtn, gbc);
        gbc.gridy = 9;
        panel.add(pathLabel, gbc);

        boolean confirmed = ModernDialog.showConfirmPanel(this, panel, "Add New Meal Suggestion");
        if (confirmed) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                ModernDialog.showMessage(this, "Please enter a meal name.", "Validation Error");
                return;
            }
            Meal m = new Meal(name, (String) catBox.getSelectedItem(), descArea.getText(),
                    (Meal.ScheduleType) typeBox.getSelectedItem());
            m.setImagePath(dialogImagePath[0]);
            model.DataManager.getInstance().addMeal(m);
            refresh();
        }
    }

    private void showEditDialog(Meal m) {
        ModernTextField nameField = new ModernTextField(m.getName());
        String[] categories = { "Filipino", "Japanese", "Korean", "Chinese", "Thai", "American", "Italian", "French",
                "Spanish", "Mexican", "Middle Eastern", "Fast Food" };
        ModernComboBox<String> catBox = new ModernComboBox<>(categories);
        catBox.setSelectedItem(m.getCategory());
        ModernComboBox<Meal.ScheduleType> typeBox = new ModernComboBox<>(Meal.ScheduleType.values());
        typeBox.setSelectedItem(m.getScheduleType());
        ModernTextArea descArea = new ModernTextArea(m.getDescription(), 4, 30);

        final String[] dialogImagePath = { m.getImagePath() != null ? m.getImagePath() : "" };
        ModernButton uploadBtn = new ModernButton("Choose Image File", false);
        uploadBtn.setPreferredSize(new Dimension(140, 36));

        String initialLabelText = "No file selected";
        if (m.getImagePath() != null && !m.getImagePath().isEmpty()) {
            File f = new File(m.getImagePath());
            initialLabelText = f.getName();
        }
        JLabel pathLabel = new JLabel(initialLabelText);
        pathLabel.setFont(ThemeManager.FONT_SM);
        pathLabel.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        uploadBtn.addActionListener(e -> {
            Window owner = SwingUtilities.getWindowAncestor(this);
            Frame frame = owner instanceof Frame ? (Frame) owner : null;
            FileDialog chooser = new FileDialog(frame, "Select Meal Image", FileDialog.LOAD);
            chooser.setFilenameFilter((dir, name) -> {
                String lower = name.toLowerCase();
                return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
            });
            chooser.setVisible(true);

            String dir = chooser.getDirectory();
            String fileName = chooser.getFile();

            if (dir != null && fileName != null) {
                String lower = fileName.toLowerCase();
                if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png")) {
                    ModernDialog.showMessage(this,
                            "Please select a JPG or PNG image.",
                            "Invalid File Type");
                    return;
                }

                File file = new File(dir, fileName);
                if (file.isFile() && file.canRead()) {
                    ImageIcon testIcon = new ImageIcon(file.getAbsolutePath());
                    if (testIcon.getIconWidth() > 0) {
                        dialogImagePath[0] = file.getAbsolutePath();
                        pathLabel.setText(file.getName());
                    } else {
                        ModernDialog.showMessage(this,
                                "Could not load the selected file. Please choose a valid image.",
                                "Invalid Image");
                    }
                }
            }
        });

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(500, 350));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Meal Name"), gbc);
        gbc.gridy = 1;
        panel.add(nameField, gbc);

        gbc.gridy = 2;
        panel.add(new JLabel("Category"), gbc);
        gbc.gridy = 3;
        panel.add(catBox, gbc);

        gbc.gridy = 4;
        panel.add(new JLabel("Schedule"), gbc);
        gbc.gridy = 5;
        panel.add(typeBox, gbc);

        gbc.gridy = 6;
        panel.add(new JLabel("Description"), gbc);
        gbc.gridy = 7;
        JScrollPane scroll = new JScrollPane(descArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, gbc);

        gbc.gridy = 8;
        panel.add(uploadBtn, gbc);
        gbc.gridy = 9;
        panel.add(pathLabel, gbc);

        boolean confirmed = ModernDialog.showConfirmPanel(this, panel, "Edit Meal Suggestion");
        if (confirmed) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                ModernDialog.showMessage(this, "Please enter a meal name.", "Validation Error");
                return;
            }
            m.setName(name);
            m.setCategory((String) catBox.getSelectedItem());
            m.setDescription(descArea.getText());
            m.setScheduleType((Meal.ScheduleType) typeBox.getSelectedItem());
            m.setImagePath(dialogImagePath[0]);
            refresh();
        }
    }

    private class MealItem extends ModernCard {
        public MealItem(Meal m) {
            super(ThemeManager.RADIUS_MD);
            setLayout(new BorderLayout(0, 10));
            setPreferredSize(new Dimension(300, 280));
            setBackground(Color.WHITE);

            JPanel header = new JPanel(new BorderLayout(10, 0));
            header.setOpaque(false);

            String icon = m.getScheduleType() == Meal.ScheduleType.BREAKFAST ? "🌅"
                    : (m.getScheduleType() == Meal.ScheduleType.LUNCH ? "☀️" : "🌙");
            JLabel iconL = new JLabel(icon);
            iconL.setFont(new Font("SansSerif", Font.PLAIN, 24));

            JPanel titleGroup = new JPanel(new GridLayout(2, 1));
            titleGroup.setOpaque(false);
            JLabel name = new JLabel(m.getName());
            name.setFont(ThemeManager.FONT_BASE);
            JLabel type = new JLabel(m.getScheduleType().toString().toLowerCase());
            type.setFont(ThemeManager.FONT_SM);
            type.setForeground(new Color(234, 88, 12));
            type.setOpaque(true);
            type.setBackground(new Color(254, 243, 199));
            type.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            titleGroup.add(name);

            JPanel typeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            typeWrap.setOpaque(false);
            typeWrap.add(type);
            titleGroup.add(typeWrap);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);

            IconButton editBtn = new IconButton(IconButton.IconType.EDIT);
            editBtn.addActionListener(e -> showEditDialog(m));

            IconButton delBtn = new IconButton(IconButton.IconType.DELETE);
            delBtn.addActionListener(e -> {
                boolean confirmed = ModernDialog.showConfirm(
                        SwingUtilities.getWindowAncestor(this),
                        "Are you sure you want to delete this meal suggestion?",
                        "Confirm Deletion");
                if (confirmed) {
                    allMeals.remove(m);
                    refresh();
                }
            });

            actions.add(editBtn);
            actions.add(delBtn);

            header.add(iconL, BorderLayout.WEST);
            header.add(titleGroup, BorderLayout.CENTER);
            header.add(actions, BorderLayout.EAST);

            JPanel centerContent = new JPanel(new BorderLayout(0, 10));
            centerContent.setOpaque(false);

            JComponent visualComp = null;
            if (m.getImagePath() != null && !m.getImagePath().isEmpty()) {
                File imageFile = new File(m.getImagePath());
                if (imageFile.isFile()) {
                    ImageIcon imgIcon = new ImageIcon(imageFile.getAbsolutePath());
                    if (imgIcon.getIconWidth() > 0) {
                        visualComp = new CoverImageComponent(imgIcon.getImage(), ThemeManager.RADIUS_SM);
                    }
                }
            }

            if (visualComp == null) {
                // High-quality, modern, custom vector food placeholder for clean grid
                // alignment!
                visualComp = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(ThemeManager.COLOR_OVERLAY);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ThemeManager.RADIUS_SM, ThemeManager.RADIUS_SM);
                        g2.setColor(ThemeManager.COLOR_TEXT_MUTED);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 36));
                        FontMetrics fm = g2.getFontMetrics();
                        String emoji = "🍲";
                        g2.drawString(emoji, (getWidth() - fm.stringWidth(emoji)) / 2,
                                (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                        g2.dispose();
                    }
                };
            }
            visualComp.setPreferredSize(new Dimension(260, 120));
            visualComp.setMaximumSize(new Dimension(260, 120));
            visualComp.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel cuisine = new JLabel("🏷 " + m.getCategory());
            cuisine.setFont(ThemeManager.FONT_SM);
            cuisine.setForeground(ThemeManager.COLOR_BRAND);
            cuisine.setAlignmentX(Component.LEFT_ALIGNMENT);

            // Group visual element and cuisine tag together vertically
            JPanel mediaGroup = new JPanel();
            mediaGroup.setLayout(new BoxLayout(mediaGroup, BoxLayout.Y_AXIS));
            mediaGroup.setOpaque(false);
            mediaGroup.setPreferredSize(new Dimension(260, 145));
            mediaGroup.setMaximumSize(new Dimension(260, 145));
            mediaGroup.add(visualComp);
            mediaGroup.add(Box.createRigidArea(new Dimension(0, 6))); // 6px tight spacer directly below the picture!
            mediaGroup.add(cuisine);

            // Wrap in centered FlowLayout to keep the size compact, non-stretching, and
            // neatly aligned!
            JPanel visualWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            visualWrapper.setOpaque(false);
            visualWrapper.add(mediaGroup);

            centerContent.add(visualWrapper, BorderLayout.NORTH);

            JTextArea desc = new JTextArea(m.getDescription());
            desc.setFont(ThemeManager.FONT_SM);
            desc.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
            desc.setLineWrap(true);
            desc.setWrapStyleWord(true);
            desc.setEditable(false);
            desc.setOpaque(false);
            desc.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20)); // Match the image boundary
            centerContent.add(desc, BorderLayout.CENTER);

            add(header, BorderLayout.NORTH);
            add(centerContent, BorderLayout.CENTER);
        }
    }

    // Custom non-stretching object-fit Cover image component
    private static class CoverImageComponent extends JComponent {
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
            java.awt.geom.RoundRectangle2D rect = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, radius, radius);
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
}
