package com.watchlist.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

public class SummaryPanel extends JPanel {
    private final JLabel lblBacklogTimeValue;
    private final JLabel lblCompletedTimeValue;
    private final JLabel lblNotCompleteCountValue;
    private final JLabel lblCompletedCountValue;
    private final JLabel lblTotalCountValue;

    public SummaryPanel() {
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 6, 14));
        setLayout(new GridLayout(1, 5, 12, 0));

        lblBacklogTimeValue = createValueLabel(UITheme.PINK_DARK);
        lblCompletedTimeValue = createValueLabel(UITheme.SKY_DARK);
        lblNotCompleteCountValue = createValueLabel(UITheme.LEMON_DARK);
        lblCompletedCountValue = createValueLabel(UITheme.MINT_DARK);
        lblTotalCountValue = createValueLabel(UITheme.LAVENDER_DARK);

        lblBacklogTimeValue.setText("0h 0m");
        lblCompletedTimeValue.setText("0h 0m");
        lblNotCompleteCountValue.setText("0");
        lblCompletedCountValue.setText("0");
        lblTotalCountValue.setText("0");

        add(createBentoCard("BACKLOG WATCH TIME", lblBacklogTimeValue, UITheme.PINK_BG, UITheme.PINK_BORDER, UITheme.PINK_DARK));
        add(createBentoCard("COMPLETED TIME", lblCompletedTimeValue, UITheme.SKY_BG, UITheme.SKY_BORDER, UITheme.SKY_DARK));
        add(createBentoCard("NOT COMPLETE", lblNotCompleteCountValue, UITheme.LEMON_BG, UITheme.LEMON_BORDER, UITheme.LEMON_DARK));
        add(createBentoCard("COMPLETED ITEMS", lblCompletedCountValue, UITheme.MINT_BG, UITheme.MINT_BORDER, UITheme.MINT_DARK));
        add(createBentoCard("TOTAL WATCHLIST", lblTotalCountValue, UITheme.LAVENDER_BG, UITheme.LAVENDER_BORDER, UITheme.LAVENDER_DARK));
    }

    private JLabel createValueLabel(Color fg) {
        JLabel lbl = new JLabel("0");
        lbl.setFont(UITheme.FONT_METRIC);
        lbl.setForeground(fg);
        return lbl;
    }

    private JPanel createBentoCard(String title, JLabel valueLabel, Color bg, Color border, Color titleColor) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(bg, border, 18);
        card.setLayout(new BorderLayout(4, 4));
        card.setBorder(new EmptyBorder(10, 14, 12, 14));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_SMALL);
        lblTitle.setForeground(titleColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void updateStats(Map<String, Object> stats) {
        if (stats == null) return;

        long backlogMin = stats.get("totalBacklogMinutes") != null ? ((Number) stats.get("totalBacklogMinutes")).longValue() : 0;
        long completedMin = stats.get("totalCompletedMinutes") != null ? ((Number) stats.get("totalCompletedMinutes")).longValue() : 0;

        lblBacklogTimeValue.setText(formatMinutes(backlogMin));
        lblCompletedTimeValue.setText(formatMinutes(completedMin));

        int notComplete = stats.get("notCompleteCount") != null ? ((Number) stats.get("notCompleteCount")).intValue() : 0;
        int complete = stats.get("completeCount") != null ? ((Number) stats.get("completeCount")).intValue() : 0;
        int total = notComplete + complete;

        lblNotCompleteCountValue.setText(notComplete + " items");
        lblCompletedCountValue.setText(complete + " items");
        lblTotalCountValue.setText(total + " items");
    }

    private String formatMinutes(long totalMinutes) {
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        if (hours > 0) {
            return hours + "h " + mins + "m";
        }
        return mins + "m";
    }
}
