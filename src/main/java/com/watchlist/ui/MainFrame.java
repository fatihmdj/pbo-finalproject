package com.watchlist.ui;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.BackupService;
import com.watchlist.service.ReminderService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainFrame extends JFrame {
    private final WatchItemRepository repository;
    private final ReminderService reminderService;
    private final BackupService backupService = new BackupService();

    private final SummaryPanel summaryPanel = new SummaryPanel();
    private final JComboBox<String> cmbStatusFilter = new JComboBox<>();
    private final JComboBox<String> cmbTypeFilter = new JComboBox<>();
    private final JComboBox<String> cmbPlatformFilter = new JComboBox<>();
    private final JTextField txtSearch = new JTextField(15);
    private final JButton btnAddItem = new JButton("+ Add Item");
    private final JButton btnGacha = new JButton("🎲 Gacha Picker");
    private final JButton btnReminderSettings = new JButton("⏰ Set Reminder");

    private final JTable tableItems;
    private final DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnLaunchUrl = new JButton("Launch URL 🚀");
    private final JLabel lblStatus = new JLabel("Showing 0 of 0 items");

    private List<WatchItem> currentLoadedItems = new ArrayList<>();

    public MainFrame(WatchItemRepository repository, ReminderService reminderService) {
        super("Local WatchList - Time-Aware Desktop App");
        this.repository = repository;
        this.reminderService = reminderService;

        // Table setup
        String[] columns = {"ID", "Title", "Type", "Status", "Progress", "Episodes (+/-)", "Remaining Time", "Platform"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Column 5 is interactive Episodes (+/-) buttons
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return super.getColumnClass(columnIndex);
            }
        };

        tableItems = new JTable(tableModel);
        tableItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableItems.setRowHeight(28);
        tableItems.getTableHeader().setReorderingAllowed(false);
        sorter = new TableRowSorter<>(tableModel);
        tableItems.setRowSorter(sorter);

        // Custom Comparators for accurate sorting
        sorter.setComparator(1, String.CASE_INSENSITIVE_ORDER);
        sorter.setComparator(4, (o1, o2) -> Double.compare(parseProgressPercent(o1), parseProgressPercent(o2)));
        sorter.setComparator(5, (o1, o2) -> Integer.compare(parseWatchedCount(o1), parseWatchedCount(o2)));
        sorter.setComparator(6, (o1, o2) -> Integer.compare(parseMinutes(o1), parseMinutes(o2)));

        // Progress column renderer
        tableItems.getColumnModel().getColumn(4).setCellRenderer(new ProgressCellRenderer());

        // Episode buttons renderer and editor
        tableItems.getColumnModel().getColumn(5).setCellRenderer(new EpisodeButtonsCellRenderer());
        tableItems.getColumnModel().getColumn(5).setCellEditor(new EpisodeButtonsCellEditor(tableItems, repository, this));
        tableItems.getColumnModel().getColumn(5).setPreferredWidth(140);
        tableItems.getColumnModel().getColumn(5).setMinWidth(120);

        initMenuBar();
        initUI();
        refreshAllData();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu menuFile = new JMenu("File");
        JMenuItem itemExport = new JMenuItem("Export Backup (JSON)");
        JMenuItem itemImport = new JMenuItem("Import Backup (JSON)");
        JMenuItem itemExit = new JMenuItem("Exit");

        itemExport.addActionListener(e -> onExportBackup());
        itemImport.addActionListener(e -> onImportBackup());
        itemExit.addActionListener(e -> onCloseApp());

        menuFile.add(itemExport);
        menuFile.add(itemImport);
        menuFile.addSeparator();
        menuFile.add(itemExit);

        // Tools Menu
        JMenu menuTools = new JMenu("Tools");
        JMenuItem itemGacha = new JMenuItem("Gacha Random Picker");
        JMenuItem itemRecurringReminder = new JMenuItem("Periodic Reminder Settings... ⏰");
        JMenuItem itemRefresh = new JMenuItem("Refresh Data");

        itemGacha.addActionListener(e -> onOpenGacha());
        itemRecurringReminder.addActionListener(e -> onOpenRecurringReminder());
        itemRefresh.addActionListener(e -> refreshAllData());

        menuTools.add(itemGacha);
        menuTools.add(itemRecurringReminder);
        menuTools.add(itemRefresh);

        // Help Menu
        JMenu menuHelp = new JMenu("Help");
        JMenuItem itemAbout = new JMenuItem("About");
        itemAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Local WatchList Desktop App\nPBO Final Project\nBuilt with Java 21 & Pure Java Swing (Metal/Ocean).",
                "About WatchList", JOptionPane.INFORMATION_MESSAGE));
        menuHelp.add(itemAbout);

        menuBar.add(menuFile);
        menuBar.add(menuTools);
        menuBar.add(menuHelp);

        setJMenuBar(menuBar);
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                onCloseApp();
            }
        });

        setSize(1000, 680);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));

        // North: Summary Analytics
        add(summaryPanel, BorderLayout.NORTH);

        // Center: Filter Bar + Table
        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(new EmptyBorder(0, 10, 0, 10));

        // Top Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cmbStatusFilter.addItem("All Statuses");
        for (WatchStatus status : WatchStatus.values()) {
            cmbStatusFilter.addItem(status.name());
        }

        cmbTypeFilter.addItem("All Types");
        for (MediaType type : MediaType.values()) {
            cmbTypeFilter.addItem(type.name());
        }

        cmbPlatformFilter.addItem("All Platforms");

        filterBar.add(new JLabel("Status:"));
        filterBar.add(cmbStatusFilter);
        filterBar.add(new JLabel("Type:"));
        filterBar.add(cmbTypeFilter);
        filterBar.add(new JLabel("Platform:"));
        filterBar.add(cmbPlatformFilter);
        filterBar.add(new JLabel("Search:"));
        filterBar.add(txtSearch);
        filterBar.add(btnAddItem);
        filterBar.add(btnGacha);
        filterBar.add(btnReminderSettings);

        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(tableItems), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // South: Action Buttons & Status Label
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(new EmptyBorder(4, 10, 8, 10));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);
        actionButtons.add(btnLaunchUrl);

        bottomPanel.add(actionButtons, BorderLayout.WEST);
        bottomPanel.add(lblStatus, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Wire Event Listeners
        btnAddItem.addActionListener(e -> onAddItem());
        btnEdit.addActionListener(e -> onEditItem());
        btnDelete.addActionListener(e -> onDeleteItem());
        btnLaunchUrl.addActionListener(e -> onLaunchSelectedUrl());
        btnGacha.addActionListener(e -> onOpenGacha());
        btnReminderSettings.addActionListener(e -> onOpenRecurringReminder());

        cmbStatusFilter.addActionListener(e -> filterTableData());
        cmbTypeFilter.addActionListener(e -> filterTableData());
        cmbPlatformFilter.addActionListener(e -> filterTableData());

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTableData(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTableData(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTableData(); }
        });

        tableItems.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tableItems.getSelectedRow() != -1) {
                    onEditItem();
                }
            }
        });
    }

    private void onAddItem() {
        AddEditDialog dialog = new AddEditDialog(this, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            WatchItem item = dialog.getItem();
            repository.save(item);
            refreshAllData();
        }
    }

    private void onEditItem() {
        int selectedRow = tableItems.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to edit.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = tableItems.convertRowIndexToModel(selectedRow);
        int itemId = (int) tableModel.getValueAt(modelRow, 0);
        WatchItem item = repository.findById(itemId);
        if (item != null) {
            AddEditDialog dialog = new AddEditDialog(this, item);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                repository.update(dialog.getItem());
                refreshAllData();
            }
        }
    }

    private void onDeleteItem() {
        int selectedRow = tableItems.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = tableItems.convertRowIndexToModel(selectedRow);
        int itemId = (int) tableModel.getValueAt(modelRow, 0);
        String title = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + title + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            repository.delete(itemId);
            refreshAllData();
        }
    }

    private void onLaunchSelectedUrl() {
        int selectedRow = tableItems.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item first.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = tableItems.convertRowIndexToModel(selectedRow);
        int itemId = (int) tableModel.getValueAt(modelRow, 0);
        WatchItem item = repository.findById(itemId);

        if (item == null || item.getPlatformUrl() == null || item.getPlatformUrl().isBlank()) {
            JOptionPane.showMessageDialog(this, "No platform URL configured for this item.", "No URL", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            String url = item.getPlatformUrl().trim();
            if (url.startsWith("http://") || url.startsWith("https://")) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                File file = new File(url);
                if (file.exists()) {
                    Desktop.getDesktop().open(file);
                } else {
                    JOptionPane.showMessageDialog(this, "File or link not found: " + url, "Cannot Launch", JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to open URL: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onOpenGacha() {
        GachaPickerDialog dialog = new GachaPickerDialog(this, repository);
        dialog.setVisible(true);
    }

    private void onOpenRecurringReminder() {
        RecurringReminderDialog dialog = new RecurringReminderDialog(this, reminderService, repository);
        dialog.setVisible(true);
    }

    private void onExportBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("watchlist-backup.json"));
        int res = chooser.showSaveDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            try {
                List<WatchItem> all = repository.findAll(null, null, null);
                backupService.exportToJson(chooser.getSelectedFile(), all);
                JOptionPane.showMessageDialog(this, "Backup exported successfully (" + all.size() + " items)!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onImportBackup() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            try {
                backupService.backupToDatabase(chooser.getSelectedFile(), repository);
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Backup imported into database successfully!", "Import Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onCloseApp() {
        if (reminderService != null) {
            reminderService.stop();
        }
        dispose();
        System.exit(0);
    }

    public void refreshAllData() {
        // Refresh summary stats
        summaryPanel.updateStats(repository.getDashboardStats());

        // Refresh all items from DB
        currentLoadedItems = repository.findAll(null, null, null);

        // Update platform dropdown filter items
        updatePlatformDropdown();

        // Populate table
        filterTableData();
    }

    private void updatePlatformDropdown() {
        String currentSelected = (String) cmbPlatformFilter.getSelectedItem();
        Set<String> platforms = new HashSet<>();
        for (WatchItem it : currentLoadedItems) {
            if (it.getPlatformName() != null && !it.getPlatformName().isBlank()) {
                platforms.add(it.getPlatformName().trim());
            }
        }

        cmbPlatformFilter.removeAllItems();
        cmbPlatformFilter.addItem("All Platforms");
        for (String p : platforms) {
            cmbPlatformFilter.addItem(p);
        }

        if (currentSelected != null && platforms.contains(currentSelected)) {
            cmbPlatformFilter.setSelectedItem(currentSelected);
        } else {
            cmbPlatformFilter.setSelectedIndex(0);
        }
    }

    private void filterTableData() {
        String statusSel = (String) cmbStatusFilter.getSelectedItem();
        WatchStatus statusFilter = null;
        if (statusSel != null && !statusSel.equals("All Statuses")) {
            try {
                statusFilter = WatchStatus.valueOf(statusSel);
            } catch (Exception ignored) {}
        }

        String typeSel = (String) cmbTypeFilter.getSelectedItem();
        MediaType typeFilter = null;
        if (typeSel != null && !typeSel.equals("All Types")) {
            try {
                typeFilter = MediaType.valueOf(typeSel);
            } catch (Exception ignored) {}
        }

        String platformSel = (String) cmbPlatformFilter.getSelectedItem();
        String platformFilter = (platformSel != null && !platformSel.equals("All Platforms")) ? platformSel : null;
        String keyword = txtSearch.getText().trim();

        List<WatchItem> filtered = repository.findAll(statusFilter, typeFilter, keyword, platformFilter);

        tableModel.setRowCount(0);
        for (WatchItem it : filtered) {
            String progressStr = String.format("%d/%d (%.0f%%)", it.getWatchedEpisodes(), it.getTotalEpisodes(), it.getProgressPercent());
            String episodesStr = it.getWatchedEpisodes() + " / " + it.getTotalEpisodes();
            String remainingTime = it.getRemainingMinutes() + " min";
            tableModel.addRow(new Object[]{
                    it.getId(),
                    it.getTitle(),
                    it.getMediaType() != null ? it.getMediaType().name() : "",
                    it.getStatus() != null ? it.getStatus().name() : "",
                    progressStr,
                    episodesStr,
                    remainingTime,
                    it.getPlatformName() != null ? it.getPlatformName() : ""
            });
        }

        lblStatus.setText(String.format("Showing %d of %d items", filtered.size(), currentLoadedItems.size()));
    }

    private static double parseProgressPercent(Object value) {
        if (value == null) return 0.0;
        String str = value.toString();
        int pStart = str.indexOf('(');
        int pEnd = str.indexOf('%');
        if (pStart != -1 && pEnd != -1 && pEnd > pStart) {
            try {
                return Double.parseDouble(str.substring(pStart + 1, pEnd).trim());
            } catch (Exception ignored) {}
        }
        return 0.0;
    }

    private static int parseWatchedCount(Object value) {
        if (value == null) return 0;
        String str = value.toString();
        int slash = str.indexOf('/');
        if (slash != -1) {
            try {
                return Integer.parseInt(str.substring(0, slash).trim());
            } catch (Exception ignored) {}
        }
        return 0;
    }

    private static int parseMinutes(Object value) {
        if (value == null) return 0;
        String str = value.toString();
        int minIdx = str.toLowerCase().indexOf("min");
        if (minIdx != -1) {
            try {
                return Integer.parseInt(str.substring(0, minIdx).trim());
            } catch (Exception ignored) {}
        }
        return 0;
    }

    private static class ProgressCellRenderer extends DefaultTableCellRenderer {
        private final JProgressBar progressBar = new JProgressBar(0, 100);

        public ProgressCellRenderer() {
            progressBar.setStringPainted(true);
            progressBar.setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (value != null) {
                String valStr = value.toString();
                // Format: X/Y (Z%)
                int percentIndex = valStr.indexOf('(');
                if (percentIndex != -1 && valStr.endsWith("%)")) {
                    try {
                        String pct = valStr.substring(percentIndex + 1, valStr.length() - 2).trim();
                        progressBar.setValue((int) Double.parseDouble(pct));
                        progressBar.setString(valStr);
                        return progressBar;
                    } catch (Exception ignored) {}
                }
            }
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        }
    }
}
