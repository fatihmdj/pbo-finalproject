package com.watchlist.ui;

import com.watchlist.repository.WatchItemRepository;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;

public class EpisodeButtonsCellEditor extends AbstractCellEditor implements TableCellEditor {
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
    private final UITheme.PillButton btnMinus = new UITheme.PillButton("-", UITheme.PINK_BG, UITheme.PINK_DARK, UITheme.PINK_BORDER, 12);
    private final JLabel lblProgress = new JLabel("", SwingConstants.CENTER);
    private final UITheme.PillButton btnPlus = new UITheme.PillButton("+", UITheme.MINT_BG, UITheme.MINT_DARK, UITheme.MINT_BORDER, 12);

    private final WatchItemRepository repository;
    private final MainFrame mainFrame;
    private final JTable table;
    private String currentValue = "";
    private int currentItemId = -1;

    public EpisodeButtonsCellEditor(JTable table, WatchItemRepository repository, MainFrame mainFrame) {
        this.table = table;
        this.repository = repository;
        this.mainFrame = mainFrame;

        panel.setOpaque(true);
        btnMinus.setMargin(new Insets(1, 8, 2, 8));
        btnPlus.setMargin(new Insets(1, 8, 2, 8));

        lblProgress.setFont(UITheme.FONT_BOLD);
        lblProgress.setPreferredSize(new Dimension(54, 22));

        panel.add(btnMinus);
        panel.add(lblProgress);
        panel.add(btnPlus);

        btnMinus.addActionListener(e -> {
            if (currentItemId != -1) {
                fireEditingStopped();
                repository.decrementEpisode(currentItemId);
                mainFrame.refreshAllData();
            }
        });

        btnPlus.addActionListener(e -> {
            if (currentItemId != -1) {
                fireEditingStopped();
                repository.incrementEpisode(currentItemId);
                mainFrame.refreshAllData();
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        currentValue = value != null ? value.toString() : "";
        lblProgress.setText(currentValue);

        panel.setBackground(UITheme.BG_SELECTED_ROW);
        lblProgress.setForeground(UITheme.TEXT_DARK);

        int modelRow = table.convertRowIndexToModel(row);
        Object idVal = table.getModel().getValueAt(modelRow, 0);
        if (idVal instanceof Integer) {
            currentItemId = (Integer) idVal;
        } else if (idVal != null) {
            try {
                currentItemId = Integer.parseInt(idVal.toString());
            } catch (NumberFormatException ignored) {
                currentItemId = -1;
            }
        } else {
            currentItemId = -1;
        }

        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return currentValue;
    }
}
