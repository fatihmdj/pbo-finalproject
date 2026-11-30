package com.watchlist.ui;

import com.watchlist.model.WatchItem;
import com.watchlist.repository.WatchItemRepository;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.net.URI;

public class GachaPickerDialog extends JDialog {
    private final WatchItemRepository repository;
    private final JSpinner spnMaxMinutes = new JSpinner(new SpinnerNumberModel(0, 0, 600, 10));
    private final JTextField txtMoodTag = new JTextField(12);
    private final JButton btnPick = new JButton("🎲 Pick Random!");
    private final JButton btnLaunch = new JButton("Launch Platform URL 🚀");
    private final JButton btnClose = new JButton("Close");

    private final JLabel lblResultTitle = new JLabel("Click 'Pick Random!' to roll your watchlist.", SwingConstants.CENTER);
    private final JLabel lblResultDetails = new JLabel("", SwingConstants.CENTER);
    private WatchItem currentPick = null;

    public GachaPickerDialog(Frame owner, WatchItemRepository repository) {
        super(owner, "Gacha Picker - What to Watch Tonight?", true);
        this.repository = repository;

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        setSize(520, 360);
        setMinimumSize(new Dimension(500, 340));
        setResizable(false);

        // Filter / Controls Panel (2-row clean layout)
        JPanel controlsPanel = new JPanel(new GridLayout(2, 1, 4, 6));
        controlsPanel.setBorder(new EmptyBorder(8, 12, 4, 12));

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        inputRow.add(new JLabel("Max Mins (0=Any):"));
        inputRow.add(spnMaxMinutes);
        inputRow.add(new JLabel("Mood Tag:"));
        inputRow.add(txtMoodTag);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnRow.add(btnPick);

        controlsPanel.add(inputRow);
        controlsPanel.add(btnRow);
        add(controlsPanel, BorderLayout.NORTH);

        // Center Highlight Display
        JPanel displayPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        displayPanel.setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(EtchedBorder.LOWERED),
                        "Roll Result",
                        TitledBorder.CENTER,
                        TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 13)
                ),
                new EmptyBorder(16, 16, 16, 16)
        ));

        lblResultTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblResultTitle.setForeground(new Color(25, 75, 140));

        lblResultDetails.setFont(new Font("SansSerif", Font.PLAIN, 13));

        displayPanel.add(lblResultTitle);
        displayPanel.add(lblResultDetails);
        add(displayPanel, BorderLayout.CENTER);

        // Bottom Actions
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnLaunch.setEnabled(false);
        buttonPanel.add(btnLaunch);
        buttonPanel.add(btnClose);
        add(buttonPanel, BorderLayout.SOUTH);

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
            lblResultTitle.setText("No matching items found in Unfinished Watchlist!");
            lblResultDetails.setText("Try loosening your max minutes or mood tag filter.");
            btnLaunch.setEnabled(false);
            currentPick = null;
        } else {
            currentPick = item;
            lblResultTitle.setText("🎉 " + item.getTitle());
            String platform = (item.getPlatformName() != null && !item.getPlatformName().isBlank()) ? item.getPlatformName() : "Unknown Platform";
            lblResultDetails.setText(String.format("[%s] • %d eps • %d min/ep (~%d min total) • %s",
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
