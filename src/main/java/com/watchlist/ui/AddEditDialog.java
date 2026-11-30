package com.watchlist.ui;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.service.MetadataApiService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class AddEditDialog extends JDialog {
    private final JTextField txtTitle = new JTextField(24);
    private final JComboBox<MediaType> cmbMediaType = new JComboBox<>(MediaType.values());
    private final JComboBox<WatchStatus> cmbStatus = new JComboBox<>(WatchStatus.values());
    private final JSpinner spnTotalEpisodes = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JSpinner spnWatchedEpisodes = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
    private final JSpinner spnAvgDuration = new JSpinner(new SpinnerNumberModel(24, 1, 600, 1));
    private final JTextField txtPlatformName = new JTextField(20);
    private final JTextField txtPlatformUrl = new JTextField(20);
    private final JTextField txtMoodTags = new JTextField(20);

    // Date & Time Picker Components for Reminder
    private final JCheckBox chkEnableReminder = new JCheckBox("Set Reminder");
    private final JSpinner spnReminderDate = new JSpinner(new SpinnerDateModel());
    private final JSpinner spnReminderHour = new JSpinner(new SpinnerNumberModel(20, 0, 23, 1));
    private final JSpinner spnReminderMinute = new JSpinner(new SpinnerNumberModel(0, 0, 59, 5));
    private final UITheme.PillButton btnPresetToday = new UITheme.PillButton("Hari Ini", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 12);
    private final UITheme.PillButton btnPresetTomorrow = new UITheme.PillButton("Besok", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 12);
    private final UITheme.PillButton btnPresetPlus1H = new UITheme.PillButton("+1 Jam", UITheme.LEMON_BG, UITheme.LEMON_DARK, UITheme.LEMON_BORDER, 12);

    private final JTextField txtPosterUrl = new JTextField(20);
    private final JTextArea txtSynopsis = new JTextArea(4, 24);
    private final UITheme.PillButton btnAutoFill = new UITheme.PillButton("Search Anime (Jikan / AniList)", UITheme.LAVENDER_BG, UITheme.LAVENDER_DARK, UITheme.LAVENDER_BORDER, 16);
    private final UITheme.PillButton btnSave = new UITheme.PillButton("Save Watch Item", UITheme.PINK_ACCENT, Color.WHITE, UITheme.PINK_DARK, 16);
    private final UITheme.PillButton btnCancel = new UITheme.PillButton("Cancel", UITheme.BG_SUBTLE, UITheme.TEXT_MUTED, UITheme.BORDER_WARM, 16);

    private final MetadataApiService metadataApiService = new MetadataApiService();
    private WatchItem item;
    private boolean saved = false;

    public AddEditDialog(Frame owner, WatchItem existingItem) {
        super(owner, existingItem == null ? "Add Watch Item" : "Edit Watch Item", true);
        this.item = existingItem != null ? existingItem : new WatchItem();

        initUI();
        loadItemData();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.BG_CREAM);
        root.setBorder(new EmptyBorder(12, 14, 12, 14));
        setContentPane(root);

        // Header banner
        UITheme.RoundedPanel headerCard = new UITheme.RoundedPanel(UITheme.PINK_BG, UITheme.PINK_BORDER, 16);
        headerCard.setLayout(new BorderLayout());
        headerCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel lblHeader = new JLabel(item.getId() == null ? "Add New Watchlist Item" : "Edit Watchlist Item");
        lblHeader.setFont(UITheme.FONT_SUBTITLE);
        lblHeader.setForeground(UITheme.PINK_DARK);
        headerCard.add(lblHeader, BorderLayout.WEST);
        headerCard.add(btnAutoFill, BorderLayout.EAST);
        root.add(headerCard, BorderLayout.NORTH);

        // Form inside rounded white card
        UITheme.RoundedPanel formCard = new UITheme.RoundedPanel(UITheme.BG_WHITE, UITheme.LAVENDER_BORDER, 18);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        UITheme.styleTextField(txtTitle);
        UITheme.styleTextField(txtPlatformName);
        UITheme.styleTextField(txtPlatformUrl);
        UITheme.styleTextField(txtMoodTags);
        UITheme.styleTextField(txtPosterUrl);

        cmbMediaType.setBackground(UITheme.BG_CREAM);
        cmbMediaType.setFont(UITheme.FONT_BOLD);
        cmbStatus.setBackground(UITheme.BG_CREAM);
        cmbStatus.setFont(UITheme.FONT_BOLD);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Title
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Title *:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtTitle, gbc);
        row++;

        // Media Type
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Media Type:"), gbc);
        gbc.gridx = 1;
        formCard.add(cmbMediaType, gbc);
        row++;

        // Status
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Status:"), gbc);
        gbc.gridx = 1;
        formCard.add(cmbStatus, gbc);
        row++;

        // Episodes: Watched / Total
        JPanel epPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        epPanel.setOpaque(false);
        epPanel.add(createFieldLabel("Watched:"));
        epPanel.add(spnWatchedEpisodes);
        epPanel.add(createFieldLabel(" / Total:"));
        epPanel.add(spnTotalEpisodes);

        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Episodes:"), gbc);
        gbc.gridx = 1;
        formCard.add(epPanel, gbc);
        row++;

        // Avg Duration
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Avg Duration (min):"), gbc);
        gbc.gridx = 1;
        formCard.add(spnAvgDuration, gbc);
        row++;

        // Platform Name
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Platform Name:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtPlatformName, gbc);
        row++;

        // Platform URL
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Platform URL / Path:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtPlatformUrl, gbc);
        row++;

        // Mood Tags
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Mood Tags (comma-sep):"), gbc);
        gbc.gridx = 1;
        formCard.add(txtMoodTags, gbc);
        row++;

        // Reminder At (Interactive Date & Time Picker)
        spnReminderDate.setEditor(new JSpinner.DateEditor(spnReminderDate, "yyyy-MM-dd"));
        chkEnableReminder.setOpaque(false);
        chkEnableReminder.setFont(UITheme.FONT_BOLD);
        chkEnableReminder.setForeground(UITheme.LEMON_DARK);

        UITheme.RoundedPanel reminderPanel = new UITheme.RoundedPanel(UITheme.LEMON_BG, UITheme.LEMON_BORDER, 14);
        reminderPanel.setLayout(new BorderLayout(4, 4));
        reminderPanel.setBorder(new EmptyBorder(6, 10, 8, 10));
        reminderPanel.add(chkEnableReminder, BorderLayout.NORTH);

        JPanel pickersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        pickersPanel.setOpaque(false);
        pickersPanel.add(createFieldLabel("Tgl:"));
        pickersPanel.add(spnReminderDate);
        pickersPanel.add(createFieldLabel(" Jam:"));
        pickersPanel.add(spnReminderHour);
        pickersPanel.add(createFieldLabel(":"));
        pickersPanel.add(spnReminderMinute);

        btnPresetToday.setMargin(new Insets(3, 9, 3, 9));
        btnPresetTomorrow.setMargin(new Insets(3, 9, 3, 9));
        btnPresetPlus1H.setMargin(new Insets(3, 9, 3, 9));

        JPanel presetsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        presetsPanel.setOpaque(false);
        presetsPanel.add(btnPresetToday);
        presetsPanel.add(btnPresetTomorrow);
        presetsPanel.add(btnPresetPlus1H);

        JPanel controlsHolder = new JPanel(new GridLayout(2, 1, 2, 2));
        controlsHolder.setOpaque(false);
        controlsHolder.add(pickersPanel);
        controlsHolder.add(presetsPanel);
        reminderPanel.add(controlsHolder, BorderLayout.CENTER);

        setReminderControlsEnabled(false);

        chkEnableReminder.addActionListener(e -> setReminderControlsEnabled(chkEnableReminder.isSelected()));
        btnPresetToday.addActionListener(e -> onPresetToday());
        btnPresetTomorrow.addActionListener(e -> onPresetTomorrow());
        btnPresetPlus1H.addActionListener(e -> onPresetPlus1H());

        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Reminder:"), gbc);
        gbc.gridx = 1;
        formCard.add(reminderPanel, gbc);
        row++;

        // Poster URL
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Poster URL:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtPosterUrl, gbc);
        row++;

        // Synopsis
        txtSynopsis.setLineWrap(true);
        txtSynopsis.setWrapStyleWord(true);
        txtSynopsis.setFont(UITheme.FONT_BODY);
        txtSynopsis.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane scrollSynopsis = new JScrollPane(txtSynopsis);
        scrollSynopsis.setBorder(new UITheme.RoundedLineBorder(UITheme.LAVENDER_BORDER, 14, 1));
        gbc.gridx = 0; gbc.gridy = row;
        formCard.add(createFieldLabel("Synopsis:"), gbc);
        gbc.gridx = 1;
        formCard.add(scrollSynopsis, gbc);
        row++;

        root.add(formCard, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        root.add(buttonPanel, BorderLayout.SOUTH);

        // Wire Actions
        cmbMediaType.addActionListener(e -> updateAutoFillButtonLabel());
        btnAutoFill.addActionListener(e -> onAutoFill());
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());

        updateAutoFillButtonLabel();
        pack();
        setLocationRelativeTo(getOwner());
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    private void updateAutoFillButtonLabel() {
        MediaType selected = (MediaType) cmbMediaType.getSelectedItem();
        if (selected == MediaType.ANIME) {
            btnAutoFill.setText("Search Anime (Jikan / AniList)");
        } else if (selected == MediaType.MOVIE) {
            btnAutoFill.setText("Search Movie (OMDb)");
        } else if (selected == MediaType.SERIES) {
            btnAutoFill.setText("Search Series (OMDb)");
        } else {
            btnAutoFill.setText("Auto-Fill Metadata");
        }
    }

    private void setReminderControlsEnabled(boolean enabled) {
        spnReminderDate.setEnabled(enabled);
        spnReminderHour.setEnabled(enabled);
        spnReminderMinute.setEnabled(enabled);
        btnPresetToday.setEnabled(enabled);
        btnPresetTomorrow.setEnabled(enabled);
        btnPresetPlus1H.setEnabled(enabled);
    }

    private void onPresetToday() {
        spnReminderDate.setValue(new Date());
        spnReminderHour.setValue(20);
        spnReminderMinute.setValue(0);
    }

    private void onPresetTomorrow() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1);
        spnReminderDate.setValue(cal.getTime());
        spnReminderHour.setValue(20);
        spnReminderMinute.setValue(0);
    }

    private void onPresetPlus1H() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, 1);
        spnReminderDate.setValue(cal.getTime());
        spnReminderHour.setValue(cal.get(Calendar.HOUR_OF_DAY));
        spnReminderMinute.setValue(cal.get(Calendar.MINUTE));
    }

    private void loadItemData() {
        if (item.getTitle() != null) txtTitle.setText(item.getTitle());
        if (item.getMediaType() != null) cmbMediaType.setSelectedItem(item.getMediaType());
        if (item.getStatus() != null) cmbStatus.setSelectedItem(item.getStatus());
        spnTotalEpisodes.setValue(item.getTotalEpisodes());
        spnWatchedEpisodes.setValue(item.getWatchedEpisodes());
        spnAvgDuration.setValue(item.getAvgDurationMin());
        if (item.getPlatformName() != null) txtPlatformName.setText(item.getPlatformName());
        if (item.getPlatformUrl() != null) txtPlatformUrl.setText(item.getPlatformUrl());
        if (item.getMoodTags() != null) txtMoodTags.setText(item.getMoodTags());

        if (item.getReminderAt() != null && !item.getReminderAt().isBlank()) {
            try {
                String str = item.getReminderAt();
                if (str.length() == 16) str = str + ":00";
                LocalDateTime ldt = LocalDateTime.parse(str, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
                spnReminderDate.setValue(date);
                spnReminderHour.setValue(ldt.getHour());
                spnReminderMinute.setValue(ldt.getMinute());
                chkEnableReminder.setSelected(true);
                setReminderControlsEnabled(true);
            } catch (Exception ex) {
                chkEnableReminder.setSelected(false);
                setReminderControlsEnabled(false);
            }
        } else {
            chkEnableReminder.setSelected(false);
            setReminderControlsEnabled(false);
        }

        if (item.getPosterUrl() != null) txtPosterUrl.setText(item.getPosterUrl());
        if (item.getSynopsis() != null) txtSynopsis.setText(item.getSynopsis());
        updateAutoFillButtonLabel();
    }

    private void onAutoFill() {
        MediaType mediaType = (MediaType) cmbMediaType.getSelectedItem();
        String typeName = (mediaType == MediaType.ANIME) ? "Anime" : (mediaType == MediaType.MOVIE ? "Movie" : "Series");
        String apiName = (mediaType == MediaType.ANIME) ? "Jikan / AniList" : "OMDb API";

        String defaultSearch = txtTitle.getText().trim();
        if (defaultSearch.isEmpty()) {
            if (mediaType == MediaType.ANIME) defaultSearch = "Frieren";
            else if (mediaType == MediaType.MOVIE) defaultSearch = "Inception";
            else defaultSearch = "Breaking Bad";
        }

        String query = JOptionPane.showInputDialog(
                this,
                "Enter " + typeName + " Title to Search (via " + apiName + "):",
                defaultSearch
        );
        if (query == null || query.trim().isEmpty()) {
            return;
        }

        btnAutoFill.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<List<WatchItem>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<WatchItem> doInBackground() {
                if (mediaType == MediaType.ANIME) {
                    return metadataApiService.searchAnimeWithFallback(query);
                } else {
                    return metadataApiService.searchMovieOrSeries(query, mediaType);
                }
            }

            @Override
            protected void done() {
                btnAutoFill.setEnabled(true);
                setCursor(Cursor.getDefaultCursor());
                try {
                    List<WatchItem> results = get();
                    if (results.isEmpty()) {
                        String error = metadataApiService.getLastError();
                        if (error != null) {
                            String msg = (mediaType == MediaType.ANIME)
                                    ? "Gagal mengambil data dari AniList & Jikan:\n" + error + "\n\nTips:\n- Periksa koneksi internet Anda\n- Server Jikan/AniList terkadang mengalami antrean\n- Anda tetap bisa mengisi judul & data secara manual"
                                    : "Gagal mengambil data dari OMDb API:\n" + error + "\n\nTips:\n- Periksa koneksi internet Anda\n- Anda tetap bisa mengisi judul & data secara manual";
                            JOptionPane.showMessageDialog(
                                    AddEditDialog.this,
                                    msg,
                                    "Koneksi API Gagal / Timeout",
                                    JOptionPane.WARNING_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    AddEditDialog.this,
                                    "Tidak ada " + typeName.toLowerCase() + " yang ditemukan untuk pencarian: " + query,
                                    "Not Found",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        }
                        return;
                    }

                    WatchItem selected;
                    if (results.size() == 1) {
                        selected = results.get(0);
                    } else {
                        String[] titles = results.stream().map(WatchItem::getTitle).toArray(String[]::new);
                        String choice = (String) JOptionPane.showInputDialog(
                                AddEditDialog.this,
                                "Select a " + typeName.toLowerCase() + ":",
                                "Search Results",
                                JOptionPane.PLAIN_MESSAGE,
                                null,
                                titles,
                                titles[0]
                        );
                        if (choice == null) return;
                        selected = results.stream().filter(it -> it.getTitle().equals(choice)).findFirst().orElse(results.get(0));
                    }

                    txtTitle.setText(selected.getTitle());
                    if (selected.getMediaType() != null) {
                        cmbMediaType.setSelectedItem(selected.getMediaType());
                    }
                    spnTotalEpisodes.setValue(selected.getTotalEpisodes());
                    spnAvgDuration.setValue(selected.getAvgDurationMin());
                    if (selected.getSynopsis() != null) txtSynopsis.setText(selected.getSynopsis());
                    if (selected.getPosterUrl() != null) txtPosterUrl.setText(selected.getPosterUrl());

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AddEditDialog.this, "Error fetching metadata: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void onSave() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int total = (int) spnTotalEpisodes.getValue();
        int watched = (int) spnWatchedEpisodes.getValue();
        if (watched > total) {
            JOptionPane.showMessageDialog(this, "Watched episodes cannot exceed total episodes.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        item.setTitle(title);
        item.setMediaType((MediaType) cmbMediaType.getSelectedItem());
        item.setStatus((WatchStatus) cmbStatus.getSelectedItem());
        item.setTotalEpisodes(total);
        item.setWatchedEpisodes(watched);
        item.setAvgDurationMin((int) spnAvgDuration.getValue());
        item.setPlatformName(txtPlatformName.getText().trim());
        item.setPlatformUrl(txtPlatformUrl.getText().trim());
        item.setMoodTags(txtMoodTags.getText().trim());

        if (chkEnableReminder.isSelected()) {
            Date dateVal = (Date) spnReminderDate.getValue();
            LocalDate localDate = dateVal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            int hour = (int) spnReminderHour.getValue();
            int minute = (int) spnReminderMinute.getValue();
            LocalDateTime ldt = LocalDateTime.of(localDate, LocalTime.of(hour, minute, 0));
            item.setReminderAt(ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        } else {
            item.setReminderAt(null);
        }

        item.setPosterUrl(txtPosterUrl.getText().trim().isEmpty() ? null : txtPosterUrl.getText().trim());
        item.setSynopsis(txtSynopsis.getText().trim().isEmpty() ? null : txtSynopsis.getText().trim());

        if (watched >= total && item.getStatus() != WatchStatus.COMPLETE) {
            item.setStatus(WatchStatus.COMPLETE);
        }

        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public WatchItem getItem() {
        return item;
    }
}
