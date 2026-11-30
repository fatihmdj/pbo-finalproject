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
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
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
    private final JTextField txtSearch = new JTextField(14);

    private final UITheme.PillButton btnAddItem = new UITheme.PillButton("+ Add Item", UITheme.PINK_ACCENT, Color.WHITE, UITheme.PINK_DARK);
    private final UITheme.PillButton btnGacha = new UITheme.PillButton("Gacha Picker", UITheme.LAVENDER_BG, UITheme.LAVENDER_DARK, UITheme.LAVENDER_BORDER);
    private final UITheme.PillButton btnReminderSettings = new UITheme.PillButton("Set Reminder", UITheme.LEMON_BG, UITheme.LEMON_DARK, UITheme.LEMON_BORDER);

    private final JTable tableItems;
    private final DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private final UITheme.PillButton btnEdit = new UITheme.PillButton("Edit Item", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER);
    private final UITheme.PillButton btnDelete = new UITheme.PillButton("Delete", UITheme.PINK_BG, UITheme.PINK_DARK, UITheme.PINK_BORDER);
    private final UITheme.PillButton btnLaunchUrl = new UITheme.PillButton("Launch URL", UITheme.MINT_BG, UITheme.MINT_DARK, UITheme.MINT_BORDER);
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
        tableItems.setRowHeight(40);
        tableItems.setShowGrid(false);
        tableItems.setIntercellSpacing(new Dimension(0, 0));
        tableItems.setBackground(UITheme.BG_WHITE);
        tableItems.setForeground(UITheme.TEXT_DARK);
        tableItems.setSelectionBackground(UITheme.BG_SELECTED_ROW);
        tableItems.setSelectionForeground(UITheme.TEXT_DARK);
        tableItems.setFont(UITheme.FONT_BODY);

        JTableHeader header = tableItems.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setDefaultRenderer(new PastelHeaderRenderer());

        sorter = new TableRowSorter<>(tableModel);
        tableItems.setRowSorter(sorter);

        // Custom Comparators for accurate sorting
        sorter.setComparator(1, String.CASE_INSENSITIVE_ORDER);
        sorter.setComparator(4, (o1, o2) -> Double.compare(parseProgressPercent(o1), parseProgressPercent(o2)));
        sorter.setComparator(5, (o1, o2) -> Integer.compare(parseWatchedCount(o1), parseWatchedCount(o2)));
        sorter.setComparator(6, (o1, o2) -> Integer.compare(parseMinutes(o1), parseMinutes(o2)));

        // Custom Cell Renderers for Pastel Badges & Progress Bar
        tableItems.setDefaultRenderer(Object.class, new StripedCellRenderer());
        tableItems.getColumnModel().getColumn(0).setCellRenderer(new IdCellRenderer());
        tableItems.getColumnModel().getColumn(0).setPreferredWidth(46);
        tableItems.getColumnModel().getColumn(0).setMaxWidth(56);

        tableItems.getColumnModel().getColumn(1).setCellRenderer(new TitleCellRenderer());
        tableItems.getColumnModel().getColumn(1).setPreferredWidth(210);

        tableItems.getColumnModel().getColumn(2).setCellRenderer(new TypeBadgeRenderer());
        tableItems.getColumnModel().getColumn(2).setPreferredWidth(92);

        tableItems.getColumnModel().getColumn(3).setCellRenderer(new StatusBadgeRenderer());
        tableItems.getColumnModel().getColumn(3).setPreferredWidth(115);

        tableItems.getColumnModel().getColumn(4).setCellRenderer(new ProgressCellRenderer());
        tableItems.getColumnModel().getColumn(4).setPreferredWidth(145);

        tableItems.getColumnModel().getColumn(5).setCellRenderer(new EpisodeButtonsCellRenderer());
        tableItems.getColumnModel().getColumn(5).setCellEditor(new EpisodeButtonsCellEditor(tableItems, repository, this));
        tableItems.getColumnModel().getColumn(5).setPreferredWidth(145);
        tableItems.getColumnModel().getColumn(5).setMinWidth(130);

        tableItems.getColumnModel().getColumn(6).setCellRenderer(new TimeCellRenderer());
        tableItems.getColumnModel().getColumn(7).setCellRenderer(new PlatformCellRenderer());

        initMenuBar();
        initUI();
        refreshAllData();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(UITheme.BG_WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LAVENDER_BORDER));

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
        JMenuItem itemRecurringReminder = new JMenuItem("Periodic Reminder Settings...");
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
                "Local WatchList Desktop App\nPBO Final Project - Pastel Candy-Pop Edition\nBuilt with Pure Java Swing & SQLite.",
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

        setSize(1080, 720);
        setMinimumSize(new Dimension(880, 540));
        setLocationRelativeTo(null);

        JPanel rootContainer = new JPanel(new BorderLayout(0, 8));
        rootContainer.setBackground(UITheme.BG_CREAM);
        setContentPane(rootContainer);

        // Top Header + Summary Bento Cards
        JPanel topWrapper = new JPanel(new BorderLayout(0, 4));
        topWrapper.setOpaque(false);

        JPanel brandBanner = new JPanel(new BorderLayout());
        brandBanner.setOpaque(false);
        brandBanner.setBorder(new EmptyBorder(12, 16, 0, 16));

        JLabel lblAppTitle = new JLabel("WatchList Studio");
        lblAppTitle.setFont(UITheme.FONT_TITLE);
        lblAppTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblAppSub = new JLabel("  •  Time-Aware Anime, Series & Movie Tracker");
        lblAppSub.setFont(UITheme.FONT_BODY);
        lblAppSub.setForeground(UITheme.TEXT_MUTED);

        JPanel titleCluster = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleCluster.setOpaque(false);
        titleCluster.add(lblAppTitle);
        titleCluster.add(lblAppSub);

        JPanel actionCluster = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionCluster.setOpaque(false);
        actionCluster.add(btnGacha);
        actionCluster.add(btnReminderSettings);
        actionCluster.add(btnAddItem);

        brandBanner.add(titleCluster, BorderLayout.WEST);
        brandBanner.add(actionCluster, BorderLayout.EAST);

        topWrapper.add(brandBanner, BorderLayout.NORTH);
        topWrapper.add(summaryPanel, BorderLayout.CENTER);
        rootContainer.add(topWrapper, BorderLayout.NORTH);

        // Center: Filter Card + Rounded Table Card
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(2, 14, 2, 14));

        // Top Filter Bar inside a white rounded card
        UITheme.RoundedPanel filterCard = new UITheme.RoundedPanel(UITheme.BG_WHITE, UITheme.LAVENDER_BORDER, 16);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterCard.setBorder(new EmptyBorder(2, 8, 2, 8));

        cmbStatusFilter.addItem("All Statuses");
        for (WatchStatus status : WatchStatus.values()) {
            cmbStatusFilter.addItem(status.name());
        }

        cmbTypeFilter.addItem("All Types");
        for (MediaType type : MediaType.values()) {
            cmbTypeFilter.addItem(type.name());
        }

        cmbPlatformFilter.addItem("All Platforms");

        styleComboBox(cmbStatusFilter);
        styleComboBox(cmbTypeFilter);
        styleComboBox(cmbPlatformFilter);
        UITheme.styleTextField(txtSearch);

        filterCard.add(createFilterLabel("Status:"));
        filterCard.add(cmbStatusFilter);
        filterCard.add(createFilterLabel("Type:"));
        filterCard.add(cmbTypeFilter);
        filterCard.add(createFilterLabel("Platform:"));
        filterCard.add(cmbPlatformFilter);
        filterCard.add(createFilterLabel("Search:"));
        filterCard.add(txtSearch);

        centerPanel.add(filterCard, BorderLayout.NORTH);

        // Table inside rounded container
        UITheme.RoundedPanel tableCard = new UITheme.RoundedPanel(UITheme.BG_WHITE, UITheme.LAVENDER_BORDER, 18);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(4, 4, 6, 4));

        JScrollPane scrollPane = new JScrollPane(tableItems);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UITheme.BG_WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        rootContainer.add(centerPanel, BorderLayout.CENTER);

        // South: Action Buttons & Status Pill
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(2, 14, 12, 14));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(btnEdit);
        actionButtons.add(btnDelete);
        actionButtons.add(btnLaunchUrl);

        lblStatus.setFont(UITheme.FONT_SMALL);
        lblStatus.setForeground(UITheme.LAVENDER_DARK);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(UITheme.LAVENDER_BG);
        lblStatus.setBorder(UITheme.createRoundedCardBorder(UITheme.LAVENDER_BORDER, 14, 5, 12));

        bottomPanel.add(actionButtons, BorderLayout.WEST);
        bottomPanel.add(lblStatus, BorderLayout.EAST);

        rootContainer.add(bottomPanel, BorderLayout.SOUTH);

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

    private JLabel createFilterLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_MUTED);
        return lbl;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(UITheme.FONT_BOLD);
        combo.setBackground(UITheme.BG_CREAM);
        combo.setForeground(UITheme.TEXT_DARK);
        combo.setBorder(new UITheme.RoundedLineBorder(UITheme.LAVENDER_BORDER, 12, 1));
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
        summaryPanel.updateStats(repository.getDashboardStats());
        currentLoadedItems = repository.findAll(null, null, null);
        updatePlatformDropdown();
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

    // ========================================================
    // CUSTOM PASTEL RENDERERS FOR PURE JAVA SWING
    // ========================================================

    private static class PastelHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setBackground(UITheme.LAVENDER_BG);
            lbl.setForeground(UITheme.LAVENDER_DARK);
            lbl.setFont(UITheme.FONT_SMALL);
            lbl.setText(value != null ? value.toString().toUpperCase() : "");
            lbl.setHorizontalAlignment(column == 0 || column == 2 || column == 3 || column == 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.LAVENDER_BORDER),
                    new EmptyBorder(6, 10, 6, 10)
            ));
            return lbl;
        }
    }

    private static class StripedCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_DARK);
            lbl.setBackground(isSelected ? UITheme.BG_SELECTED_ROW : (row % 2 == 0 ? UITheme.BG_WHITE : UITheme.BG_CREAM));
            lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
            return lbl;
        }
    }

    private static class IdCellRenderer extends StripedCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setForeground(UITheme.TEXT_MUTED);
            lbl.setFont(UITheme.FONT_BOLD);
            return lbl;
        }
    }

    private static class TitleCellRenderer extends StripedCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setFont(UITheme.FONT_BOLD);
            lbl.setForeground(UITheme.TEXT_DARK);
            return lbl;
        }
    }

    private static class TimeCellRenderer extends StripedCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setFont(UITheme.FONT_BOLD);
            lbl.setForeground(UITheme.PINK_DARK);
            return lbl;
        }
    }

    private static class PlatformCellRenderer extends StripedCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setForeground(UITheme.SKY_DARK);
            lbl.setFont(UITheme.FONT_BOLD);
            return lbl;
        }
    }

    private static class PillBadgeCellRenderer extends JPanel implements TableCellRenderer {
        private final JLabel badgeLabel = new JLabel("", SwingConstants.CENTER);
        private Color pillBg = UITheme.LAVENDER_BG;
        private Color pillBorder = UITheme.LAVENDER_BORDER;

        public PillBadgeCellRenderer() {
            setLayout(new GridBagLayout());
            setOpaque(true);
            badgeLabel.setFont(UITheme.FONT_SMALL);
            badgeLabel.setBorder(new EmptyBorder(3, 10, 3, 10));
            add(badgeLabel);
        }

        protected void configureBadge(String text, Color bg, Color fg, Color border) {
            badgeLabel.setText(text);
            badgeLabel.setForeground(fg);
            this.pillBg = bg;
            this.pillBorder = border;
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int bx = badgeLabel.getX();
            int by = badgeLabel.getY();
            int bw = badgeLabel.getWidth();
            int bh = badgeLabel.getHeight();
            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 14, 14));
            g2.setColor(pillBorder);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(bx, by, bw - 1, bh - 1, 14, 14));
            g2.dispose();
            super.paintChildren(g);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? UITheme.BG_SELECTED_ROW : (row % 2 == 0 ? UITheme.BG_WHITE : UITheme.BG_CREAM));
            return this;
        }
    }

    private static class TypeBadgeRenderer extends PillBadgeCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String type = value != null ? value.toString() : "";
            if ("ANIME".equalsIgnoreCase(type)) {
                configureBadge("ANIME", UITheme.LAVENDER_BG, UITheme.LAVENDER_DARK, UITheme.LAVENDER_BORDER);
            } else if ("MOVIE".equalsIgnoreCase(type)) {
                configureBadge("MOVIE", UITheme.PEACH_BG, UITheme.PEACH_DARK, UITheme.PEACH_BORDER);
            } else {
                configureBadge("SERIES", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER);
            }
            return this;
        }
    }

    private static class StatusBadgeRenderer extends PillBadgeCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "";
            if ("COMPLETE".equalsIgnoreCase(status)) {
                configureBadge("COMPLETE", UITheme.MINT_BG, UITheme.MINT_DARK, UITheme.MINT_BORDER);
            } else {
                configureBadge("NOT COMPLETE", UITheme.LEMON_BG, UITheme.LEMON_DARK, UITheme.LEMON_BORDER);
            }
            return this;
        }
    }

    private static class ProgressCellRenderer extends JPanel implements TableCellRenderer {
        private int percent = 0;
        private String labelText = "0/0 (0%)";

        public ProgressCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? UITheme.BG_SELECTED_ROW : (row % 2 == 0 ? UITheme.BG_WHITE : UITheme.BG_CREAM));
            if (value != null) {
                labelText = value.toString();
                int pStart = labelText.indexOf('(');
                if (pStart != -1 && labelText.endsWith("%)")) {
                    try {
                        String pct = labelText.substring(pStart + 1, labelText.length() - 2).trim();
                        percent = (int) Math.round(Double.parseDouble(pct));
                    } catch (Exception ignored) {
                        percent = 0;
                    }
                }
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 10;
            int barW = getWidth() - (padX * 2);
            int barH = 18;
            int barY = (getHeight() - barH) / 2;

            // Track
            g2.setColor(UITheme.LAVENDER_BG);
            g2.fill(new RoundRectangle2D.Double(padX, barY, barW, barH, 12, 12));

            // Fill gradient
            int fillW = (int) Math.round((barW * Math.min(100, Math.max(0, percent))) / 100.0);
            if (fillW > 0) {
                Color startColor = percent >= 100 ? UITheme.MINT_ACCENT : UITheme.PINK_ACCENT;
                Color endColor = percent >= 100 ? UITheme.SKY_ACCENT : UITheme.LAVENDER_ACCENT;
                GradientPaint gp = new GradientPaint(padX, barY, startColor, padX + barW, barY, endColor);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(padX, barY, Math.max(fillW, 10), barH, 12, 12));
            }

            // Label text
            g2.setFont(UITheme.FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(labelText);
            int textX = padX + (barW - textW) / 2;
            int textY = barY + ((barH - fm.getHeight()) / 2) + fm.getAscent();

            g2.setColor(percent > 52 ? Color.WHITE : UITheme.TEXT_DARK);
            g2.drawString(labelText, textX, textY);
            g2.dispose();
        }
    }
}
