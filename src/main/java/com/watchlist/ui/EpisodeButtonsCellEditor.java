package com.watchlist.ui;

import com.watchlist.repository.WatchItemRepository;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EpisodeButtonsCellEditor extends AbstractCellEditor implements TableCellEditor {
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 1));
    private final JButton btnMinus = new JButton("-");
    private final JLabel lblProgress = new JLabel("", SwingConstants.CENTER);
    private final JButton btnPlus = new JButton("+");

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
        btnMinus.setMargin(new Insets(1, 6, 1, 6));
        btnPlus.setMargin(new Insets(1, 6, 1, 6));
        lblProgress.setFont(new Font("SansSerif", Font.PLAIN, 12));

        panel.add(btnMinus);
        panel.add(lblProgress);
        panel.add(btnPlus);

        btnMinus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentItemId != -1) {
                    fireEditingStopped();
                    repository.decrementEpisode(currentItemId);
                    mainFrame.refreshAllData();
                }
            }
        });

        btnPlus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentItemId != -1) {
                    fireEditingStopped();
                    repository.incrementEpisode(currentItemId);
                    mainFrame.refreshAllData();
                }
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        currentValue = value != null ? value.toString() : "";
        lblProgress.setText(currentValue);

        panel.setBackground(table.getSelectionBackground());
        lblProgress.setForeground(table.getSelectionForeground());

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
