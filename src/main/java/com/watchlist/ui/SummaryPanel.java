package com.watchlist.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Map;

public class SummaryPanel extends JPanel {
    private final JLabel lblBacklogTime;
    private final JLabel lblCompletedTime;
    private final JLabel lblNotCompleteCount;
    private final JLabel lblCompletedCount;
    private final JLabel lblTotalCount;

    public SummaryPanel() {
        setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(EtchedBorder.LOWERED),
                        "Watchlist Summary & Time Analytics",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 12)
                ),
                new EmptyBorder(8, 12, 8, 12)
        ));
        setLayout(new GridLayout(2, 3, 16, 6));

        lblBacklogTime = createMetricLabel("Backlog Watch Time: ", "0h 0m");
        lblCompletedTime = createMetricLabel("Completed Watch Time: ", "0h 0m");
        lblNotCompleteCount = createMetricLabel("Not Complete Items: ", "0");
        lblCompletedCount = createMetricLabel("Completed Items: ", "0");
        lblTotalCount = createMetricLabel("Total Items: ", "0");

        add(lblBacklogTime);
        add(lblCompletedTime);
        add(lblTotalCount);
        add(lblNotCompleteCount);
        add(lblCompletedCount);
        add(new JLabel("")); // Filler for 2x3 grid
    }

    private JLabel createMetricLabel(String title, String initialValue) {
        JLabel label = new JLabel(formatHtml(title, initialValue));
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return label;
    }

    private String formatHtml(String title, String val) {
        return "<html><b>" + title + "</b><font color='#004080'>" + val + "</font></html>";
    }

    public void updateStats(Map<String, Object> stats) {
        if (stats == null) return;

        long backlogMin = stats.get("totalBacklogMinutes") != null ? ((Number) stats.get("totalBacklogMinutes")).longValue() : 0;
        long completedMin = stats.get("totalCompletedMinutes") != null ? ((Number) stats.get("totalCompletedMinutes")).longValue() : 0;

        lblBacklogTime.setText(formatHtml("Backlog Watch Time: ", formatMinutes(backlogMin)));
        lblCompletedTime.setText(formatHtml("Completed Watch Time: ", formatMinutes(completedMin)));

        int notComplete = stats.get("notCompleteCount") != null ? ((Number) stats.get("notCompleteCount")).intValue() : 0;
        int complete = stats.get("completeCount") != null ? ((Number) stats.get("completeCount")).intValue() : 0;
        int total = notComplete + complete;

        lblNotCompleteCount.setText(formatHtml("Not Complete Items: ", String.valueOf(notComplete)));
        lblCompletedCount.setText(formatHtml("Completed Items: ", String.valueOf(complete)));
        lblTotalCount.setText(formatHtml("Total Items: ", String.valueOf(total)));
    }

    private String formatMinutes(long totalMinutes) {
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        if (hours > 0) {
            return hours + "h " + mins + "m (" + totalMinutes + "m)";
        }
        return mins + "m";
    }
}
