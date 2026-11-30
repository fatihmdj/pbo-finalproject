package com.watchlist.ui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class EpisodeButtonsCellRenderer extends JPanel implements TableCellRenderer {
    private final UITheme.PillButton btnMinus = new UITheme.PillButton("-", UITheme.PINK_BG, UITheme.PINK_DARK, UITheme.PINK_BORDER, 12);
    private final JLabel lblProgress = new JLabel("", SwingConstants.CENTER);
    private final UITheme.PillButton btnPlus = new UITheme.PillButton("+", UITheme.MINT_BG, UITheme.MINT_DARK, UITheme.MINT_BORDER, 12);

    public EpisodeButtonsCellRenderer() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 6, 4));
        setOpaque(true);

        btnMinus.setMargin(new Insets(1, 8, 2, 8));
        btnPlus.setMargin(new Insets(1, 8, 2, 8));
        btnMinus.setFocusable(false);
        btnPlus.setFocusable(false);

        lblProgress.setFont(UITheme.FONT_BOLD);
        lblProgress.setPreferredSize(new Dimension(54, 22));

        add(btnMinus);
        add(lblProgress);
        add(btnPlus);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (isSelected) {
            setBackground(UITheme.BG_SELECTED_ROW);
        } else {
            setBackground(row % 2 == 0 ? UITheme.BG_WHITE : UITheme.BG_CREAM);
        }
        lblProgress.setForeground(UITheme.TEXT_DARK);
        lblProgress.setText(value != null ? value.toString() : "");
        return this;
    }
}
