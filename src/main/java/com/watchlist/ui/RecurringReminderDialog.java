package com.watchlist.ui;

import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.ReminderService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class RecurringReminderDialog extends JDialog {
    private final ReminderService reminderService;
    private final WatchItemRepository repository;

    private final JCheckBox chkEnabled = new JCheckBox("Aktifkan Pengingat Berkala (Periodic Reminder)");
    private final JSpinner spnInterval;
    private final UITheme.PillButton btnPreset15 = new UITheme.PillButton("15 Menit", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 14);
    private final UITheme.PillButton btnPreset30 = new UITheme.PillButton("30 Menit", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 14);
    private final UITheme.PillButton btnPreset60 = new UITheme.PillButton("1 Jam", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 14);
    private final UITheme.PillButton btnPreset120 = new UITheme.PillButton("2 Jam", UITheme.SKY_BG, UITheme.SKY_DARK, UITheme.SKY_BORDER, 14);

    private final JLabel lblPreviewTitle = new JLabel("WatchList: Pengingat Tontonan!", SwingConstants.LEFT);
    private final JLabel lblPreviewBody = new JLabel("", SwingConstants.LEFT);

    private final UITheme.PillButton btnTestNotification = new UITheme.PillButton("Test Notifikasi Sekarang", UITheme.LEMON_BG, UITheme.LEMON_DARK, UITheme.LEMON_BORDER, 16);
    private final UITheme.PillButton btnSave = new UITheme.PillButton("Simpan", UITheme.PINK_ACCENT, Color.WHITE, UITheme.PINK_DARK, 16);
    private final UITheme.PillButton btnCancel = new UITheme.PillButton("Batal", UITheme.BG_SUBTLE, UITheme.TEXT_MUTED, UITheme.BORDER_WARM, 16);

    public RecurringReminderDialog(Frame owner, ReminderService reminderService, WatchItemRepository repository) {
        super(owner, "Periodic Reminder Settings - Pengingat Berkala", true);
        this.reminderService = reminderService;
        this.repository = repository;

        int currentInterval = reminderService.getRecurringIntervalMinutes();
        this.spnInterval = new JSpinner(new SpinnerNumberModel(currentInterval, 1, 1440, 5));

        initUI();
        updatePreview();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.BG_CREAM);
        root.setBorder(new EmptyBorder(14, 16, 14, 16));
        setContentPane(root);

        setSize(540, 400);
        setResizable(false);

        UITheme.RoundedPanel mainPanel = new UITheme.RoundedPanel(UITheme.BG_WHITE, UITheme.LAVENDER_BORDER, 18);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        // 1. Activation checkbox
        chkEnabled.setSelected(reminderService.isRecurringEnabled());
        chkEnabled.setFont(UITheme.FONT_SUBTITLE);
        chkEnabled.setOpaque(false);
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkPanel.setOpaque(false);
        checkPanel.add(chkEnabled);
        mainPanel.add(checkPanel);
        mainPanel.add(Box.createVerticalStrut(10));

        // 2. Interval Config Panel
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        intervalPanel.setOpaque(false);
        JLabel lblEvery = new JLabel("Ingatkan setiap:");
        lblEvery.setFont(UITheme.FONT_BOLD);
        JLabel lblMin = new JLabel("Menit");
        lblMin.setFont(UITheme.FONT_BOLD);
        intervalPanel.add(lblEvery);
        spnInterval.setPreferredSize(new Dimension(74, 26));
        intervalPanel.add(spnInterval);
        intervalPanel.add(lblMin);

        btnPreset15.setMargin(new Insets(4, 10, 4, 10));
        btnPreset30.setMargin(new Insets(4, 10, 4, 10));
        btnPreset60.setMargin(new Insets(4, 10, 4, 10));
        btnPreset120.setMargin(new Insets(4, 10, 4, 10));

        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        presetPanel.setOpaque(false);
        JLabel lblQuick = new JLabel("Pilihan Cepat:");
        lblQuick.setFont(UITheme.FONT_BOLD);
        presetPanel.add(lblQuick);
        presetPanel.add(btnPreset15);
        presetPanel.add(btnPreset30);
        presetPanel.add(btnPreset60);
        presetPanel.add(btnPreset120);

        mainPanel.add(intervalPanel);
        mainPanel.add(presetPanel);
        mainPanel.add(Box.createVerticalStrut(12));

        // 3. Preview Box
        UITheme.RoundedPanel previewPanel = new UITheme.RoundedPanel(UITheme.LEMON_BG, UITheme.LEMON_BORDER, 16);
        previewPanel.setLayout(new GridLayout(3, 1, 2, 4));
        previewPanel.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel lblPrevBadge = new JLabel("PRATINJAU NOTIFIKASI DESKTOP");
        lblPrevBadge.setFont(UITheme.FONT_SMALL);
        lblPrevBadge.setForeground(UITheme.LEMON_DARK);

        lblPreviewTitle.setFont(UITheme.FONT_SUBTITLE);
        lblPreviewTitle.setForeground(UITheme.TEXT_DARK);
        lblPreviewBody.setFont(UITheme.FONT_BODY);
        lblPreviewBody.setForeground(UITheme.LEMON_DARK);

        previewPanel.add(lblPrevBadge);
        previewPanel.add(lblPreviewTitle);
        previewPanel.add(lblPreviewBody);
        mainPanel.add(previewPanel);

        root.add(mainPanel, BorderLayout.CENTER);

        // 4. Bottom Buttons
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftActions.setOpaque(false);
        leftActions.add(btnTestNotification);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);
        rightActions.add(btnCancel);
        rightActions.add(btnSave);

        bottomBar.add(leftActions, BorderLayout.WEST);
        bottomBar.add(rightActions, BorderLayout.EAST);
        root.add(bottomBar, BorderLayout.SOUTH);

        // Wire Events
        btnPreset15.addActionListener(e -> spnInterval.setValue(15));
        btnPreset30.addActionListener(e -> spnInterval.setValue(30));
        btnPreset60.addActionListener(e -> spnInterval.setValue(60));
        btnPreset120.addActionListener(e -> spnInterval.setValue(120));

        btnTestNotification.addActionListener(e -> onTestNotification());
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());

        chkEnabled.addActionListener(e -> updateControlsState());
        updateControlsState();

        setLocationRelativeTo(getOwner());
    }

    private void updateControlsState() {
        boolean enabled = chkEnabled.isSelected();
        spnInterval.setEnabled(enabled);
        btnPreset15.setEnabled(enabled);
        btnPreset30.setEnabled(enabled);
        btnPreset60.setEnabled(enabled);
        btnPreset120.setEnabled(enabled);
    }

    private void updatePreview() {
        try {
            List<WatchItem> unfinished = repository.findAll(WatchStatus.NOT_COMPLETE, null, null);
            int count = unfinished.size();
            long totalMin = unfinished.stream().mapToLong(WatchItem::getRemainingMinutes).sum();
            long h = totalMin / 60;
            long m = totalMin % 60;
            String timeStr = h > 0 ? (h + "h " + m + "m") : (m + "m");

            if (count > 0) {
                lblPreviewBody.setText(count + " tontonan masih belum selesai (sisa waktu: ~" + timeStr + ").");
            } else {
                lblPreviewBody.setText("Semua tontonan selesai! Tidak ada tontonan yang tertunda.");
            }
        } catch (Exception e) {
            lblPreviewBody.setText("X tontonan masih belum selesai. Waktunya lanjut nonton!");
        }
    }

    private void onTestNotification() {
        reminderService.triggerImmediateTestNotification();
        JOptionPane.showMessageDialog(this,
                "Notifikasi test telah dikirimkan ke SystemTray desktop Anda!\nPeriksa pop-up di sudut kanan bawah layar.",
                "Test Notifikasi Terkirim",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onSave() {
        boolean enabled = chkEnabled.isSelected();
        int interval = (int) spnInterval.getValue();
        reminderService.updateRecurringSettings(enabled, interval);

        String statusMsg = enabled
                ? "Pengingat berkala AKTIF setiap " + interval + " menit."
                : "Pengingat berkala DINONAKTIFKAN.";
        JOptionPane.showMessageDialog(this,
                "Pengaturan pengingat berhasil disimpan!\n" + statusMsg,
                "Pengaturan Disimpan",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
