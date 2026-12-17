package ui.panels;

import model.Roommate;
import theme.ThemeManager;
import ui.components.ModernButton;
import ui.components.ModernCard;
import ui.components.IconButton;
import ui.components.ModernTextField;
import ui.components.ModernComboBox;
import ui.components.ModernDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.List;

public class RoommatePanel extends JPanel {
    private List<Roommate> roommates;
    private JPanel listContainer;
    private JLabel totalLabel, activeLabel, inactiveLabel;

    public RoommatePanel() {
        this.roommates = model.DataManager.getInstance().getRoommates();
        setLayout(new BorderLayout());
        setBackground(ThemeManager.COLOR_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        initHeader();
        initSummary();
        initList();

        refresh();
    }

    public void refresh() {
        listContainer.removeAll();
        for (Roommate r : roommates) {
            listContainer.add(new RoommateItem(r));
            listContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        updateSummary();
        listContainer.revalidate();
        listContainer.repaint();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        textGroup.setOpaque(false);

        JLabel title = new JLabel("Roommates");
        title.setFont(ThemeManager.FONT_XL);
        title.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Manage boarding house members and their voting participation.");
        subtitle.setFont(ThemeManager.FONT_SM);
        subtitle.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);

        textGroup.add(title);
        textGroup.add(subtitle);
        header.add(textGroup, BorderLayout.WEST);

        ModernButton addBtn = new ModernButton("+ Add Roommate", true);
        addBtn.setPreferredSize(new Dimension(150, 38));
        addBtn.addActionListener(e -> showAddDialog());
        header.add(addBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void initSummary() {
        JPanel summary = new JPanel(new GridLayout(1, 3, 20, 0));
        summary.setOpaque(false);
        summary.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));

        totalLabel = new JLabel("0");
        activeLabel = new JLabel("0");
        inactiveLabel = new JLabel("0");

        summary.add(
                createStatCard("Total", totalLabel, ThemeManager.COLOR_BRAND_LIGHT, "👥", ThemeManager.COLOR_BRAND));
        summary.add(createStatCard("Active", activeLabel, new Color(236, 253, 245), "●", new Color(16, 185, 129)));
        summary.add(createStatCard("Inactive", inactiveLabel, new Color(243, 244, 246), "○",
                ThemeManager.COLOR_TEXT_MUTED));

        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setOpaque(false);
        Component header = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (header != null)
            northWrapper.add(header, BorderLayout.NORTH);
        northWrapper.add(summary, BorderLayout.CENTER);
        add(northWrapper, BorderLayout.NORTH);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color iconBg, String icon, Color iconColor) {
        ModernCard card = new ModernCard(ThemeManager.RADIUS_LG);
        card.setLayout(new BorderLayout(15, 0));
        card.setPreferredSize(new Dimension(200, 100));

        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fill(new Ellipse2D.Float(0, 0, getWidth(), getHeight()));
                g2.setColor(iconColor);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(icon, (getWidth() - fm.stringWidth(icon)) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        iconCircle.setPreferredSize(new Dimension(45, 45));
        iconCircle.setOpaque(false);

        JPanel textGroup = new JPanel(new GridLayout(2, 1));
        textGroup.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(ThemeManager.FONT_SM);
        t.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
        valueLabel.setFont(ThemeManager.FONT_XL);
        valueLabel.setForeground(ThemeManager.COLOR_TEXT_PRIMARY);
        textGroup.add(t);
        textGroup.add(valueLabel);

        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        left.add(iconCircle);
        card.add(left, BorderLayout.WEST);
        card.add(textGroup, BorderLayout.CENTER);
        return card;
    }

    private void initList() {
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setOpaque(false);
        JLabel label = new JLabel("All Roommates");
        label.setFont(ThemeManager.FONT_LG);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainContent.add(label, BorderLayout.NORTH);
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setOpaque(false);
        JScrollPane scroll = new JScrollPane(listContainer);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        mainContent.add(scroll, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private void updateSummary() {
        int total = roommates.size();
        int active = (int) roommates.stream().filter(Roommate::isActive).count();
        int inactive = total - active;
        totalLabel.setText(String.valueOf(total));
        activeLabel.setText(String.valueOf(active));
        inactiveLabel.setText(String.valueOf(inactive));
    }

    private void showAddDialog() {
        ModernTextField nameField = new ModernTextField();
        ModernTextField spaceField = new ModernTextField();
        ModernComboBox<String> statusBox = new ModernComboBox<>(new String[] { "Active", "Inactive" });
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 10));
        panel.add(new JLabel("Roommate Name"));
        panel.add(nameField);
        panel.add(new JLabel("Assigned Bed/Space"));
        panel.add(spaceField);
        panel.add(new JLabel("Stay Status"));
        panel.add(statusBox);
        boolean confirmed = ModernDialog.showConfirmPanel(this, panel, "Add New Roommate");
        if (confirmed) {
            Roommate r = new Roommate(nameField.getText(), spaceField.getText());
            r.setActive(statusBox.getSelectedItem().equals("Active"));
            model.DataManager.getInstance().addRoommate(r);
            refresh();
        }
    }

    private void showEditDialog(Roommate r) {
        ModernTextField nameField = new ModernTextField(r.getName());
        ModernTextField spaceField = new ModernTextField(r.getAssignedSpace());
        ModernComboBox<String> statusBox = new ModernComboBox<>(new String[] { "Active", "Inactive" });
        statusBox.setSelectedItem(r.isActive() ? "Active" : "Inactive");
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 10));
        panel.add(new JLabel("Roommate Name"));
        panel.add(nameField);
        panel.add(new JLabel("Assigned Bed/Space"));
        panel.add(spaceField);
        panel.add(new JLabel("Stay Status"));
        panel.add(statusBox);
        boolean confirmed = ModernDialog.showConfirmPanel(this, panel, "Edit Roommate");
        if (confirmed) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                ModernDialog.showMessage(this, "Please enter a roommate name.", "Validation Error");
                return;
            }
            r.setName(name);
            r.setAssignedSpace(spaceField.getText().trim());
            r.setActive(statusBox.getSelectedItem().equals("Active"));
            refresh();
        }
    }

    private class RoommateItem extends ModernCard {
        public RoommateItem(Roommate r) {
            super(ThemeManager.RADIUS_MD);
            setLayout(new BorderLayout(20, 0));
            setPreferredSize(new Dimension(0, 80));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            setBackground(Color.WHITE);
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
                    g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                    String initial = r.getName().isEmpty() ? "?" : r.getName().substring(0, 1).toUpperCase();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(initial, (getWidth() - fm.stringWidth(initial)) / 2,
                            (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            };
            avatar.setPreferredSize(new Dimension(32, 44));
            avatar.setOpaque(false);
            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setOpaque(false);
            JLabel nameLabel = new JLabel(r.getName());
            nameLabel.setFont(ThemeManager.FONT_BASE);
            JLabel bed = new JLabel("🛏 " + r.getAssignedSpace());
            bed.setFont(ThemeManager.FONT_SM);
            bed.setForeground(ThemeManager.COLOR_TEXT_SECONDARY);
            info.add(nameLabel);
            info.add(bed);
            JPanel right = new JPanel(new GridBagLayout());
            right.setOpaque(false);
            GridBagConstraints rGbc = new GridBagConstraints();
            rGbc.insets = new Insets(0, 15, 0, 0);

            JLabel status = new JLabel(r.isActive() ? "● Active" : "○ Inactive");
            status.setFont(ThemeManager.FONT_SM);
            status.setForeground(r.isActive() ? new Color(16, 185, 129) : ThemeManager.COLOR_TEXT_MUTED);
            status.setOpaque(true);
            status.setBackground(r.isActive() ? new Color(236, 253, 245) : new Color(243, 244, 246));
            status.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            IconButton editBtn = new IconButton(IconButton.IconType.EDIT);
            editBtn.addActionListener(e -> showEditDialog(r));

            IconButton deleteBtn = new IconButton(IconButton.IconType.DELETE);
            deleteBtn.addActionListener(e -> {
                boolean confirmed = ModernDialog.showConfirm(
                        SwingUtilities.getWindowAncestor(this),
                        "Are you sure you want to delete " + r.getName() + "?",
                        "Confirm Deletion");
                if (confirmed) {
                    model.DataManager.getInstance().getRoommates().remove(r);
                    refresh();
                }
            });

            right.add(status, rGbc);
            right.add(editBtn, rGbc);
            right.add(deleteBtn, rGbc);
            add(avatar, BorderLayout.WEST);
            add(info, BorderLayout.CENTER);
            add(right, BorderLayout.EAST);
        }
    }
}
