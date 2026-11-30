package com.watchlist.ui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class EpisodeButtonsCellRenderer extends JPanel implements TableCellRenderer {
    private final JButton btnMinus = new JButton("-");
    private final JLabel lblProgress = new JLabel("", SwingConstants.CENTER);
    private final JButton btnPlus = new JButton("+");

    public EpisodeButtonsCellRenderer() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 4, 1));
        setOpaque(true);

        btnMinus.setMargin(new Insets(1, 6, 1, 6));
        btnPlus.setMargin(new Insets(1, 6, 1, 6));
        btnMinus.setFocusable(false);
        btnPlus.setFocusable(false);
        lblProgress.setFont(new Font("SansSerif", Font.PLAIN, 12));

        add(btnMinus);
        add(lblProgress);
        add(btnPlus);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (isSelected) {
            setBackground(table.getSelectionBackground());
            lblProgress.setForeground(table.getSelectionForeground());
        } else {
            setBackground(table.getBackground());
            lblProgress.setForeground(table.getForeground());
        }

        lblProgress.setText(value != null ? value.toString() : "");
        return this;
    }
}
