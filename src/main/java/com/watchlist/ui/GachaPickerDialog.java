package com.watchlist.ui;

import com.watchlist.model.WatchItem;
import com.watchlist.repository.WatchItemRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;

public class GachaPickerDialog extends JDialog {
    private final WatchItemRepository repository;
    private final JSpinner spnMaxMinutes = new JSpinner(new SpinnerNumberModel(0, 0, 600, 10));
    private final JTextField txtMoodTag = new JTextField(12);
    private final UITheme.PillButton btnPick = new UITheme.PillButton("Pick Random!", UITheme.LAVENDER_ACCENT, Color.WHITE, UITheme.LAVENDER_DARK, 18);
    private final UITheme.PillButton btnLaunch = new UITheme.PillButton("Launch Platform URL", UITheme.MINT_BG, UITheme.MINT_DARK, UITheme.MINT_BORDER, 16);
    private final UITheme.PillButton btnClose = new UITheme.PillButton("Close", UITheme.BG_SUBTLE, UITheme.TEXT_MUTED, UITheme.BORDER_WARM, 16);

    private final JLabel lblResultTitle = new JLabel("Click 'Pick Random!' to roll your watchlist.", SwingConstants.CENTER);
    private final JLabel lblResultDetails = new JLabel("Filter by max duration or mood tag above", SwingConstants.CENTER);
    private WatchItem currentPick = null;

    public GachaPickerDialog(Frame owner, WatchItemRepository repository) {
        super(owner, "Gacha Picker - What to Watch Tonight?", true);
        this.repository = repository;

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_CREAM);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        setSize(540, 390);
        setMinimumSize(new Dimension(520, 360));
        setResizable(false);

        UITheme.styleTextField(txtMoodTag);

        // Filter / Controls Card
        UITheme.RoundedPanel controlsPanel = new UITheme.RoundedPanel(UITheme.BG_WHITE, UITheme.LAVENDER_BORDER, 18);
        controlsPanel.setLayout(new GridLayout(2, 1, 4, 8));
        controlsPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        inputRow.setOpaque(false);
        JLabel lblMax = new JLabel("Max Mins (0=Any):");
        lblMax.setFont(UITheme.FONT_BOLD);
        JLabel lblMood = new JLabel("Mood Tag:");
        lblMood.setFont(UITheme.FONT_BOLD);
        inputRow.add(lblMax);
        inputRow.add(spnMaxMinutes);
        inputRow.add(lblMood);
        inputRow.add(txtMoodTag);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnPick);

        controlsPanel.add(inputRow);
        controlsPanel.add(btnRow);
        root.add(controlsPanel, BorderLayout.NORTH);

        // Center Pastel Highlight Card
        UITheme.RoundedPanel displayPanel = new UITheme.RoundedPanel(UITheme.LAVENDER_BG, UITheme.LAVENDER_BORDER, 20);
        displayPanel.setLayout(new BorderLayout(6, 6));
        displayPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBadge = new JLabel("TONIGHT'S PICK", SwingConstants.CENTER);
        lblBadge.setFont(UITheme.FONT_SMALL);
        lblBadge.setForeground(UITheme.LAVENDER_DARK);

        lblResultTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblResultTitle.setForeground(UITheme.TEXT_DARK);

        lblResultDetails.setFont(UITheme.FONT_BODY);
        lblResultDetails.setForeground(UITheme.LAVENDER_DARK);

        displayPanel.add(lblBadge, BorderLayout.NORTH);
        displayPanel.add(lblResultTitle, BorderLayout.CENTER);
        displayPanel.add(lblResultDetails, BorderLayout.SOUTH);
        root.add(displayPanel, BorderLayout.CENTER);

        // Bottom Actions
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttonPanel.setOpaque(false);
        btnLaunch.setEnabled(false);
        buttonPanel.add(btnLaunch);
        buttonPanel.add(btnClose);
        root.add(buttonPanel, BorderLayout.SOUTH);

        // Event Listeners
        btnPick.addActionListener(e -> rollRandomItem());
        btnLaunch.addActionListener(e -> launchUrl());
        btnClose.addActionListener(e -> dispose());

        setLocationRelativeTo(getOwner());
    }

    private void rollRandomItem() {
        int maxMin = (int) spnMaxMinutes.getValue();
        Integer maxParam = maxMin > 0 ? maxMin : null;
        String moodParam = txtMoodTag.getText().trim();
        if (moodParam.isEmpty()) {
            moodParam = null;
        }

        WatchItem item = repository.getRandomUnfinished(maxParam, moodParam);
        if (item == null) {
            lblResultTitle.setText("No matching items found!");
            lblResultDetails.setText("Try loosening your max minutes or mood tag filter.");
            btnLaunch.setEnabled(false);
            currentPick = null;
        } else {
            currentPick = item;
            lblResultTitle.setText(item.getTitle());
            String platform = (item.getPlatformName() != null && !item.getPlatformName().isBlank()) ? item.getPlatformName() : "Unknown Platform";
            lblResultDetails.setText(String.format("[%s]  •  %d eps  •  %d min/ep (~%d min left)  •  %s",
                    item.getMediaType(),
                    item.getTotalEpisodes(),
                    item.getAvgDurationMin(),
                    item.getRemainingMinutes(),
                    platform));
            btnLaunch.setEnabled(item.getPlatformUrl() != null && !item.getPlatformUrl().isBlank());
        }
    }

    private void launchUrl() {
        if (currentPick != null && currentPick.getPlatformUrl() != null) {
            try {
                String url = currentPick.getPlatformUrl().trim();
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    Desktop.getDesktop().browse(new URI(url));
                } else {
                    java.io.File file = new java.io.File(url);
                    if (file.exists()) {
                        Desktop.getDesktop().open(file);
                    } else {
                        JOptionPane.showMessageDialog(this, "File or link not found: " + url, "Cannot Launch", JOptionPane.WARNING_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to open link: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
